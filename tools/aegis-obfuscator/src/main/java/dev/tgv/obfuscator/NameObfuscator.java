package dev.tgv.obfuscator;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.commons.Remapper;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.MethodNode;

/**
 * Computes collision-free, Paper-safe class, field, and method rename mappings
 * using Union-Find across override hierarchies.
 */
public final class NameObfuscator {
    private static final Set<String> SERIALIZATION_METHODS = Set.of(
            "readObject", "writeObject", "readObjectNoData", "readResolve", "writeReplace"
    );

    private final Map<String, String> classMap = new LinkedHashMap<>();
    private final Map<String, String> fieldMap = new LinkedHashMap<>();
    private final Map<String, String> methodMap = new LinkedHashMap<>();
    private final HierarchyInfo hierarchy;

    public NameObfuscator(
            Map<String, ClassNode> classes,
            HierarchyInfo hierarchy,
            NameGenerator gen,
            String packagePrefix,
            Set<String> keepClasses
    ) {
        this.hierarchy = hierarchy;
        for (ClassNode cn : classes.values()) {
            for (FieldNode fn : cn.fields) {
                gen.reserveMemberName(fn.name);
            }
            for (MethodNode mn : cn.methods) {
                gen.reserveMemberName(mn.name);
            }
        }
        buildClassMappings(classes, gen, packagePrefix, keepClasses);
        buildFieldMappings(classes, gen, packagePrefix, keepClasses);
        buildMethodMappings(classes, hierarchy, gen, packagePrefix, keepClasses);
    }

    private boolean isTarget(String internalName, String packagePrefix) {
        if (internalName.endsWith("/package-info") || internalName.equals("package-info")
                || internalName.endsWith("/module-info") || internalName.equals("module-info")) {
            return false;
        }
        return packagePrefix == null || packagePrefix.isEmpty() || internalName.startsWith(packagePrefix);
    }

    private void buildClassMappings(
            Map<String, ClassNode> classes,
            NameGenerator gen,
            String packagePrefix,
            Set<String> keepClasses
    ) {
        for (String name : classes.keySet()) {
            gen.reserveClassName(name);
        }

        List<String> sorted = new ArrayList<>(classes.keySet());
        Collections.sort(sorted);

        // Map top-level classes first so nested classes can inherit the mapped outer prefix.
        for (String name : sorted) {
            if (name.contains("$")) {
                continue;
            }
            ClassNode cn = classes.get(name);
            if (!isTarget(name, packagePrefix) || keepClasses.contains(name)
                    || (cn.access & Opcodes.ACC_ANNOTATION) != 0) {
                continue;
            }
            String destPkg = packagePrefix != null ? packagePrefix : "";
            classMap.put(name, gen.nextClassName(destPkg));
        }

        // Map inner/anonymous classes sorted by '$' depth.
        sorted.sort((a, b) -> {
            int da = countChar(a, '$');
            int db = countChar(b, '$');
            return da != db ? Integer.compare(da, db) : a.compareTo(b);
        });

        for (String name : sorted) {
            if (!name.contains("$")) {
                continue;
            }
            ClassNode cn = classes.get(name);
            if (!isTarget(name, packagePrefix) || keepClasses.contains(name)
                    || (cn.access & Opcodes.ACC_ANNOTATION) != 0) {
                continue;
            }
            int lastDollar = name.lastIndexOf('$');
            String outer = name.substring(0, lastDollar);
            String mappedOuter = classMap.getOrDefault(outer, outer);
            String token = gen.nextInnerToken(mappedOuter);
            classMap.put(name, mappedOuter + "$" + token);
        }
    }

