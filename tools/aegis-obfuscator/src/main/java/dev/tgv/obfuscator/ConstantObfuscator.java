package dev.tgv.obfuscator;

import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

/**
 * Replaces integer constants (outside {-1, 0, 1}) in method bytecode with
 * randomized XOR expressions. Net stack delta is unchanged (+1), preserving
 * original StackMapTable frames with COMPUTE_MAXS.
 */
public final class ConstantObfuscator {
    private final Random rng;
    private final AtomicInteger count = new AtomicInteger();

    public ConstantObfuscator(long seed) {
        this.rng = new Random(seed ^ 0xA5A55A5AL);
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
                    public void visitInsn(int opcode) {
                        switch (opcode) {
                            case Opcodes.ICONST_2 -> emitXor(mv, 2);
                            case Opcodes.ICONST_3 -> emitXor(mv, 3);
                            case Opcodes.ICONST_4 -> emitXor(mv, 4);
                            case Opcodes.ICONST_5 -> emitXor(mv, 5);
                            default -> super.visitInsn(opcode);
                        }
                    }

                    @Override
                    public void visitIntInsn(int opcode, int operand) {
                        if ((opcode == Opcodes.BIPUSH || opcode == Opcodes.SIPUSH)
                                && (operand < -1 || operand > 1)) {
                            emitXor(mv, operand);
                        } else {
                            super.visitIntInsn(opcode, operand);
                        }
                    }

                    @Override
                    public void visitLdcInsn(Object value) {
                        if (value instanceof Integer iv && (iv < -1 || iv > 1)) {
                            emitXor(mv, iv);
                        } else {
                            super.visitLdcInsn(value);
                        }
                    }
                };
            }
        };
    }

    private void emitXor(MethodVisitor mv, int value) {
        int key = rng.nextInt();
        mv.visitLdcInsn(value ^ key);
        mv.visitLdcInsn(key);
        mv.visitInsn(Opcodes.IXOR);
        count.incrementAndGet();
    }

    public int obfuscatedCount() {
        return count.get();
    }
}
