package persistence;

import model.Album;
import model.Photo;
import model.PhotoLibrary;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.stream.Stream;

import org.json.*;

// Represent a reader that read the PhotoLibrary from JSON data stored in file
public class JsonReader {
    private String source;

    // EFFECT : constructs read to read from the file
    public JsonReader(String source) {
        this.source = source;
    }

    // EFFECTS: reads photolibrary from file and returns it;
    // throws IOException if an error occurs reading data from file
    public PhotoLibrary read() throws IOException {
        String jsonData = readFile(source);
        JSONObject jsonObject = new JSONObject(jsonData);
        return parsesPhotoLibrary(jsonObject);
    }

    // EFFECTS: reads source file as string and returns it
    private String readFile(String source) throws IOException {
        StringBuilder contentBuilder = new StringBuilder();

        try (Stream<String> stream = Files.lines(Paths.get(source), StandardCharsets.UTF_8)) {
            stream.forEach(s -> contentBuilder.append(s));
        }

        return contentBuilder.toString();
    }

    // EFFECT: parses photolibrary from JSON object and returns it
    public PhotoLibrary parsesPhotoLibrary(JSONObject jsonObject) {
        PhotoLibrary photoLibrary = new PhotoLibrary();
        addAlbums(photoLibrary, jsonObject);
        return photoLibrary;
    }

    // MODIFIES: library
    // EFFECTS: parses albums from JSON object and adds them to PhotoLibrary
    private void addAlbums(PhotoLibrary library, JSONObject jsonObject) {
        JSONArray jsonArray = jsonObject.getJSONArray("albums");
        for (Object json : jsonArray) {
            JSONObject nextAlbum = (JSONObject) json;
            addAlbum(library, nextAlbum);
        }
    }

    // MODIFIES: library
    // EFFECTS: parses album from JSON object and adds it to PhotoLibrary
    private void addAlbum(PhotoLibrary library, JSONObject jsonObject) {
        String name = jsonObject.getString("name");
        Album album = new Album(name);

        addPhotos(album, jsonObject);
        library.addAlbum(album);
    }

    // MODIFIES:
    // EFFECT: parses photos from JSON object and adds them to photolibrary
    private void addPhotos(Album album, JSONObject jsonObject) {
        JSONArray photosArray = jsonObject.getJSONArray("photos");
        for (Object json : photosArray) {
            JSONObject photoJson = (JSONObject) json;
            addPhoto(album, photoJson);
        }
    }

    // MODIFIES:
    // EFFECT: parses photo from JSON object and adds them to photolibrary
    private void addPhoto(Album album, JSONObject jsonObject) {
        String title = jsonObject.getString("title");
        String filePath = jsonObject.getString("filePath");
        String caption = jsonObject.getString("caption");

        Photo photo = new Photo(filePath, title);
        photo.setCaption(caption);

        JSONArray tagsArray = jsonObject.getJSONArray("tags");
        for (Object tag : tagsArray) {
            photo.addTag((String) tag);
        }

        album.addPhoto(photo);
    }

}