    private void buildFieldMappings(
            Map<String, ClassNode> classes,
            NameGenerator gen,
            String packagePrefix,
            Set<String> keepClasses
    ) {
        List<String> sorted = new ArrayList<>(classes.keySet());
        Collections.sort(sorted);
        for (String owner : sorted) {
            if (!isTarget(owner, packagePrefix)) {
                continue;
            }
            ClassNode cn = classes.get(owner);
            boolean isEnum = (cn.access & Opcodes.ACC_ENUM) != 0;
            boolean isRecord = (cn.access & Opcodes.ACC_RECORD) != 0 || "java/lang/Record".equals(cn.superName);
            boolean kept = keepClasses.contains(owner);

            // Pin all record fields so ObjectMethods.bootstrap names stay exact.
            if (isRecord) {
                continue;
            }

            Set<String> usedInClass = new HashSet<>();
            for (FieldNode fn : cn.fields) {
                usedInClass.add(fn.name);
            }

            for (FieldNode fn : cn.fields) {
                boolean isPrivate = (fn.access & Opcodes.ACC_PRIVATE) != 0;
                boolean isPublic = (fn.access & Opcodes.ACC_PUBLIC) != 0;
                if (kept && isPublic) {
                    continue;
                }
                if (isEnum && ((fn.access & Opcodes.ACC_ENUM) != 0 || "$VALUES".equals(fn.name))) {
                    continue;
                }
                if ("serialVersionUID".equals(fn.name)) {
                    continue;
                }
                if (!isPrivate && hierarchy.isFieldDeclaredInExternalSupertype(owner, fn.name)) {
                    continue;
                }
                String obf;
                do {
                    obf = gen.nextMemberName();
                } while (!usedInClass.add(obf));
                fieldMap.put(owner + "." + fn.name, obf);
            }
        }
    }

    private void buildMethodMappings(
            Map<String, ClassNode> classes,
            HierarchyInfo hierarchy,
            NameGenerator gen,
            String packagePrefix,
            Set<String> keepClasses
    ) {
        // Track all declared methods (owner + "." + name + desc) and build override groups.
        Map<String, String> parent = new HashMap<>();
        Set<String> pinned = new HashSet<>();
        Map<String, MethodNode> nodeByKey = new HashMap<>();
        Map<String, String> ownerByKey = new HashMap<>();
        Map<String, List<String>> subTypes = new HashMap<>();

        for (ClassNode cn : classes.values()) {
            for (String sup : hierarchy.directSupertypes(cn.name)) {
                if (classes.containsKey(sup)) {
                    subTypes.computeIfAbsent(sup, k -> new ArrayList<>()).add(cn.name);
                }
            }
        }

        for (ClassNode cn : classes.values()) {
            boolean isEnum = (cn.access & Opcodes.ACC_ENUM) != 0;
            boolean isRecord = (cn.access & Opcodes.ACC_RECORD) != 0 || "java/lang/Record".equals(cn.superName);
            boolean isFuncIface = hierarchy.isFunctionalInterface(cn);
            boolean kept = keepClasses.contains(cn.name);
            boolean target = isTarget(cn.name, packagePrefix);

            for (MethodNode mn : cn.methods) {
                String key = methodKey(cn.name, mn.name, mn.desc);
                parent.put(key, key);
                nodeByKey.put(key, mn);
                ownerByKey.put(key, cn.name);

                boolean isPrivate = (mn.access & Opcodes.ACC_PRIVATE) != 0;
                boolean isStatic = (mn.access & Opcodes.ACC_STATIC) != 0;
                boolean isPublic = (mn.access & Opcodes.ACC_PUBLIC) != 0;
                boolean isBridge = (mn.access & Opcodes.ACC_BRIDGE) != 0;
                boolean isNative = (mn.access & Opcodes.ACC_NATIVE) != 0;
                boolean isAbstract = (mn.access & Opcodes.ACC_ABSTRACT) != 0;

                boolean pin = false;
                if (!target) {
                    pin = true;
                } else if ("<init>".equals(mn.name) || "<clinit>".equals(mn.name)) {
                    pin = true;
                } else if (isNative || isBridge) {
                    pin = true;
                } else if (hierarchy.isEventHandler(mn)) {
                    pin = true;
                } else if (isStatic && "main".equals(mn.name) && "([Ljava/lang/String;)V".equals(mn.desc)) {
                    pin = true;
                } else if (isEnum && ("values".equals(mn.name) || "valueOf".equals(mn.name) || "$values".equals(mn.name))) {
                    pin = true;
                } else if (isRecord) {
                    pin = true;
                } else if (kept && isPublic && !isPrivate) {
                    pin = true;
                } else if (SERIALIZATION_METHODS.contains(mn.name)) {
                    pin = true;
                } else if (isFuncIface && isAbstract) {
                    pin = true;
                } else if (!isPrivate && !isStatic) {
                    if (hierarchy.isLambdaTarget(cn.name, mn.name)
                            || hierarchy.isDeclaredInExternalSupertype(cn.name, mn.name, mn.desc)) {
                        pin = true;
                    }
                }
                if (pin) {
                    pinned.add(key);
                }
            }
        }

        // Union non-private, non-static methods sharing (name, desc) across inheritance edges.
        for (ClassNode cn : classes.values()) {
            for (MethodNode mn : cn.methods) {
                if ((mn.access & (Opcodes.ACC_PRIVATE | Opcodes.ACC_STATIC)) != 0) {
                    continue;
                }
                if ("<init>".equals(mn.name) || "<clinit>".equals(mn.name)) {
                    continue;
                }
                String selfKey = methodKey(cn.name, mn.name, mn.desc);
                Deque<String> stack = new ArrayDeque<>(hierarchy.directSupertypes(cn.name));
                Set<String> seen = new HashSet<>();
                while (!stack.isEmpty()) {
                    String sup = stack.pop();
                    if (!seen.add(sup) || !classes.containsKey(sup)) {
                        continue;
                    }
                    String supKey = methodKey(sup, mn.name, mn.desc);
                    if (parent.containsKey(supKey)) {
                        union(parent, pinned, selfKey, supKey);
                    }
                    stack.addAll(hierarchy.directSupertypes(sup));
                }
            }
        }

        // Assign one obfuscated name per unpinned override group.
        Map<String, String> groupNames = new HashMap<>();
        List<String> sortedKeys = new ArrayList<>(parent.keySet());
        Collections.sort(sortedKeys);
        for (String key : sortedKeys) {
            String root = find(parent, key);
            if (pinned.contains(root)) {
                continue;
            }
            String mapped = groupNames.computeIfAbsent(root, k -> gen.nextMemberName());
            methodMap.put(key, mapped);
        }
    }

