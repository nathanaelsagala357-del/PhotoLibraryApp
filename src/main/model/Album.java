package model;

import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

import persistence.Writable;

import java.util.ArrayList;


// Represents a named collection of photos.
// An Album groups together an arbitrary number of Photo objects
// and allows photos to be added, removed, and listed.
public class Album implements Writable {
    private ArrayList<Photo> photos;
    private String name;

    //REQUIRES:
    //MODIFIES:
    //EFFECT: construct a new object of the album class
    public Album(String name) {
        photos = new ArrayList<>();
        this.name = name;
    }

    //REQUIRES:
    //MODIFIES: this
    //EFFECT: adding photo to album
    public void addPhoto(Photo p) {
        photos.add(p);
        EventLog.getInstance().logEvent(new Event("Photo \"" + p.getTitle() + "\" added to album: " + name));
    }

    //REQUIRES: photos.contains(p) is true
    //MODIFIES: this
    //EFFECT: removing photo for album photo collection
    // remove the wanted photo off the album
    public boolean removePhoto(Photo photo) {
        boolean removed = photos.remove(photo);
        if (removed) {
            EventLog.getInstance().logEvent(new Event("Photo \"" + photo.getTitle() + "\" removed from album: " + name));
        }
        return removed;
    }

    //REQUIRES:
    //MODIFIES:
    //EFFECT: get all the photo sotred in the album
    public List<Photo> getPhotos() {
        return new ArrayList<>(photos);
    }

    //EFFECT: return the album name
    public String getName() {
        return name; 
    }

    // EFFECTS: returns photo titles in album
    public List<String> listPhotoTitles() {
        List<String> titles = new ArrayList<>();

        for (Photo p:photos) {
            titles.add(p.getTitle());
        }

        return titles;
    }

    // EFFECTS: returns photos matching keyword
    public List<Photo> search(String keyword) {
        List<Photo> matches = new ArrayList<>();

        for (Photo p : photos) {
            if (p.matchesKeyword(keyword)) {
                matches.add(p);
            }
        }

        return matches;
    }

    // EFFECTS: returns photos with given tag
    public List<Photo> findByTag(String tag) {
        List<Photo> matches = new ArrayList<>();

        for (Photo p : photos) {
            if (p.hasTag(tag)) {
                matches.add(p);
            }
        }

        return matches;
    }

    // EFFECTS: converts album to JSON
    public JSONObject toJson() {
        JSONObject json = new JSONObject();
        json.put("name", name);
        json.put("photos", photosToJson());
        return json;

    }

    // EFFECTS: converts photos to JSON array
    private JSONArray photosToJson() {
        JSONArray jsonArray = new JSONArray();
        for (Photo p : photos) {
            jsonArray.put(p.toJson());
        }
        return jsonArray;
    }
}
