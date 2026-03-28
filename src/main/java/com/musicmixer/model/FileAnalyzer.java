package com.musicmixer.model;
import java.util.*;

import ai.onnxruntime.OrtException;

// import java.nio.file.*;
import java.io.IOException;

public class FileAnalyzer {

    public static int findBoundary(List<String> songs, double threshold) {

        Set<String> seen = new HashSet<>();

        for (int i = 0; i < songs.size(); i++) {

            seen.add(songs.get(i));

            int totalBelow = songs.size() - i - 1;
            if (totalBelow == 0) {
                return i;
            }

            int duplicatesBelow = 0;

            for (int j = i + 1; j < songs.size(); j++) {
                if (seen.contains(songs.get(j))) {
                    duplicatesBelow++;
                }
            }

            double ratio = (double) duplicatesBelow / totalBelow;

            if (ratio >= threshold) {
                return i;
            }
        }

        return -1;
    }

    public static void main(String[] args) throws IOException, OrtException {

        // SimilaritySearcher testSearch = new SimilaritySearcher();

        // // String s1 = "Title: Trickle • Monitoring (English Cover) – Deco*27, Artist: Trickle";
        // String s1 = "title monitoring monitoring artist trickle deco*27 ";
        // // String s2 = "Title: DECO*27 - Monitoring feat. Hatsune Miku, Artist: DECO*27";
        // String s2 = "title monitoring monitoring artist deco*27 hatsune miku";

        // // String s3 = "Title: Live in Life - Will Stetson [MV]【Hu Tao Fansong, Artist: Will Stetson";
        // String s3 = "title live in life Hu Tao live in life Hu Tao artist will stetson";
        // // String s4 = "Title: Live in Life (Will Stetson) w/ gypsy jazz guitar / KiAme [Hu Tao Fansong]【Cover, Artist: KiAme";
        // String s4 = "title live in life gypsy Hu Tao live in life gypsy Hu Tao artist kiame will stetson";

        // String s5 = "title iris out kenshi yonezu iris out kenshi yonezu artist trickle";
        // String s6 = "The puppy has a lot of warmth";

        // String s7 = "title iris out chainsaw man reze arc op iris out chainsaw man reze arc op artist will stetson ";

        // System.out.println(testSearch.compare(s5, s7));
    }
}