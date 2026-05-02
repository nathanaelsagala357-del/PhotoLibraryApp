package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TestPhotoLibrary {

    private PhotoLibrary library;
    private Album album1;
    private Album album2;
    private Photo photo1;
    private Photo photo2;
    private Photo photo3;

    @BeforeEach
    public void setup() {
        library = new PhotoLibrary();
        album1 = new Album("Vacation");
        album2 = new Album("Campus");

        photo1 = new Photo("images/beach.jpg", "Beach Sunset");
        photo1.addTag("summer");

        photo2 = new Photo("images/mountain.jpg", "Mountain View");

        photo3 = new Photo("images/ubc.jpg", "UBC Clock Tower");
        photo3.addTag("campus");

        album1.addPhoto(photo1);
        album1.addPhoto(photo2);
        album2.addPhoto(photo3);
    }

    @Test
    public void testConstructor() {
        assertEquals(0, library.numAlbums());
        assertTrue(library.getAlbums().isEmpty());
    }

    @Test
    void testAddAlbum() {
        library.addAlbum(album1);

        assertEquals(1, library.numAlbums());
        assertEquals(album1, library.getAlbums().get(0));
    }

    @Test
    void testAddMultipleAlbums() {
        library.addAlbum(album1);
        library.addAlbum(album2);

        List<Album> albums = library.getAlbums();

        assertEquals(2, albums.size());
        assertEquals(album1, albums.get(0));
        assertEquals(album2, albums.get(1));
    }

    @Test
    void testCreateAlbum() {
        Album created = library.createAlbum("Travel");

        assertEquals(1, library.numAlbums());
        assertEquals("Travel", created.getName());
        assertEquals(created, library.getAlbums().get(0));
    }

    @Test
    void testListAlbumNames() {
        library.addAlbum(album1);
        library.addAlbum(album2);

        List<String> names = library.listAlbumNames();

        assertEquals(2, names.size());
        assertEquals("Vacation", names.get(0));
        assertEquals("Campus", names.get(1));
    }

    @Test
    void testGetAlbumByNameFound() {
        library.addAlbum(album1);
        library.addAlbum(album2);

        Album found = library.getAlbumByName("Campus");

        assertEquals(album2, found);
    }

    @Test
    void testGetAlbumByNameNotFound() {
        library.addAlbum(album1);

        Album found = library.getAlbumByName("Random");

        assertNull(found);
    }

    @Test
    void testSearchAcrossAlbums() {
        library.addAlbum(album1);
        library.addAlbum(album2);

        List<Photo> results = library.search("Beach");

        assertEquals(1, results.size());
        assertEquals(photo1, results.get(0));
    }

    @Test
    void testSearchNoMatch() {
        library.addAlbum(album1);
        library.addAlbum(album2);

        List<Photo> results = library.search("City");

        assertTrue(results.isEmpty());
    }

    @Test
    void testFindByTagAcrossAlbums() {
        library.addAlbum(album1);
        library.addAlbum(album2);

        List<Photo> results = library.findByTag("campus");

        assertEquals(1, results.size());
        assertEquals(photo3, results.get(0));
    }

    @Test
    void testFindByTagNoMatch() {
        library.addAlbum(album1);
        library.addAlbum(album2);

        List<Photo> results = library.findByTag("winter");

        assertTrue(results.isEmpty());
    }
}
