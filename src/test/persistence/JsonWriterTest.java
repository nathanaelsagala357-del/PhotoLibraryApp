package persistence;

import model.Album;
import model.Photo;
import model.PhotoLibrary;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class JsonWriterTest extends JsonTest{

    @Test
    public void testInvalidFile() {
        try {
            JsonWriter writer = new JsonWriter("./data/\0illegal:fileName.json");
            writer.open();
            fail("IOException expected");
        } catch (IOException e) {
            // pass
        }
    }

    @Test
    public void testWriterEmptyPhotoLibrary() {
        try {
            JsonWriter writer = new JsonWriter("./data/testWriterEmptyPhotoLibrary.json");
            PhotoLibrary photoLibrary = new PhotoLibrary();
            writer.open();
            writer.write(photoLibrary);
            writer.close();

            JsonReader reader = new JsonReader("./data/testWriterEmptyPhotoLibrary.json");
            photoLibrary = reader.read();
            assertEquals(0, photoLibrary.numAlbums());
        } catch (IOException e) {
            fail("Exception should not have been thrown");
        }
    }

    @Test
    public void testWriterGeneralPhotoLibrary() {
        try {
            PhotoLibrary library = new PhotoLibrary();

            Album album1 = library.createAlbum("Vacation");

            Photo p1 = new Photo("images/beach.jpg", "Beach Sunset");
            p1.setCaption("Summer 2025");
            p1.addTag("summer");
            p1.addTag("sunset");
            album1.addPhoto(p1);

            Photo p2 = new Photo("images/mountain.png", "Mountain View");
            album1.addPhoto(p2);

            Album album2 = library.createAlbum("Campus");

            Photo p3 = new Photo("images/ubc.jpg", "UBC Clock Tower");
            p3.setCaption("At noon");
            p3.addTag("campus");
            album2.addPhoto(p3);

            JsonWriter writer = new JsonWriter("./data/testWriterGeneralPhotoLibrary.json");
            writer.open();
            writer.write(library);
            writer.close();

            JsonReader reader = new JsonReader("./data/testWriterGeneralPhotoLibrary.json");
            library = reader.read();

            List<Album> albums = library.getAlbums();
            assertEquals(2, albums.size());

            Album savedAlbum1 = albums.get(0);
            assertEquals("Vacation", savedAlbum1.getName());
            assertEquals(2, savedAlbum1.getPhotos().size());

            Photo savedPhoto1 = savedAlbum1.getPhotos().get(0);
            assertEquals("Beach Sunset", savedPhoto1.getTitle());
            assertEquals(2, savedPhoto1.getTags().size());

            Photo savedPhoto2 = savedAlbum1.getPhotos().get(1);
            assertEquals("Mountain View", savedPhoto2.getTitle());
            assertEquals(0, savedPhoto2.getTags().size());

            Album savedAlbum2 = albums.get(1);
            assertEquals("Campus", savedAlbum2.getName());
            assertEquals(1, savedAlbum2.getPhotos().size());

            Photo savedPhoto3 = savedAlbum2.getPhotos().get(0);
            assertEquals("UBC Clock Tower", savedPhoto3.getTitle());
            assertEquals(1, savedPhoto3.getTags().size());

        } catch (IOException e) {
            fail("Exception should not have been thrown");
        }
    }
}


