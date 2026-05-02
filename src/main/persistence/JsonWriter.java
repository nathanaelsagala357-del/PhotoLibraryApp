package persistence;

import model.PhotoLibrary;

import org.json.JSONObject;


import java.io.*;

// Represent a writer that write a representation of PhotoLibrary to file
public class JsonWriter {
    private static final int TAB = 4;
    private PrintWriter writer;
    private String destination;

    // EFFECTS: construct writer to write the file destination
    public JsonWriter(String destination) {
        this.destination = destination;
    }

    // EFFECTS: open the writer, throw FileNotFoundException if
    // file is not found
    public void open() throws FileNotFoundException {
        writer = new PrintWriter(new File(destination));
    }

    // MODIFIES: this
    // EFFECTS: write JSON representation from photolibrary to file
    public void write(PhotoLibrary photoLibrary) {
        JSONObject json = photoLibrary.toJson();
        saveToFile(json.toString(TAB));
    }

    // MODIFIES: this
    // EFFECTS: close writer
    public void close() {
        writer.close();
    }

    // MODIFIES: this
    // EFFECTS: writes string to file
    public void saveToFile(String json) {
        writer.print(json);
    }
}
