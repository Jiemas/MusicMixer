package com.musicmixer.model;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;
import java.util.Set;
import java.util.HashSet;

class Song {
    private List<String> videoIds = new ArrayList<>();
    private float[] centroid;
    private Set<String> canonicalWords = null;
    private String id;
    private Double averagePosition = 0.0;

    public Song() {};

    public Song(String argId) {
        id = argId;
    }

    public void addVideo(Video video) {
        video.setSongId(id);
        float[] emb = video.getEmbed();
        float count = videoIds.size();

        if (centroid == null) {
            centroid = emb.clone();
        } else {
            for (int i = 0; i < centroid.length; i++) {
                centroid[i] = (centroid[i] * count + emb[i]) / (count + 1);
            }
        }

        Set<String> words = StringProcessor.toWordSet(video.getSimpleTitle());

        if (canonicalWords == null) {
            canonicalWords = new HashSet<>(words);
        } else {
            canonicalWords.retainAll(words); // intersection
        }

        videoIds.add(video.getId());
        averagePosition += (video.calculateAveragePosition() - averagePosition) / videoIds.size();
    }

    public List<String> getVideoIds() {
        return videoIds;
    }
    public float[] getCentroid() {
        return centroid;
    }
    public Set<String> getCanonicalWords() {
        return canonicalWords;
    }
    public Double getAveragePosition() {
        return averagePosition;
    }
    public String getId() {
        return id;
    }

}

public class Songs {

    private HashMap<String, Song> songMap = new HashMap<>();

    public void processVideo(Videos videos, Video video) {
        if (songMap.size() <= 0) {
            String newId = UUID.randomUUID().toString();
            Song newSong = new Song(newId);
            newSong.addVideo(video);
            songMap.put(newId, newSong);
            return;
        }

        Song bestMatch = null;
        double bestScore = 0;

        for (Song song : songMap.values()) {
            double similarity = SimilaritySearcher.cosine(
                video.getEmbed(),
                song.getCentroid()
            );
            if (similarity > bestScore) {
                bestScore = similarity;
                bestMatch = song;
            }
        }

        Set<String> canonical = bestMatch.getCanonicalWords();
        if (bestScore > 0.65 && canonical != null && !canonical.isEmpty() 
            && StringProcessor.toWordSet(video.getSimpleTitle()).containsAll(canonical)) {
                bestMatch.addVideo(video);
        } else {
            String newId = UUID.randomUUID().toString();
            Song newSong = new Song(newId);
            newSong.addVideo(video);
            songMap.put(newId, newSong);
        }
    }

    public HashMap<String, Song> getSongMap() {
        return songMap;
    }

}