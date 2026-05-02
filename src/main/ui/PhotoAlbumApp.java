package ui;

import model.Album;
import model.Photo;
import model.PhotoLibrary;

import persistence.JsonReader;
import persistence.JsonWriter;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

// Console application of Photo Library
public class PhotoAlbumApp {
    private static final String JSON_STORE = "./data/photoLibrary.json";
    private PhotoLibrary library;
    private Album album;
    private Scanner input;
    private JsonWriter jsonWriter;
    private JsonReader jsonReader;

    // EFFECTS: runs the application
    public PhotoAlbumApp() {
        runApp();
    }

    // MODIFIES: this
    // EFFECTS: processes user input until user quits
    private void runApp() {
        boolean keepGoing = true;
        String command;

        init();

        while (keepGoing) {
            displayMenu();
            command = input.next().toLowerCase();

            if (command.equals("q")) {
                keepGoing = false;
            } else {
                processCommand(command);
            }
        }
        System.out.println("\nGoodbye!");
    }

    // MODIFIES: this
    // EFFECTS: initializes model and scanner
    private void init() {
        library = new PhotoLibrary();
        album = null;
        input = new Scanner(System.in);
        input.useDelimiter("\r?\n|\r");
        jsonWriter = new JsonWriter(JSON_STORE);
        jsonReader = new JsonReader(JSON_STORE);
    }

    // EFFECTS: displays menu
    private void displayMenu() {
        System.out.println("\nSelect from:");
        System.out.println("\tn -> create album");
        System.out.println("\to -> select album");
        System.out.println("\tg -> list albums");
        System.out.println("\ta -> add photo to current album");
        System.out.println("\tt -> add tag to photo");
        System.out.println("\tc -> set caption");
        System.out.println("\tr -> remove photo from album");
        System.out.println("\tm -> list photos in album");
        System.out.println("\ts -> search photos in library");
        System.out.println("\tf -> find photos by tag");
        System.out.println("\tw -> save library");
        System.out.println("\te -> load library");
        System.out.println("\tq -> quit");
    }

    // MODIFIES: this
    // EFFECTS: executes user command
    private void processCommand(String c) {
        Map<String, Runnable> commands = new HashMap<>();
        commands.put("n", this::doCreateAlbum);
        commands.put("o", this::doSelectAlbum);
        commands.put("g", this::doListAlbums);
        commands.put("a", this::doAddPhoto);
        commands.put("t", this::doAddTag);
        commands.put("c", this::doSetCaption);
        commands.put("r", this::doRemovePhoto);
        commands.put("m", this::doListAlbumPhotos);
        commands.put("s", this::doSearch);
        commands.put("f", this::doFindByTag);
        commands.put("w", this::doSaveLibrary);
        commands.put("e", this::doLoadLibrary);
        commands.getOrDefault(c, () -> System.out.println("Selection not valid...")).run();
    }

    // EFFECTS: creates album
    private void doCreateAlbum() {
        System.out.print("Album name: ");
        String name = input.next();

        album = library.createAlbum(name);

        System.out.println("Album created and selected.");
    }

    // EFFECTS: select existing album
    private void doSelectAlbum() {
        List<Album> albums = library.getAlbums();
        if (albums.isEmpty()) {
            System.out.println("No albums available.");
            return;
        }
        for (int i = 0; i < albums.size(); i++) {
            System.out.println((i + 1) + ") " + albums.get(i).getName());
        }
        System.out.print("Select number: ");
        if (!input.hasNextInt()) {
            input.next();
            return;
        }
        int i = input.nextInt() - 1;
        if (i >= 0 && i < albums.size()) {
            album = albums.get(i);
            System.out.println("Selected album: " + album.getName());
        }
    }

    // EFFECTS: list album names
    private void doListAlbums() {

        List<String> names = library.listAlbumNames();

        if (names.isEmpty()) {
            System.out.println("No albums.");
        } else {
            for (String name : names) {
                System.out.println("- " + name);
            }
        }
    }

    // EFFECTS: add photo to current album
    private void doAddPhoto() {
        if (album == null) {
            System.out.println("No album selected.");
            return;
        }

        System.out.print("File path: ");
        String path = input.next();
        System.out.print("Title: ");
        String title = input.next();

        album.addPhoto(new Photo(path, title));

        System.out.println("Photo added.");
    }

    // EFFECTS: add tag
    private void doAddTag() {

        if (album == null) {
            System.out.println("No album selected.");
            return;
        }

        Photo p = selectPhoto(album.getPhotos());

        if (p != null) {
            System.out.print("Tag: ");
            p.addTag(input.next());
        }
    }

    // MODIFIES: this
    // EFFECTS: set caption
    private void doSetCaption() {

        if (album == null) {
            System.out.println("No album selected.");
            return;
        }

        Photo p = selectPhoto(album.getPhotos());

        if (p != null) {
            System.out.print("Caption: ");
            p.setCaption(input.next());
        }
    }

    // EFFECTS: remove photo
    private void doRemovePhoto() {

        if (album == null) {
            System.out.println("No album selected.");
            return;
        }

        Photo p = selectPhoto(album.getPhotos());

        if (p != null) {
            album.removePhoto(p);
        }
    }

    // EFFECTS: list album photos
    private void doListAlbumPhotos() {

        if (album == null) {
            System.out.println("No album selected.");
            return;
        }

        List<Photo> photos = album.getPhotos();

        if (photos.isEmpty()) {
            System.out.println("Album empty.");
        } else {
            for (Photo p : photos) {
                System.out.println("- " + p.getTitle());
            }
        }
    }

    // EFFECTS: search library
    private void doSearch() {

        System.out.print("Keyword: ");

        List<Photo> matches = library.search(input.next());

        if (matches.isEmpty()) {
            System.out.println("No matches.");
        } else {
            for (Photo p : matches) {
                System.out.println("- " + p.getTitle());
            }
        }
    }

    // EFFECTS: find photos by tag
    private void doFindByTag() {

        System.out.print("Tag: ");

        List<Photo> matches = library.findByTag(input.next());

        if (matches.isEmpty()) {
            System.out.println("No matches.");
        } else {
            for (Photo p : matches) {
                System.out.println("- " + p.getTitle());
            }
        }
    }

    // EFFECTS: save library
    private void doSaveLibrary() {

        try {
            jsonWriter.open();
            jsonWriter.write(library);
            jsonWriter.close();
            System.out.println("Saved to " + JSON_STORE);
        } catch (FileNotFoundException e) {
            System.out.println("Unable to write file.");
        }
    }

    // EFFECTS: load library
    private void doLoadLibrary() {

        try {
            library = jsonReader.read();
            album = null;
            System.out.println("Loaded " + JSON_STORE);
        } catch (IOException e) {
            System.out.println("Unable to read file.");
        }
    }

    // EFFECTS: choose photo
    private Photo selectPhoto(List<Photo> photos) {
        if (photos.isEmpty()) {
            System.out.println("No photos available.");
            return null;
        }
        for (int i = 0; i < photos.size(); i++) {
            System.out.println((i + 1) + ") " + photos.get(i).getTitle());
        }
        System.out.print("Select number: ");
        if (!input.hasNextInt()) {
            input.next();
            return null;
        }
        int i = input.nextInt() - 1;
        if (i < 0 || i >= photos.size()) {
            return null;
        }
        return photos.get(i);
    }

}
