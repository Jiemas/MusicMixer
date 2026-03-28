package com.musicmixer.model;

import java.util.HashMap;

import ai.onnxruntime.OrtException;

import java.util.List;

public class Videos {
    private HashMap<String, Video> videoMap = new HashMap<>();

    public void processPlaylistElement(
        PlaylistElement element, List<String> simpleChannelTitles, Artists artists, 
        SimilaritySearcher embedder, Songs songs) throws OrtException {
            String videoId = element.getContentDetails().getVideoId();
            if (videoMap.containsKey(videoId)) {
                return;
            }

            Video newVideo = new Video(element, embedder, simpleChannelTitles, artists);
            videoMap.put(videoId, newVideo);
            songs.processVideo(this, newVideo);
    }

    public HashMap<String, Video> getVideoMap() {
        return videoMap;
    }

    public void updateRecentPositions(String videoId, int position, int maxPosition) {
        videoMap.get(videoId).queue((int) (((double) position / (double) maxPosition) * 100));
    }

}