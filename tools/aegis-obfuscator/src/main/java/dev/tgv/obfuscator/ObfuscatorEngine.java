package dev.tgv.obfuscator;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.jar.Attributes;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.jar.JarOutputStream;
import java.util.jar.Manifest;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.commons.ClassRemapper;
import org.objectweb.asm.tree.ClassNode;

public final class ObfuscatorEngine {
    private static final Pattern PLUGIN_CLASS_KEY = Pattern.compile(
            "^\\s*(?:main|loader|bootstrapper)\\s*:\\s*['\"]?([A-Za-z0-9_.$]+)['\"]?\\s*(?:#.*)?$"
    );

    private ObfuscatorEngine() {
    }

    public static void run(ObfuscatorConfig cfg) throws IOException {
        Map<String, byte[]> rawClasses = new LinkedHashMap<>();
        Map<String, byte[]> resources = new TreeMap<>();
        Manifest manifest = null;

        try (JarFile jar = new JarFile(cfg.inputJar().toFile())) {
            manifest = jar.getManifest();
            var entries = jar.entries();
            while (entries.hasMoreElements()) {
                JarEntry entry = entries.nextElement();
                if (entry.isDirectory()) {
                    continue;
                }
                String name = entry.getName();
                if ("META-INF/MANIFEST.MF".equalsIgnoreCase(name)) {
                    continue;
                }
                try (InputStream is = jar.getInputStream(entry)) {
                    byte[] data = is.readAllBytes();
                    if (name.endsWith(".class")) {
                        String internal = name.substring(0, name.length() - 6);
                        rawClasses.put(internal, data);
                    } else {
                        resources.put(name, data);
                    }
                }
            }
        }

        // Auto-discover entry classes from plugin.yml, paper-plugin.yml, and META-INF/services/*.
        Set<String> keepClasses = cfg.keepClasses();
        String detectedPkg = null;
        for (String descFile : List.of("plugin.yml", "paper-plugin.yml")) {
            byte[] yml = resources.get(descFile);
            if (yml != null) {
                String text = new String(yml, StandardCharsets.UTF_8);
                for (String line : text.split("\\R")) {
                    Matcher m = PLUGIN_CLASS_KEY.matcher(line);
                    if (m.matches()) {
                        String internal = m.group(1).replace('.', '/');
                        keepClasses.add(internal);
                        if (detectedPkg == null && line.trim().startsWith("main:")) {
                            int slash = internal.lastIndexOf('/');
                            if (slash > 0) {
                                detectedPkg = internal.substring(0, slash + 1);
                            }
                        }
                    }
                }
            }
        }
        for (Map.Entry<String, byte[]> res : resources.entrySet()) {
            if (res.getKey().startsWith("META-INF/services/")) {
                String text = new String(res.getValue(), StandardCharsets.UTF_8);
                for (String line : text.split("\\R")) {
                    String trimmed = line.split("#", 2)[0].trim();
                    if (!trimmed.isEmpty()) {
                        keepClasses.add(trimmed.replace('.', '/'));
                    }
                }
            }
        }

        String targetPkg = cfg.packagePrefix() != null ? cfg.packagePrefix() : (detectedPkg != null ? detectedPkg : "");
        System.out.println("[AegisObfuscator] Input: " + cfg.inputJar() + " (" + rawClasses.size() + " classes, " + resources.size() + " resources)");
        System.out.println("[AegisObfuscator] Target package: " + (targetPkg.isEmpty() ? "<all>" : targetPkg));
        System.out.println("[AegisObfuscator] Kept entry classes: " + keepClasses);

        // Pass 1: parse ClassNodes for hierarchy analysis.
        Map<String, ClassNode> nodes = new LinkedHashMap<>();
        for (Map.Entry<String, byte[]> e : rawClasses.entrySet()) {
            ClassNode cn = new ClassNode();
            new ClassReader(e.getValue()).accept(cn, ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
            nodes.put(e.getKey(), cn);
        }

        NameGenerator gen = new NameGenerator(cfg.seed());
        NameObfuscator renamer = null;
        if (cfg.renameSymbols()) {
            try (HierarchyInfo hierarchy = new HierarchyInfo(nodes, cfg.classpathJars())) {
                renamer = new NameObfuscator(nodes, hierarchy, gen, targetPkg, keepClasses);
            }
        } else {
            for (String k : rawClasses.keySet()) {
                gen.reserveClassName(k);
            }
        }

        StringEncryptor strEnc = null;
        if (cfg.encryptStrings()) {
            String helperClass = gen.nextClassName(targetPkg);
            String helperMethod = gen.nextMemberName();
            strEnc = new StringEncryptor(helperClass, helperMethod, cfg.seed());
        }

        ConstantObfuscator intObf = cfg.obfuscateInts() ? new ConstantObfuscator(cfg.seed()) : null;

        // Pass 2: transform classes.
        Map<String, byte[]> outClasses = new TreeMap<>();
        int readerFlags = cfg.stripDebug() ? ClassReader.SKIP_DEBUG : 0;
        var remapper = renamer != null ? renamer.asRemapper() : null;

        for (Map.Entry<String, byte[]> e : rawClasses.entrySet()) {
            String origName = e.getKey();
            boolean inTarget = targetPkg.isEmpty() || origName.startsWith(targetPkg);
            ClassReader cr = new ClassReader(e.getValue());
            ClassWriter cw = new ClassWriter(ClassWriter.COMPUTE_MAXS);
            ClassVisitor chain = cw;

            if (inTarget && strEnc != null) {
                chain = strEnc.wrap(chain);
            }
            if (inTarget && intObf != null) {
                chain = intObf.wrap(chain);
            }
            if (remapper != null) {
                chain = new ClassRemapper(chain, remapper);
            }

            cr.accept(chain, readerFlags);
            byte[] outBytes = cw.toByteArray();
            String finalName = remapper != null ? remapper.map(origName) : origName;
            outClasses.put(finalName, outBytes);
        }

        if (strEnc != null) {
            outClasses.put(strEnc.helperInternalName(), strEnc.generateHelperClass());
        }

        // Pass 3: verify bytecode.
        if (cfg.verifyBytecode()) {
            for (Map.Entry<String, byte[]> e : outClasses.entrySet()) {
                ClassVerifier.verify(e.getValue());
            }
        }

        // Build manifest.
        Manifest outManifest = manifest != null ? new Manifest(manifest) : new Manifest();
        Attributes attrs = outManifest.getMainAttributes();
        if (attrs.getValue(Attributes.Name.MANIFEST_VERSION) == null) {
            attrs.put(Attributes.Name.MANIFEST_VERSION, "1.0");
        }
        attrs.putValue("X-Obfuscated-By", "AegisObfuscator");
        if (cfg.watermark() != null && !cfg.watermark().isEmpty()) {
            attrs.putValue("X-Watermark", cfg.watermark());
        }

        Path parent = cfg.outputJar().toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        try (JarOutputStream jos = new JarOutputStream(Files.newOutputStream(cfg.outputJar()), outManifest)) {
            for (Map.Entry<String, byte[]> e : outClasses.entrySet()) {
                JarEntry je = new JarEntry(e.getKey() + ".class");
                je.setTime(0L);
                jos.putNextEntry(je);
                jos.write(e.getValue());
                jos.closeEntry();
            }
            for (Map.Entry<String, byte[]> e : resources.entrySet()) {
                JarEntry je = new JarEntry(e.getKey());
                je.setTime(0L);
                jos.putNextEntry(je);
                jos.write(e.getValue());
                jos.closeEntry();
            }
        }

        if (cfg.mappingFile() != null) {
            writeMapping(cfg.mappingFile(), renamer, strEnc, intObf, cfg.seed());
        }

        System.out.println("[AegisObfuscator] Output: " + cfg.outputJar() + " (" + outClasses.size() + " classes)");
        System.out.println("[AegisObfuscator] Summary:"
                + " classesRenamed=" + (renamer != null ? renamer.classMap().size() : 0)
                + " fieldsRenamed=" + (renamer != null ? renamer.fieldMap().size() : 0)
                + " methodsRenamed=" + (renamer != null ? renamer.methodMap().size() : 0)
                + " stringsEncrypted=" + (strEnc != null ? strEnc.encryptedCount() : 0)
                + " intsObfuscated=" + (intObf != null ? intObf.obfuscatedCount() : 0)
                + " debugStripped=" + cfg.stripDebug()
                + " verified=" + cfg.verifyBytecode());
    }

    private static void writeMapping(
            Path file,
            NameObfuscator renamer,
            StringEncryptor strEnc,
            ConstantObfuscator intObf,
            long seed
    ) throws IOException {
        Path parent = file.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        StringBuilder sb = new StringBuilder();
        sb.append("# AegisObfuscator private mapping file\n");
        sb.append("# seed=").append(seed).append('\n');
        if (strEnc != null) {
            sb.append("# stringDecryptor=").append(strEnc.helperInternalName()).append('\n');
        }
        if (renamer != null) {
            sb.append("\n[CLASSES]\n");
            List<String> keys = new ArrayList<>(renamer.classMap().keySet());
            Collections.sort(keys);
            for (String k : keys) {
                sb.append(k).append(" -> ").append(renamer.classMap().get(k)).append('\n');
            }
            sb.append("\n[FIELDS]\n");
            keys = new ArrayList<>(renamer.fieldMap().keySet());
            Collections.sort(keys);
            for (String k : keys) {
                sb.append(k).append(" -> ").append(renamer.fieldMap().get(k)).append('\n');
            }
            sb.append("\n[METHODS]\n");
            keys = new ArrayList<>(renamer.methodMap().keySet());
            Collections.sort(keys);
            for (String k : keys) {
                sb.append(k).append(" -> ").append(renamer.methodMap().get(k)).append('\n');
            }
        }
        if (intObf != null) {
            sb.append("\n# intsObfuscated=").append(intObf.obfuscatedCount()).append('\n');
        }
        Files.writeString(file, sb.toString(), StandardCharsets.UTF_8);
    }
}
