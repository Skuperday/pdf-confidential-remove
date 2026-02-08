package org.example;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class RedactionRules {
    private final List<Pattern> regexps;
    private final List<String> exact;
    private final List<String> startFrom;

    private RedactionRules(List<Pattern> regexps, List<String> exact, List<String> startFrom) {
        this.regexps = regexps;
        this.exact = exact;
        this.startFrom = startFrom;
    }

    public static RedactionRules fromConfig(ConfigProperties config) {
        List<Pattern> regexps = new ArrayList<>();
        for (String regex : safeList(config.getRegexps())) {
            if (!isBlank(regex)) {
                regexps.add(Pattern.compile(regex));
            }
        }

        List<String> exact = new ArrayList<>();
        for (String value : safeList(config.getExactCases())) {
            if (!isBlank(value)) {
                exact.add(value);
            }
        }

        List<String> startFrom = new ArrayList<>();
        for (String value : safeList(config.getStartFroms())) {
            if (!isBlank(value)) {
                startFrom.add(value);
            }
        }

        return new RedactionRules(regexps, exact, startFrom);
    }

    public boolean isEmpty() {
        return regexps.isEmpty() && exact.isEmpty() && startFrom.isEmpty();
    }

    public List<Span> findSpans(String line) {
        List<Span> spans = new ArrayList<>();
        String normalized = TextNormalizer.normalizeLine(line);
        String matchLine = TextNormalizer.normalizeForMatch(normalized);

        for (Pattern pattern : regexps) {
            Matcher m = pattern.matcher(normalized);
            while (m.find()) {
                spans.add(new Span(m.start(), m.end()));
            }
        }

        for (String value : exact) {
            String key = TextNormalizer.normalizeForMatch(value);
            if (!key.isEmpty() && matchLine.contains(key)) {
                spans.add(new Span(0, line.length()));
            }
        }

        for (String value : startFrom) {
            String key = TextNormalizer.normalizeForMatch(value);
            if (!key.isEmpty() && matchLine.startsWith(key)) {
                spans.add(new Span(0, line.length()));
            }
        }

        return mergeSpans(spans);
    }

    private List<Span> mergeSpans(List<Span> spans) {
        if (spans.isEmpty()) {
            return spans;
        }
        spans.sort((a, b) -> Integer.compare(a.start(), b.start()));
        List<Span> merged = new ArrayList<>();
        Span current = spans.get(0);
        for (int i = 1; i < spans.size(); i++) {
            Span next = spans.get(i);
            if (next.start() <= current.end()) {
                current = new Span(current.start(), Math.max(current.end(), next.end()));
            } else {
                merged.add(current);
                current = next;
            }
        }
        merged.add(current);
        return merged;
    }

    private static List<String> safeList(List<String> list) {
        return list == null ? List.of() : list;
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
