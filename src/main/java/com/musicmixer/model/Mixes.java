package com.musicmixer.model;
// import com.google.api.services.youtube.model.PlaylistItem;

import ai.onnxruntime.OrtException;

import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Collections;

// import java.time.Instant;
// import java.time.Duration;

import org.apache.commons.collections4.queue.CircularFifoQueue;

public class Mixes {
    private HashMap<String, CircularFifoQueue<Mix>> mixMap = new HashMap<>();

    public void processPlaylist(
        List<PlaylistElement> playlist, String playlistId, Videos videos, 
        Artists artists, SimilaritySearcher embedder, Songs songs) throws OrtException {
            Mix newMix = new Mix(playlistId); 

            for (int i = 0; i < playlist.size(); i++) {
                PlaylistElement element= playlist.get(i);
                String videoOwnerChannelTitle = element.getSnippet().getVideoOwnerChannelTitle();
                newMix.updateHashMap(element, i);

                List<String> channelTitles = StringProcessor.splitByScript(StringProcessor.simplify(videoOwnerChannelTitle));
                for (int j = 0; j < channelTitles.size(); j++) {
                    String channelTitle = StringProcessor.simplify(channelTitles.get(j));
                    channelTitles.set(j, channelTitle);
                    artists.addArtist(channelTitle);
                }

                videos.processPlaylistElement(element, channelTitles, artists, embedder, songs);
            }

            newMix.processHashMap(playlist);
            List<List<String>> sections = newMix.getVideos();
            int numberOfSections = Collections.max(newMix.getSectionOrder());

            for (int i = 0; i < sections.size(); i++) {
                List<String> section = sections.get(i);
                for (String videoId : section) {
                    videos.updateRecentPositions(videoId, i, numberOfSections);
                }
            }
            updateMixMap(newMix);
    }

    private void updateMixMap(Mix mix) {
        String id = mix.getId();
        if (!mixMap.containsKey(id)) {
            mixMap.put(id, new CircularFifoQueue<>());
        }
        mixMap.get(id).add(mix);
    }

    public HashMap<String, CircularFifoQueue<Mix>> getMixMap() {
        return mixMap;
    }

}

class IntPair {
    private int firstInt;
    private int secondInt;

    public IntPair(int a, int b) {
        firstInt = a;
        secondInt = b;
    }

    public int first() {
        return firstInt;
    }

    public int second() {
        return secondInt;
    }
}

class Mix {
    private String id;
    private Double creationTime;
    private List<Integer> sectionOrder = new ArrayList<>();
    private List<List<String>> videos = new ArrayList<>();
    private HashMap<String, List<Integer>> mappedVideoIds = new HashMap<>();;

    private IntPair findInStartsOfSection(String videoId) {
        int i = 0;
        for (List<String> videoSection : videos) {
            if (videoSection.get(0).equals(videoId)) {
                return new IntPair(i, videoSection.size());
            }
            i++;
        }
        return new IntPair(-1, -1);
    }

    public Mix(){}

    public Mix(String paramId) {
        id = paramId;
        // creationTime = Instant.now();
    }

    public String getId() {
        return id;
    }

    public Double getCreationTime() {
        return creationTime;
    }

    // public HashMap<String, List<Integer>> getMappedVideoIds() {
    //     return mappedVideoIds;
    // }

    public List<Integer> getSectionOrder() {
        return sectionOrder;
    }

    public List<List<String>> getVideos() {
        return videos;
    }

    public Double calculateAge() {
        return 0.0;
        // return Duration.between(creationTime, Instant.now());
    }

    public void updateHashMap(PlaylistElement element, Integer videoPosition) {
        String videoId = element.getContentDetails().getVideoId();
        if (mappedVideoIds.containsKey(videoId)) {
            mappedVideoIds.get(videoId).add(videoPosition);
        } else {
            mappedVideoIds.put(videoId, new ArrayList<Integer>(Arrays.asList(videoPosition)));
        }
    }

    public void processHashMap(List<PlaylistElement> playlist) {
        if (mappedVideoIds.size() <= 0) {
            return;
        }

        List<String> videoSection = new ArrayList<>();
        int foundSections = -1;

        for (int i = 0; i < playlist.size(); i++) {
            PlaylistElement item = playlist.get(i);
            String videoId = item.getContentDetails().getVideoId();
            
            if (i == 0) {
              videoSection.add(videoId);
              continue;
            }

            // If item is start of an already known section, 
            // Save videoSection to ideos, empty videoSection, and skip already known section
            // Continue
            IntPair knownSection = findInStartsOfSection(videoId);
            int knownSectionIndex = knownSection.first();
            int knownSectionSize = knownSection.second();
            if (knownSectionIndex > -1) {

                if (videoSection.size() > 0) {
                    foundSections += 1;
                    sectionOrder.add(foundSections);
                    videos.add(videoSection);
                    videoSection = new ArrayList<>();
                }

                i += knownSectionSize - 1;
                sectionOrder.add(knownSectionIndex);
                continue;
            }

            // If item is not part of a group because of either (or both)
            // 1. It does not occur at same frequency as previous element
            // 2. It's appearance indices are not +1 of previous element's appearance indices
            // Save videoSection to videos and empty videoSection
            // Do NOT continue (i.e. not skipping rest of loop)
            PlaylistElement prevItem = playlist.get(i - 1);
            String prevVideoId = prevItem.getContentDetails().getVideoId();
            List<Integer> indices = mappedVideoIds.get(videoId);
            List<Integer> prevIndices = mappedVideoIds.get(prevVideoId);
            List<Integer> copyIndices = new ArrayList<>();
            for (Integer j : prevIndices) {
                copyIndices.add(j + 1);
            }
            if (!indices.equals(copyIndices)) {
                if (videoSection.size() > 0) {
                    foundSections += 1;
                    sectionOrder.add(foundSections);
                    videos.add(videoSection);
                    videoSection = new ArrayList<>();
                }
            }

            // If video is part of a group, add to it and move on
            videoSection.add(videoId);
        }
        mappedVideoIds = null;

    }
}