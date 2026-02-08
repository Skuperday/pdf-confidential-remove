package org.example;

public final class TextNormalizer {
    private TextNormalizer() {
    }

    public static String normalizeLine(String line) {
        if (line == null || line.isEmpty()) {
            return line;
        }
        StringBuilder sb = new StringBuilder(line.length());
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (isWeirdSpace(ch)) {
                sb.append(' ');
            } else {
                sb.append(ch);
            }
        }
        return sb.toString();
    }

    public static String normalizeForMatch(String line) {
        if (line == null || line.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder(line.length());
        boolean lastWasSpace = false;
        int i = 0;
        while (i < line.length() && isIgnorablePrefixChar(line.charAt(i))) {
            i++;
        }
        for (; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (isWeirdSpace(ch) || Character.isWhitespace(ch)) {
                if (!lastWasSpace) {
                    sb.append(' ');
                    lastWasSpace = true;
                }
                continue;
            }
            lastWasSpace = false;
            sb.append(Character.toLowerCase(ch));
        }
        return sb.toString().trim();
    }

    private static boolean isIgnorablePrefixChar(char ch) {
        return Character.isWhitespace(ch)
            || ch == ':' || ch == '-' || ch == '–' || ch == '—'
            || ch == '.' || ch == ')' || ch == '(' || ch == '•' || ch == '·';
    }

    private static boolean isWeirdSpace(char ch) {
        return ch == '\u00A0'
            || ch == '\u1680'
            || ch == '\u180E'
            || ch == '\u2000'
            || ch == '\u2001'
            || ch == '\u2002'
            || ch == '\u2003'
            || ch == '\u2004'
            || ch == '\u2005'
            || ch == '\u2006'
            || ch == '\u2007'
            || ch == '\u2008'
            || ch == '\u2009'
            || ch == '\u200A'
            || ch == '\u200B'
            || ch == '\u202F'
            || ch == '\u205F'
            || ch == '\u3000';
    }
}
