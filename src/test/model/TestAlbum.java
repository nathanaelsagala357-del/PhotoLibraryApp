package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TestAlbum {

    private Album testAlbum;
    private Photo photo1;
    private Photo photo2;

    @BeforeEach
    public void setup() {
        testAlbum = new Album("Vacation");
        photo1 = new Photo("images/beach.jpg", "Beach Sunset");
        photo1.setCaption("Summer 2025");
        photo1.addTag("summer");
        photo1.addTag("sunset");

        photo2 = new Photo("images/mountain.jpg", "Mountain View");
        photo2.addTag("nature");
    }

    @Test
    public void testConstructorStartsEmpty() {
        assertEquals("Vacation", testAlbum.getName());
        assertTrue(testAlbum.getPhotos().isEmpty());
    }

    @Test
    void testAddPhoto() {
        testAlbum.addPhoto(photo1);

        List<Photo> photos = testAlbum.getPhotos();
        assertEquals(1, photos.size());
        assertEquals(photo1, photos.get(0));
    }

    @Test
    void testAddMultiplePhotos() {
        testAlbum.addPhoto(photo1);
        testAlbum.addPhoto(photo2);

        List<Photo> photos = testAlbum.getPhotos();

        assertEquals(2, photos.size());
        assertEquals(photo1, photos.get(0));
        assertEquals(photo2, photos.get(1));
    }


    @Test
    void testRemovePhoto() {
        testAlbum.addPhoto(photo1);

        boolean removed = testAlbum.removePhoto(photo1);

        assertTrue(removed);
        assertTrue(testAlbum.getPhotos().isEmpty());
    }

    @Test
    void testRemovePhotoNotPresent() {
        boolean removed = testAlbum.removePhoto(photo1);

        assertFalse(removed);
    }


    @Test
    void testListPhotoTitles() {
        testAlbum.addPhoto(photo1);
        testAlbum.addPhoto(photo2);

        List<String> titles = testAlbum.listPhotoTitles();

        assertEquals(2, titles.size());
        assertEquals("Beach Sunset", titles.get(0));
        assertEquals("Mountain View", titles.get(1));
    }

    @Test
    void testSearch() {
        testAlbum.addPhoto(photo1);
        testAlbum.addPhoto(photo2);

        List<Photo> results = testAlbum.search("Beach");

        assertEquals(1, results.size());
        assertEquals(photo1, results.get(0));
    }

    @Test
    void testSearchNoMatch() {
        testAlbum.addPhoto(photo1);
        testAlbum.addPhoto(photo2);

        List<Photo> results = testAlbum.search("City");

        assertTrue(results.isEmpty());
    }

    @Test
    void testFindByTag() {
        testAlbum.addPhoto(photo1);
        testAlbum.addPhoto(photo2);

        List<Photo> results = testAlbum.findByTag("summer");

        assertEquals(1, results.size());
        assertEquals(photo1, results.get(0));
    }

    @Test
    void testFindByTagNoMatch() {
        testAlbum.addPhoto(photo1);
        testAlbum.addPhoto(photo2);

        List<Photo> results = testAlbum.findByTag("winter");

        assertTrue(results.isEmpty());
    }
}
