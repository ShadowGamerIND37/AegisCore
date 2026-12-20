package dev.tgv.obfuscator;

import java.util.HashSet;
import java.util.Locale;
import java.util.Random;
import java.util.Set;

/**
 * Generates confusing yet valid JVM identifiers.
 * Class names are strictly lowercase so archives unpack safely on
 * case-insensitive filesystems (Windows / macOS) as well as Linux.
 */
public final class NameGenerator {
    private static final char[] CLASS_LEAD = {'l', 'i', 'o'};
    private static final char[] CLASS_TAIL = {'l', 'i', 'o', '0', '1'};
    private static final char[] MEMBER_LEAD = {'l', 'I', 'o', 'O'};
    private static final char[] MEMBER_TAIL = {'l', 'I', '1', 'o', 'O', '0'};

    private final Random rng;
    private final Set<String> usedClassNamesLower = new HashSet<>();
    private final Set<String> usedMemberNames = new HashSet<>();

    public NameGenerator(long seed) {
        this.rng = new Random(seed);
    }

    public void reserveClassName(String internalName) {
        usedClassNamesLower.add(internalName.toLowerCase(Locale.ROOT));
    }

    public void reserveMemberName(String name) {
        usedMemberNames.add(name);
    }

    public String nextClassToken(int minLen) {
        int len = Math.max(2, minLen);
        while (true) {
            for (int attempt = 0; attempt < 64; attempt++) {
                String candidate = randomId(CLASS_LEAD, CLASS_TAIL, len);
                if (usedClassNamesLower.add(candidate.toLowerCase(Locale.ROOT))) {
                    return candidate;
                }
            }
            len++;
        }
    }

    public String nextClassName(String pkgPrefix) {
        int len = 3;
        while (true) {
            for (int attempt = 0; attempt < 64; attempt++) {
                String token = randomId(CLASS_LEAD, CLASS_TAIL, len);
                String full = pkgPrefix + token;
                if (usedClassNamesLower.add(full.toLowerCase(Locale.ROOT))) {
                    return full;
                }
            }
            len++;
        }
    }

    public String nextInnerToken(String mappedOuter) {
        int len = 2;
        while (true) {
            for (int attempt = 0; attempt < 64; attempt++) {
                String token = randomId(CLASS_LEAD, CLASS_TAIL, len);
                String full = mappedOuter + "$" + token;
                if (usedClassNamesLower.add(full.toLowerCase(Locale.ROOT))) {
                    return token;
                }
            }
            len++;
        }
    }

    public String nextMemberName() {
        int len = 2;
        while (true) {
            for (int attempt = 0; attempt < 64; attempt++) {
                String candidate = randomId(MEMBER_LEAD, MEMBER_TAIL, len);
                if (usedMemberNames.add(candidate)) {
                    return candidate;
                }
            }
            len++;
        }
    }

    private String randomId(char[] lead, char[] tail, int len) {
        char[] buf = new char[len];
        buf[0] = lead[rng.nextInt(lead.length)];
        for (int i = 1; i < len; i++) {
            buf[i] = tail[rng.nextInt(tail.length)];
        }
        return new String(buf);
    }
}
