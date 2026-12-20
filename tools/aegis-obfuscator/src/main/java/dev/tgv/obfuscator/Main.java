package dev.tgv.obfuscator;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        if (args.length == 0) {
            ObfuscatorConfig.printUsage();
            System.exit(1);
        }
        try {
            ObfuscatorConfig config = ObfuscatorConfig.parse(args);
            ObfuscatorEngine.run(config);
        } catch (IllegalArgumentException ex) {
            System.err.println("[AegisObfuscator] Error: " + ex.getMessage());
            System.err.println("Run with --help for usage.");
            System.exit(1);
        } catch (Exception ex) {
            System.err.println("[AegisObfuscator] Failed: " + ex.getMessage());
            ex.printStackTrace(System.err);
            System.exit(2);
        }
    }
}
