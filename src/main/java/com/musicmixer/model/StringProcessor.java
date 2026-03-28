package com.musicmixer.model;
import java.text.Normalizer;
import java.util.Locale;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

// import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;

public class StringProcessor {
    public static String simplify(String s) {
        return Normalizer.normalize(s, Normalizer.Form.NFKC)
            .toLowerCase(Locale.ROOT)
            .replaceAll("[^\\p{L}\\p{N}\\s]", " ")
            .replaceAll(
              "(?i)\\b(official|mv|cover|feat|ft|channel|topic|youtube|tv|from|ch|hololive|en|id|アニメ|music)\\b", 
              " "
            )
            .replaceAll(
              "(?i)\\b(video|by|english|sv|sv2|synthv|original|song|ver|edit|soundtrack|remix|of|the|ver|version)\\b", 
              " "
            )
            .replaceAll(
              "(?i)\\b(live|arrange|acoustic|anniversary)\\b", 
              " "
            )
            .replaceAll("\\s+", " ")
            .strip();
    }

    public static List<String> splitByScript(String input) {
        List<String> result = new ArrayList<>();
        if (input == null || input.isEmpty()) return result;

        StringBuilder current = new StringBuilder();
        Character.UnicodeScript prevScript = null;

        for (char c : input.toCharArray()) {

            // Keep spaces, but don't let them affect script detection
            if (Character.isWhitespace(c)) {
                current.append(c);
                continue;
            }

            Character.UnicodeScript script = Character.UnicodeScript.of(c);

            // Ignore punctuation/symbols for script comparison
            if (script == Character.UnicodeScript.COMMON ||
                script == Character.UnicodeScript.INHERITED) {
                current.append(c);
                continue;
            }

            // Group Japanese scripts together
            if (script == Character.UnicodeScript.HIRAGANA ||
                script == Character.UnicodeScript.KATAKANA ||
                script == Character.UnicodeScript.HAN) {
                script = Character.UnicodeScript.HAN;
            }

            // Split only if script changes
            if (prevScript != null && script != prevScript && current.toString().trim().length() > 1) {
                result.add(current.toString().trim());
                current.setLength(0);
            }

            current.append(c);
            prevScript = script;
        }

        if (current.toString().trim().length() > 1) {
            result.add(current.toString().trim());
        }

        return result;
    }

    public static String removeArtists(String s, Artists artists) {
        String[] words = s.split(" ");
        StringBuilder result = new StringBuilder();

        int maxWords = artists.getArtistMap().keySet().stream()
            .mapToInt(a -> a.split(" ").length)
            .max()
            .orElse(1);

        int i = 0;

        while (i < words.length) {
            boolean matched = false;

            // Try longest match first (greedy)
            for (int len = maxWords; len > 0; len--) {
                if (i + len > words.length) continue;

                String phrase = String.join(" ", Arrays.copyOfRange(words, i, i + len));

                if (artists.contains(phrase)) {
                    i += len; // skip matched artist
                    matched = true;
                    break;
                }
            }

            if (!matched) {
                result.append(words[i]).append(" ");
                i++;
            }
        }

        return result.toString().trim();
    }

    public static Set<String> toWordSet(String s) {
        if (s.isEmpty()) return new HashSet<>();
        return new HashSet<>(Arrays.asList(s.split(" ")));
    }

    boolean strongOverlap(Set<String> a, Set<String> b) {
        Set<String> intersection = new HashSet<>(a);
        intersection.retainAll(b);

        int minSize = Math.min(a.size(), b.size());

        return intersection.size() >= Math.max(1, minSize);
    }
}
