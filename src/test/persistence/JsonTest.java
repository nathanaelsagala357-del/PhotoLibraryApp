package persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import model.Photo;

public class JsonTest {
    protected void checkPhoto(String title, String filePath, String caption, List<String> tags, Photo photo) {
        assertEquals(title, photo.getTitle());
        assertEquals(filePath, photo.getPhotoUrl());
        assertEquals(caption, photo.getCaption());
    }
}
