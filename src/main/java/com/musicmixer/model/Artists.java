package com.musicmixer.model;

// import java.util.List;
import java.util.HashMap;

public class Artists {
    private static HashMap<String, Character> artistMap = new HashMap<>();;

    public void addArtist(String title) {
        if (!artistMap.containsKey(title) && !title.isEmpty()) {
            artistMap.put(title, null);
        }
    }

    public boolean contains(String key) {
        return artistMap.containsKey(key);
    }

    public HashMap<String, Character> getArtistMap() {
      return artistMap;
    }
}
