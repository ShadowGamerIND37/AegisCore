package dev.tgv.obfuscator;

import java.io.Closeable;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.InvokeDynamicInsnNode;
import org.objectweb.asm.tree.MethodNode;

/**
 * Loads class hierarchy information for all JAR classes plus optional classpath JARs
 * and JDK platform classes so renaming never breaks overrides, lambdas, enums, or records.
 */
public final class HierarchyInfo implements Closeable {
    private final Map<String, ClassNode> jarClasses;
    private final List<ZipFile> cpZips = new ArrayList<>();
    private final Map<String, ExternalClass> externalCache = new HashMap<>();
    private final Set<String> pinnedMethodKeys = new HashSet<>();

    public HierarchyInfo(Map<String, ClassNode> jarClasses, List<Path> classpathJars) throws IOException {
        this.jarClasses = jarClasses;
        for (Path p : classpathJars) {
            cpZips.add(new ZipFile(p.toFile()));
        }
        scanLambdaTargets();
    }

    private void scanLambdaTargets() {
        for (ClassNode cn : jarClasses.values()) {
            for (MethodNode mn : cn.methods) {
                if (mn.instructions == null) {
                    continue;
                }
                for (AbstractInsnNode insn : mn.instructions) {
                    if (insn instanceof InvokeDynamicInsnNode indy
                            && indy.bsm != null
                            && "java/lang/invoke/LambdaMetafactory".equals(indy.bsm.getOwner())) {
                        Type ret = Type.getReturnType(indy.desc);
                        if (ret.getSort() == Type.OBJECT) {
                            String targetOwner = ret.getInternalName();
                            pinnedMethodKeys.add(targetOwner + "#" + indy.name);
                        }
                    }
                }
            }
        }
    }

    public boolean isJarClass(String internalName) {
        return jarClasses.containsKey(internalName);
    }

    public ClassNode jarClass(String internalName) {
        return jarClasses.get(internalName);
    }

    public boolean isLambdaTarget(String owner, String methodName) {
        return pinnedMethodKeys.contains(owner + "#" + methodName);
    }

    public boolean isEventHandler(MethodNode mn) {
        return hasAnnotation(mn.visibleAnnotations, "Lorg/bukkit/event/EventHandler;");
    }

    public boolean isFunctionalInterface(ClassNode cn) {
        if ((cn.access & Opcodes.ACC_INTERFACE) == 0) {
            return false;
        }
        if (hasAnnotation(cn.visibleAnnotations, "Ljava/lang/FunctionalInterface;")) {
            return true;
        }
        int abstractCount = 0;
        for (MethodNode mn : cn.methods) {
            if ((mn.access & Opcodes.ACC_ABSTRACT) != 0) {
                abstractCount++;
            }
        }
        return abstractCount == 1;
    }

    private static boolean hasAnnotation(List<AnnotationNode> list, String desc) {
        if (list == null) {
            return false;
        }
        for (AnnotationNode a : list) {
            if (desc.equals(a.desc)) {
                return true;
            }
        }
        return false;
    }

    public List<String> directSupertypes(String internalName) {
        ClassNode jc = jarClasses.get(internalName);
        if (jc != null) {
            List<String> out = new ArrayList<>();
            if (jc.superName != null) {
                out.add(jc.superName);
            }
            if (jc.interfaces != null) {
                out.addAll(jc.interfaces);
            }
            return out;
        }
        ExternalClass ec = loadExternal(internalName);
        if (ec != null) {
            return ec.supertypes;
        }
        return List.of();
    }

    public boolean hasUnresolvedSupertype(String internalName) {
        Deque<String> stack = new ArrayDeque<>(directSupertypes(internalName));
        Set<String> visited = new HashSet<>();
        while (!stack.isEmpty()) {
            String cur = stack.pop();
            if (!visited.add(cur)) {
                continue;
            }
            if (jarClasses.containsKey(cur)) {
                stack.addAll(directSupertypes(cur));
            } else {
                ExternalClass ec = loadExternal(cur);
                if (ec == null) {
                    return true;
                }
                stack.addAll(ec.supertypes);
            }
        }
        return false;
    }

