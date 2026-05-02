package model;

import java.util.ArrayList;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

import persistence.Writable;

/**
 * Represents a collection of Photo objects stored in insertion order.
 * 
 * A PhotoLibrary manages photos that can be added, listed, searched by
 * title keyword, and filtered by tag. The library acts as a central
 * storage or save for photos and supports basic organization and retrieval
 * operations used by the application.
 **/
public class PhotoLibrary implements Writable {

    private List<Album> albums;

    // EFFECTS: constructs an empty PhotoLibrary
    public PhotoLibrary() {
        albums = new ArrayList<>();
    }

    // REQUIRES: album != null
    // MODIFIES: this
    // EFFECTS: adds album to library
    public void addAlbum(Album album) {
        albums.add(album);
        EventLog.getInstance().logEvent(new Event("Album \"" + album.getName() + "\" added to library."));
    }

    // MODIFIES: this
    // EFFECTS: creates album and adds it to library
    public Album createAlbum(String name) {
        Album album = new Album(name);
        albums.add(album);
        EventLog.getInstance().logEvent(new Event("Album \"" + name + "\" created."));
        return album;
    }


    // EFFECTS: returns list of albums
    public List<Album> getAlbums() {
        return new ArrayList<>(albums);
    }

    // EFFECTS: returns number of albums
    public int numAlbums() {
        return albums.size();
    }

    // EFFECTS: returns album names
    public List<String> listAlbumNames() {
        List<String> names = new ArrayList<>();
        for (Album album : albums) {
            names.add(album.getName());
        }

        return names;
    }

    // EFFECTS: returns album with given name
    public Album getAlbumByName(String name) {
        for (Album album : albums) {
            if (album.getName().equalsIgnoreCase(name)) {
                return album;
            }
        }

        return null;
    }

    // REQUIRES: tag != null
    // MODIFIES:
    // EFFECTS: finds photos by tag across all albums
    public List<Photo> findByTag(String tag) {
        List<Photo> matches = new ArrayList<>();
        for (Album album : albums) {
            matches.addAll(album.findByTag(tag));
        }
        EventLog.getInstance().logEvent(new Event("Search by tag \"" + tag + "\" returned " + matches.size() + " result(s)."));
        return matches;
    }


    // REQUIRES: keyword != null
    // EFFECTS: searches photos across all albums
    public List<Photo> search(String keyword) {
        List<Photo> matches = new ArrayList<>();
        for (Album album : albums) {
            matches.addAll(album.search(keyword));
        }
        EventLog.getInstance().logEvent(new Event("Search by keyword \"" + keyword + "\" returned " + matches.size() + " result(s)."));
        return matches;
    }


    // EFFECTS: converts library to JSON
    public JSONObject toJson() {
        JSONObject json = new JSONObject();
        json.put("albums", albumsToJson());
        return json;
    }

    // EFFECTS: converts albums to JSON array
    private JSONArray albumsToJson() {
        JSONArray jsonArray = new JSONArray();
        for (Album album : albums) {
            jsonArray.put(album.toJson());
        }

        return jsonArray;
    }
    
}
