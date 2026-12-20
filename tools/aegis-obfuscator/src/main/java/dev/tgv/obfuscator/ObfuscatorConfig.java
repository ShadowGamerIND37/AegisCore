package dev.tgv.obfuscator;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class ObfuscatorConfig {
    private Path inputJar;
    private Path outputJar;
    private Path mappingFile;
    private String packagePrefix;
    private final Set<String> keepClasses = new HashSet<>();
    private final List<Path> classpathJars = new ArrayList<>();
    private long seed = new SecureRandom().nextLong();
    private boolean encryptStrings = true;
    private boolean renameSymbols = true;
    private boolean obfuscateInts = true;
    private boolean stripDebug = true;
    private boolean verifyBytecode = true;
    private String watermark = "Protected by AegisObfuscator";

    public static ObfuscatorConfig parse(String[] args) throws IOException {
        ObfuscatorConfig cfg = new ObfuscatorConfig();
        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            switch (arg) {
                case "-h", "--help" -> {
                    printUsage();
                    System.exit(0);
                }
                case "--in" -> cfg.inputJar = Path.of(requireValue(args, ++i, "--in"));
                case "--out" -> cfg.outputJar = Path.of(requireValue(args, ++i, "--out"));
                case "--mapping" -> cfg.mappingFile = Path.of(requireValue(args, ++i, "--mapping"));
                case "--package" -> cfg.packagePrefix = normalizePackage(requireValue(args, ++i, "--package"));
                case "--keep-class" -> cfg.keepClasses.add(requireValue(args, ++i, "--keep-class").replace('.', '/'));
                case "--cp" -> addClasspathEntries(cfg.classpathJars, requireValue(args, ++i, "--cp"));
                case "--cp-file" -> {
                    Path cpFile = Path.of(requireValue(args, ++i, "--cp-file"));
                    String content = Files.readString(cpFile, StandardCharsets.UTF_8).trim();
                    if (!content.isEmpty()) {
                        addClasspathEntries(cfg.classpathJars, content);
                    }
                }
                case "--seed" -> cfg.seed = Long.parseLong(requireValue(args, ++i, "--seed"));
                case "--watermark" -> cfg.watermark = requireValue(args, ++i, "--watermark");
                case "--no-strings" -> cfg.encryptStrings = false;
                case "--no-names" -> cfg.renameSymbols = false;
                case "--no-ints" -> cfg.obfuscateInts = false;
                case "--no-debug-strip" -> cfg.stripDebug = false;
                case "--no-verify" -> cfg.verifyBytecode = false;
                default -> throw new IllegalArgumentException("Unknown argument: " + arg);
            }
        }
        if (cfg.inputJar == null || cfg.outputJar == null) {
            throw new IllegalArgumentException("Both --in and --out are required.");
        }
        if (!Files.isRegularFile(cfg.inputJar)) {
            throw new IllegalArgumentException("Input JAR does not exist: " + cfg.inputJar);
        }
        return cfg;
    }

    private static String requireValue(String[] args, int idx, String flag) {
        if (idx >= args.length) {
            throw new IllegalArgumentException("Missing value for " + flag);
        }
        return args[idx];
    }

    private static String normalizePackage(String pkg) {
        String p = pkg.trim().replace('.', '/');
        while (p.startsWith("/")) {
            p = p.substring(1);
        }
        if (!p.isEmpty() && !p.endsWith("/")) {
            p = p + "/";
        }
        return p;
    }

    private static void addClasspathEntries(List<Path> out, String value) {
        String[] parts = value.split(java.util.regex.Pattern.quote(File.pathSeparator));
        for (String part : parts) {
            String trimmed = part.trim();
            if (!trimmed.isEmpty()) {
                Path p = Path.of(trimmed);
                if (Files.isRegularFile(p)) {
                    out.add(p);
                }
            }
        }
    }

    public static void printUsage() {
        System.out.println("""
                AegisObfuscator - Java / Paper Plugin Bytecode Obfuscator
                Usage:
                  java -jar aegis-obfuscator.jar --in <input.jar> --out <output.jar> [options]

                Options:
                  --in <file>           Input JAR path (required)
                  --out <file>          Output obfuscated JAR path (required)
                  --mapping <file>      Write private deobfuscation mapping file
                  --package <prefix>    Package prefix to obfuscate (auto-detected from plugin.yml main)
                  --keep-class <fqcn>   Class name to keep unrenamed (repeatable)
                  --cp <jars>           Classpath JARs separated by OS path separator
                  --cp-file <file>      File containing classpath string (from Maven build-classpath)
                  --seed <long>         Deterministic PRNG seed (default: random SecureRandom seed)
                  --watermark <text>    Manifest X-Watermark tag (default: Protected by AegisObfuscator)
                  --no-strings          Disable string encryption
                  --no-names            Disable class/method/field renaming
                  --no-ints             Disable integer constant XOR obfuscation
                  --no-debug-strip      Keep SourceFile / LineNumberTable / LocalVariableTable
                  --no-verify           Skip ASM BasicVerifier pass on output classes
                  -h, --help            Show this help message
                """);
    }

    public Path inputJar() {
        return inputJar;
    }

    public Path outputJar() {
        return outputJar;
    }

    public Path mappingFile() {
        return mappingFile;
    }

    public String packagePrefix() {
        return packagePrefix;
    }

    public Set<String> keepClasses() {
        return keepClasses;
    }

    public List<Path> classpathJars() {
        return classpathJars;
    }

    public long seed() {
        return seed;
    }

    public boolean encryptStrings() {
        return encryptStrings;
    }

    public boolean renameSymbols() {
        return renameSymbols;
    }

    public boolean obfuscateInts() {
        return obfuscateInts;
    }

    public boolean stripDebug() {
        return stripDebug;
    }

    public boolean verifyBytecode() {
        return verifyBytecode;
    }

    public String watermark() {
        return watermark;
    }
}
