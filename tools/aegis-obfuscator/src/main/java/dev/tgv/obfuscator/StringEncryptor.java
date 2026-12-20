package dev.tgv.obfuscator;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Label;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

/**
 * Encrypts string literals using a per-build LCG XOR keystream encoded as pure ASCII Base64
 * and injects a tiny stateless runtime decryptor class into the output JAR.
 */
public final class StringEncryptor {
    private static final int MAX_UTF8_BYTES = 16000;

    private final String helperInternalName;
    private final String helperMethodName;
    private final int masterKey;
    private final int lcgMult;
    private final int lcgAdd;
    private final Random rng;
    private final AtomicInteger encryptedCount = new AtomicInteger();

    public StringEncryptor(String helperInternalName, String helperMethodName, long seed) {
        this.helperInternalName = helperInternalName;
        this.helperMethodName = helperMethodName;
        this.rng = new Random(seed ^ 0x5DEECE66DL);
        this.masterKey = rng.nextInt();
        // Hull-Dobell full-period LCG parameters: mult ≡ 1 (mod 4), add is odd.
        this.lcgMult = rng.nextInt(250_000) * 4 + 5;
        this.lcgAdd = rng.nextInt(500_000) * 2 + 1;
    }

    public ClassVisitor wrap(ClassVisitor cv) {
        return new ClassVisitor(Opcodes.ASM9, cv) {
            @Override
            public MethodVisitor visitMethod(
                    int access,
                    String name,
                    String descriptor,
                    String signature,
                    String[] exceptions
            ) {
                MethodVisitor mv = super.visitMethod(access, name, descriptor, signature, exceptions);
                if (mv == null) {
                    return null;
                }
                return new MethodVisitor(Opcodes.ASM9, mv) {
                    @Override
                    public void visitLdcInsn(Object value) {
                        if (value instanceof String s && !s.isEmpty()) {
                            byte[] utf8 = s.getBytes(StandardCharsets.UTF_8);
                            if (utf8.length <= MAX_UTF8_BYTES) {
                                int key = rng.nextInt();
                                String encoded = encrypt(utf8, key);
                                super.visitLdcInsn(encoded);
                                super.visitLdcInsn(key);
                                super.visitMethodInsn(
                                        Opcodes.INVOKESTATIC,
                                        helperInternalName,
                                        helperMethodName,
                                        "(Ljava/lang/String;I)Ljava/lang/String;",
                                        false
                                );
                                encryptedCount.incrementAndGet();
                                return;
                            }
                        }
                        super.visitLdcInsn(value);
                    }
                };
            }
        };
    }

    private String encrypt(byte[] utf8, int key) {
        byte[] out = new byte[utf8.length];
        int state = key ^ masterKey;
        for (int i = 0; i < utf8.length; i++) {
            state = state * lcgMult + lcgAdd;
            out[i] = (byte) (utf8[i] ^ (state >>> 16));
        }
        return Base64.getEncoder().encodeToString(out);
    }

    public byte[] generateHelperClass() {
        ClassWriter cw = new ClassWriter(ClassWriter.COMPUTE_MAXS | ClassWriter.COMPUTE_FRAMES);
        cw.visit(
                Opcodes.V21,
                Opcodes.ACC_PUBLIC | Opcodes.ACC_FINAL | Opcodes.ACC_SUPER,
                helperInternalName,
                null,
                "java/lang/Object",
                null
        );

        // Private constructor
        MethodVisitor init = cw.visitMethod(Opcodes.ACC_PRIVATE, "<init>", "()V", null, null);
        init.visitCode();
        init.visitVarInsn(Opcodes.ALOAD, 0);
        init.visitMethodInsn(Opcodes.INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
        init.visitInsn(Opcodes.RETURN);
        init.visitMaxs(0, 0);
        init.visitEnd();

        // public static String <helperMethodName>(String s, int k)
        MethodVisitor mv = cw.visitMethod(
                Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC,
                helperMethodName,
                "(Ljava/lang/String;I)Ljava/lang/String;",
                null,
                null
        );
        mv.visitCode();
        mv.visitMethodInsn(
                Opcodes.INVOKESTATIC,
                "java/util/Base64",
                "getDecoder",
                "()Ljava/util/Base64$Decoder;",
                false
        );
        mv.visitVarInsn(Opcodes.ALOAD, 0);
        mv.visitMethodInsn(
                Opcodes.INVOKEVIRTUAL,
                "java/util/Base64$Decoder",
                "decode",
                "(Ljava/lang/String;)[B",
                false
        );
        mv.visitVarInsn(Opcodes.ASTORE, 2);

        mv.visitVarInsn(Opcodes.ILOAD, 1);
        mv.visitLdcInsn(masterKey);
        mv.visitInsn(Opcodes.IXOR);
        mv.visitVarInsn(Opcodes.ISTORE, 3);

        mv.visitInsn(Opcodes.ICONST_0);
        mv.visitVarInsn(Opcodes.ISTORE, 4);

        Label loopStart = new Label();
        Label loopEnd = new Label();
        mv.visitLabel(loopStart);
        mv.visitVarInsn(Opcodes.ILOAD, 4);
        mv.visitVarInsn(Opcodes.ALOAD, 2);
        mv.visitInsn(Opcodes.ARRAYLENGTH);
        mv.visitJumpInsn(Opcodes.IF_ICMPGE, loopEnd);

        mv.visitVarInsn(Opcodes.ILOAD, 3);
        mv.visitLdcInsn(lcgMult);
        mv.visitInsn(Opcodes.IMUL);
        mv.visitLdcInsn(lcgAdd);
        mv.visitInsn(Opcodes.IADD);
        mv.visitVarInsn(Opcodes.ISTORE, 3);

        mv.visitVarInsn(Opcodes.ALOAD, 2);
        mv.visitVarInsn(Opcodes.ILOAD, 4);
        mv.visitVarInsn(Opcodes.ALOAD, 2);
        mv.visitVarInsn(Opcodes.ILOAD, 4);
        mv.visitInsn(Opcodes.BALOAD);
        mv.visitVarInsn(Opcodes.ILOAD, 3);
        mv.visitIntInsn(Opcodes.BIPUSH, 16);
        mv.visitInsn(Opcodes.IUSHR);
        mv.visitInsn(Opcodes.IXOR);
        mv.visitInsn(Opcodes.I2B);
        mv.visitInsn(Opcodes.BASTORE);

        mv.visitIincInsn(4, 1);
        mv.visitJumpInsn(Opcodes.GOTO, loopStart);

        mv.visitLabel(loopEnd);
        mv.visitTypeInsn(Opcodes.NEW, "java/lang/String");
        mv.visitInsn(Opcodes.DUP);
        mv.visitVarInsn(Opcodes.ALOAD, 2);
        mv.visitFieldInsn(
                Opcodes.GETSTATIC,
                "java/nio/charset/StandardCharsets",
                "UTF_8",
                "Ljava/nio/charset/Charset;"
        );
        mv.visitMethodInsn(
                Opcodes.INVOKESPECIAL,
                "java/lang/String",
                "<init>",
                "([BLjava/nio/charset/Charset;)V",
                false
        );
        mv.visitInsn(Opcodes.ARETURN);
        mv.visitMaxs(0, 0);
        mv.visitEnd();

        cw.visitEnd();
        return cw.toByteArray();
    }

    public String helperInternalName() {
        return helperInternalName;
    }

    public int encryptedCount() {
        return encryptedCount.get();
    }
}
