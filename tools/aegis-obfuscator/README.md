# AegisObfuscator

Standalone Java 21 / Paper plugin bytecode obfuscation tool built with OW2 ASM (`9.10.1`).

## Protections Applied
1. **String Encryption (`StringEncryptor`)** — Replaces non-empty string literals in target-package bytecode with per-string LCG-XOR ciphertexts encoded as pure ASCII Base64, decrypted at runtime by a stateless injected decryptor class using randomized per-build Hull-Dobell LCG parameters and master key.
2. **Safe Symbol Remapping (`NameObfuscator` + `HierarchyInfo`)** — Flattens subpackages into the plugin's root package and renames classes, fields, and non-API methods (using Union-Find across override hierarchies and full classpath + JDK 21 resolution).
   - Class names are strictly lowercase (`l`/`i`/`o`/`0`/`1`) so JARs unpack safely on Windows, macOS, and Linux.
   - Automatically preserves `plugin.yml` / `paper-plugin.yml` entry classes (`main`, `loader`, `bootstrapper`), `META-INF/services/*` entries, `@EventHandler` methods, `enum` constants/`values()`/`valueOf()`, `record` fields/accessors, functional-interface / lambda target methods, serialization hooks, native/bridge methods, and external API overrides.
3. **Integer Constant Obfuscation (`ConstantObfuscator`)** — Replaces integer constants outside `{-1, 0, 1}` in method bodies with randomized `a ^ b` XOR expressions without altering `StackMapTable` frames.
4. **Debug Info Stripping** — Strips `SourceFile`, `SourceDebugExtension`, `LineNumberTable`, `LocalVariableTable`, `LocalVariableTypeTable`, and `MethodParameters`.
5. **Bytecode Verification (`ClassVerifier`)** — Runs ASM `BasicVerifier` over every concrete method in the output JAR and fails immediately if any class is invalid.

## Build the Tool

```bash
mvn -f tools/aegis-obfuscator/pom.xml -B -DskipTests clean package
```

Produces the self-contained executable JAR: `tools/aegis-obfuscator/target/aegis-obfuscator.jar`.

## Build AegisCore (Plain + Obfuscated)

```bash
./scripts/build.sh
```

Or manually:

```bash
mvn -f tools/aegis-obfuscator/pom.xml -B -DskipTests clean package
mvn -B -DskipTests clean package
```

When `tools/aegis-obfuscator/target/aegis-obfuscator.jar` exists, the `obfuscate` profile in the root `pom.xml` activates automatically and outputs both:
- `target/AegisCore-{version}.jar` (non-obfuscated)
- `target/AegisCore-obf-{version}.jar` (obfuscated)

## Standalone CLI Usage

```bash
java -jar tools/aegis-obfuscator/target/aegis-obfuscator.jar \
  --in target/AegisCore-1.0.0.jar \
  --out target/AegisCore-obf-1.0.0.jar \
  --cp-file target/obf-classpath.txt \
  --mapping private-mapping.txt
```

> Keep `--mapping` files private (never publish them to public releases) so you can deobfuscate crash stack traces without helping crackers.

Run with `--help` to see all available flags (`--package`, `--keep-class`, `--seed`, `--watermark`, `--no-strings`, `--no-names`, `--no-ints`, `--no-debug-strip`, `--no-verify`).
