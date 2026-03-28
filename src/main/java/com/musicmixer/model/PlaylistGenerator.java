package com.musicmixer.model;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.HashMap;

public class PlaylistGenerator {
    private boolean uniqueFlag = true;
    private boolean balancedFlag = true;
    private boolean randomizedFlag = false;
    private boolean songBlacklistFlag = false;
    private boolean artistBlacklistFlag = false;
    private boolean wordBlacklistFlag = false;
    private HashMap<String, Integer> blacklistedSongs = new HashMap<>();
    private HashMap<String, Integer> blacklistedArtists = new HashMap<>();
    private List<String> blacklistedWords = new ArrayList<>();
    private HashMap<String, Integer> songIds = new HashMap<>();    
    // private String startingMix;

    // private List<Song> playlistSongs = new ArrayList<>();

    private List<Video> playlistVideos = new ArrayList<>();

    private void MixToVideos(Mixes mixes, Videos videos, String mixId, Songs songs) {
        for (List<String> videosElements : mixes.getMixMap().get(mixId).get(0).getVideos()) {
            for (String videoIds : videosElements) {
                Video videoElement = videos.getVideoMap().get(videoIds);
                Song songElement = songs.getSongMap().get(videoElement.getSongId());
                if (uniqueFlag && isDuplicate(songElement) || 
                  songBlacklistFlag && isBlacklistedSong(songElement) ||
                  artistBlacklistFlag && hasBlacklistedArtist(videoElement) || 
                  wordBlacklistFlag && hasBlacklistedWord(videoElement)) {
                    continue;
                }
                // playlistSongs.add(songs.getSongMap().get(videos.getVideoMap().get(videoIds).getSongId()));
                playlistVideos.add(videoElement);
            }
        }
    }

    private List<String> videoToIds() {
        List<String> playlistIds = new ArrayList<>();
        for (Video video : playlistVideos) {
            playlistIds.add(video.getId());
        }
        return playlistIds;
    }

    public List<String> generate(Mixes mixes, Videos videos, Songs songs, String mixId) {
        MixToVideos(mixes, videos, mixId, songs);
        if (balancedFlag) {
          balancePlaylist();
        } else if (randomizedFlag) {
          randomizePlaylist();
        }
        return videoToIds();
    }

    private void balancePlaylist() {
        playlistVideos.sort(Comparator.comparingDouble(Video::calculateAveragePosition));
        
        List<Video> result = new ArrayList<>();
        int left = 0;
        int right = playlistVideos.size() - 1;

        while (left <= right) {
            if (left == right) {
                result.add(playlistVideos.get(left));
            } else {
                result.add(playlistVideos.get(left));   // low
                result.add(playlistVideos.get(right));  // high
            }
            left++;
            right--;
        }
        playlistVideos = result;
    }

    private void randomizePlaylist() {
      Collections.shuffle(playlistVideos);
    }

    private boolean isDuplicate(Song songElement) {
        String songId = songElement.getId();
        if (songIds.containsKey(songId)) {
            return true;
        } else {
            songIds.put(songId, null);
            return false;
        }
    }
    private boolean isBlacklistedSong(Song song) {
      return blacklistedSongs.containsKey(song.getId());
    }
    private boolean hasBlacklistedArtist(Video video) {
      return blacklistedArtists.containsKey(video.getChannelId());
    }
    private boolean hasBlacklistedWord(Video video) {
      for (String word : blacklistedWords) {
        if ((video.getTitle() + video.getDescription()).toLowerCase().contains(word)) {
          return true;
        }
      }
      return false;
    }

    public void setUniqueFlag(boolean bool) {
      uniqueFlag = bool;
    }
    public void setbalancedFlag(boolean bool) {
      balancedFlag = bool;
    }
    public void setRandomizedFlag(boolean bool) {
      randomizedFlag = bool;
    }
    public void setSongBlacklistFlag(boolean bool) {
      songBlacklistFlag = bool;
    }
    public void setArtistBlacklistFlag(boolean bool) {
      artistBlacklistFlag = bool;
    }
    public void setWordBlacklistFlag(boolean bool) {
      wordBlacklistFlag = bool;
    }
    public void setBlacklistedSongs(HashMap<String, Integer> map) {
      blacklistedSongs = map;
    }
    public void setBlacklistedArtists(HashMap<String, Integer> map) {
      blacklistedArtists = map;
    }
    public void setBlacklistedWords(List<String> list) {
      blacklistedWords = list;
    }
}
