import java.util.*;

/** Minimal JSON helpers (standard library only): build strings, parse flat objects. */
public final class Json {
    private Json() {}

    public static String esc(String s) {
        StringBuilder b = new StringBuilder();
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"': b.append("\\\""); break;
                case '\\': b.append("\\\\"); break;
                case '\n': b.append("\\n"); break;
                case '\r': b.append("\\r"); break;
                case '\t': b.append("\\t"); break;
                default:
                    if (c < 0x20) b.append(String.format("\\u%04x", (int) c));
                    else b.append(c);
            }
        }
        return b.toString();
    }

    public static String str(String s) { return "\"" + esc(s == null ? "" : s) + "\""; }

    public static String array(List<String> items) { return "[" + String.join(",", items) + "]"; }

    /** Parses a flat JSON object such as {"a":"x","b":5}. Values are returned as strings. */
    public static Map<String, String> parseObject(String text) {
        Map<String, String> map = new HashMap<>();
        int[] p = {0};
        skip(text, p);
        expect(text, p, '{');
        skip(text, p);
        if (peek(text, p) == '}') { p[0]++; return map; }
        while (true) {
            skip(text, p);
            String key = readString(text, p);
            skip(text, p);
            expect(text, p, ':');
            skip(text, p);
            String val;
            if (peek(text, p) == '"') {
                val = readString(text, p);
            } else {
                int start = p[0];
                while (p[0] < text.length() && ",}".indexOf(text.charAt(p[0])) < 0) p[0]++;
                val = text.substring(start, p[0]).trim();
                if (val.equals("null")) val = "";
            }
            map.put(key, val);
            skip(text, p);
            char c = peek(text, p);
            if (c == ',') { p[0]++; continue; }
            if (c == '}') { p[0]++; break; }
            throw new IllegalArgumentException("Invalid JSON body");
        }
        return map;
    }

    private static char peek(String t, int[] p) { return p[0] < t.length() ? t.charAt(p[0]) : 0; }

    private static void skip(String t, int[] p) {
        while (p[0] < t.length() && Character.isWhitespace(t.charAt(p[0]))) p[0]++;
    }

    private static void expect(String t, int[] p, char c) {
        if (peek(t, p) != c) throw new IllegalArgumentException("Invalid JSON body");
        p[0]++;
    }

    private static String readString(String t, int[] p) {
        expect(t, p, '"');
        StringBuilder b = new StringBuilder();
        while (true) {
            if (p[0] >= t.length()) throw new IllegalArgumentException("Invalid JSON body");
            char c = t.charAt(p[0]++);
            if (c == '"') break;
            if (c == '\\') {
                if (p[0] >= t.length()) throw new IllegalArgumentException("Invalid JSON body");
                char e = t.charAt(p[0]++);
                switch (e) {
                    case 'n': b.append('\n'); break;
                    case 't': b.append('\t'); break;
                    case 'r': b.append('\r'); break;
                    case 'u':
                        if (p[0] + 4 > t.length()) throw new IllegalArgumentException("Invalid JSON body");
                        b.append((char) Integer.parseInt(t.substring(p[0], p[0] + 4), 16));
                        p[0] += 4;
                        break;
                    default: b.append(e);
                }
            } else {
                b.append(c);
            }
        }
        return b.toString();
    }
}