    public boolean isDeclaredInExternalSupertype(String owner, String name, String desc) {
        Deque<String> stack = new ArrayDeque<>(directSupertypes(owner));
        Set<String> visited = new HashSet<>();
        while (!stack.isEmpty()) {
            String cur = stack.pop();
            if (!visited.add(cur)) {
                continue;
            }
            ClassNode jc = jarClasses.get(cur);
            if (jc != null) {
                stack.addAll(directSupertypes(cur));
            } else {
                ExternalClass ec = loadExternal(cur);
                if (ec == null) {
                    // Fail-safe: unknown external supertype means assume method might override it.
                    return true;
                }
                if (ec.methods.contains(name + desc)) {
                    return true;
                }
                stack.addAll(ec.supertypes);
            }
        }
        return false;
    }

    public boolean isFieldDeclaredInExternalSupertype(String owner, String name) {
        Deque<String> stack = new ArrayDeque<>(directSupertypes(owner));
        Set<String> visited = new HashSet<>();
        while (!stack.isEmpty()) {
            String cur = stack.pop();
            if (!visited.add(cur)) {
                continue;
            }
            ClassNode jc = jarClasses.get(cur);
            if (jc != null) {
                stack.addAll(directSupertypes(cur));
            } else {
                ExternalClass ec = loadExternal(cur);
                if (ec == null) {
                    return true;
                }
                if (ec.fields.contains(name)) {
                    return true;
                }
                stack.addAll(ec.supertypes);
            }
        }
        return false;
    }

    public boolean declaresField(String owner, String name) {
        ClassNode jc = jarClasses.get(owner);
        if (jc == null) {
            return false;
        }
        for (FieldNode fn : jc.fields) {
            if (fn.name.equals(name)) {
                return true;
            }
        }
        return false;
    }

    private ExternalClass loadExternal(String internalName) {
        if (externalCache.containsKey(internalName)) {
            return externalCache.get(internalName);
        }
        String entryName = internalName + ".class";
        byte[] bytes = null;
        for (ZipFile zip : cpZips) {
            ZipEntry entry = zip.getEntry(entryName);
            if (entry != null) {
                try (InputStream is = zip.getInputStream(entry)) {
                    bytes = is.readAllBytes();
                    break;
                } catch (IOException ignored) {
                }
            }
        }
        if (bytes == null) {
            try (InputStream is = ClassLoader.getSystemResourceAsStream(entryName)) {
                if (is != null) {
                    bytes = is.readAllBytes();
                }
            } catch (IOException ignored) {
            }
        }
        if (bytes == null) {
            externalCache.put(internalName, null);
            return null;
        }
        ClassNode node = new ClassNode();
        new ClassReader(bytes).accept(node, ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
        List<String> supers = new ArrayList<>();
        if (node.superName != null) {
            supers.add(node.superName);
        }
        if (node.interfaces != null) {
            supers.addAll(node.interfaces);
        }
        Set<String> methods = new HashSet<>();
        for (MethodNode mn : node.methods) {
            methods.add(mn.name + mn.desc);
        }
        Set<String> fields = new HashSet<>();
        for (FieldNode fn : node.fields) {
            fields.add(fn.name);
        }
        ExternalClass ec = new ExternalClass(supers, methods, fields);
        externalCache.put(internalName, ec);
        return ec;
    }

    @Override
    public void close() {
        for (ZipFile zip : cpZips) {
            try {
                zip.close();
            } catch (IOException ignored) {
            }
        }
        cpZips.clear();
    }

    private record ExternalClass(List<String> supertypes, Set<String> methods, Set<String> fields) {
    }
}