    private static String find(Map<String, String> parent, String x) {
        String r = x;
        while (!parent.get(r).equals(r)) {
            r = parent.get(r);
        }
        while (!parent.get(x).equals(r)) {
            String next = parent.get(x);
            parent.put(x, r);
            x = next;
        }
        return r;
    }

    private static void union(Map<String, String> parent, Set<String> pinned, String a, String b) {
        String ra = find(parent, a);
        String rb = find(parent, b);
        if (ra.equals(rb)) {
            return;
        }
        parent.put(rb, ra);
        if (pinned.contains(rb)) {
            pinned.add(ra);
        }
    }

    private static String methodKey(String owner, String name, String desc) {
        return owner + "." + name + desc;
    }

    private static int countChar(String s, char c) {
        int n = 0;
        for (int i = 0; i < s.length(); i++) {
            if (s.charAt(i) == c) {
                n++;
            }
        }
        return n;
    }

    public Remapper asRemapper() {
        return new Remapper() {
            @Override
            public String map(String internalName) {
                return classMap.getOrDefault(internalName, internalName);
            }

            @Override
            public String mapFieldName(String owner, String name, String descriptor) {
                String direct = fieldMap.get(owner + "." + name);
                if (direct != null) {
                    return direct;
                }
                if (hierarchy.declaresField(owner, name)) {
                    return name;
                }
                Deque<String> stack = new ArrayDeque<>(hierarchy.directSupertypes(owner));
                Set<String> visited = new HashSet<>();
                while (!stack.isEmpty()) {
                    String sup = stack.pop();
                    if (!visited.add(sup) || !hierarchy.isJarClass(sup)) {
                        continue;
                    }
                    String hit = fieldMap.get(sup + "." + name);
                    if (hit != null) {
                        return hit;
                    }
                    if (hierarchy.declaresField(sup, name)) {
                        return name;
                    }
                    stack.addAll(hierarchy.directSupertypes(sup));
                }
                return name;
            }

            @Override
            public String mapMethodName(String owner, String name, String descriptor) {
                String direct = methodMap.get(methodKey(owner, name, descriptor));
                if (direct != null) {
                    return direct;
                }
                Deque<String> stack = new ArrayDeque<>(hierarchy.directSupertypes(owner));
                Set<String> visited = new HashSet<>();
                while (!stack.isEmpty()) {
                    String sup = stack.pop();
                    if (!visited.add(sup) || !hierarchy.isJarClass(sup)) {
                        continue;
                    }
                    String hit = methodMap.get(methodKey(sup, name, descriptor));
                    if (hit != null) {
                        return hit;
                    }
                    stack.addAll(hierarchy.directSupertypes(sup));
                }
                return name;
            }
        };
    }

    public Map<String, String> classMap() {
        return Collections.unmodifiableMap(classMap);
    }

    public Map<String, String> fieldMap() {
        return Collections.unmodifiableMap(fieldMap);
    }

    public Map<String, String> methodMap() {
        return Collections.unmodifiableMap(methodMap);
    }
}
