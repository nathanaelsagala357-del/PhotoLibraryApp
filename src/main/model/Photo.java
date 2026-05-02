package model;

import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

import persistence.Writable;

import java.util.ArrayList;

// Represents a single photo entry in the digital album.
// A Photo stores metadata about an image including its title, file path, caption, tags. 
// Each Photo represents one documented memory
// that can be added to albums or a photo library.
public class Photo implements Writable {
    private String title;
    private String filePath;
    private String caption;
    private List<String> tags;

    //REQUIRES: filePath.length() > 0 && title.length() > 0
    //MODIFIES:
    //EFFECT: construct a photo consist of the filepath and the title
    public Photo(String filePath, String title) {
        this.title = title;
        this.filePath = filePath;
        this.caption = "";
        this.tags = new ArrayList<>();
    }

    //REQUIRES: caption.length() > 0
    //MODIFIES: this
    //EFFECT: set the caption of the photo object
    public void setCaption(String caption) {
        this.caption = caption;
        EventLog.getInstance().logEvent(new Event("Caption set for photo: " + title));
    }

    //REQUIRES: tag.length() > 0
    //MODIFIES: this
    //EFFECT: add tag to the photo document
    public void addTag(String tag) {
        if (!tags.contains(tag)) {
            tags.add(tag);
            EventLog.getInstance().logEvent(new Event("Tag \"" + tag + "\" added to photo: " + title));
        }
    }
    
    //REQUIRES:
    //MODIFIES:
    //EFFECT: return true if  photo has the given tag, otherwise return false
    public boolean hasTag(String tag) {
        boolean hastag = false;
        for (String t:tags) {
            if (t.equals(tag)) {
                hastag = true;
            }
        }

        return hastag;
    }

    //REQUIRES: keyword.length() > 0
    //MODIFIES:
    //EFFECT: return true if the  keyword is matching with the title string
    public boolean matchesKeyword(String keyword) {
        if (title.contains(keyword)) {
            return true;
        } else {
            return false;
        }
    }

    //EFFECT: return the title of the photo
    public String getTitle() {
        return title;
    }

    //EFFECT: return the photo's tags
    public List<String> getTags() {
        return tags;
    }

    //EFFECT: return the url filepath of the photo
    public String getPhotoUrl() {
        return filePath;
    }

    //EFFECT: return the photo's caption
    public String getCaption() {
        return caption;
    }

    // EFFECTS: returns JSON representation of this Photo
    public JSONObject toJson() {
        JSONObject json = new JSONObject();
        json.put("title", title);
        json.put("filePath", filePath);
        json.put("caption", caption);
        JSONArray tagsArray = new JSONArray();
        for (String tag : tags) {
            tagsArray.put(tag);
        }
        json.put("tags", tagsArray);
        return json;
    }

    
}
