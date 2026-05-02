package persistence;

import model.PhotoLibrary;
import model.Album;
import model.Photo;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class JsonReaderTest extends JsonTest {

    @Test
    public void testNonExistantFile() {
        JsonReader reader = new JsonReader("./data/noSuchFile.json");
        try {
            reader.read();
            fail("IOException expected");
        } catch (IOException e) {
            // pass
        }
    }

    @Test
    public void testEmptyPhotoLibrary() {
        JsonReader reader = new JsonReader("./data/testReaderEmptyPhotoLibrary.json");
        try {
            PhotoLibrary photoLibrary = reader.read();
            assertEquals(0, photoLibrary.numAlbums());
        } catch (IOException e) {
            fail("Couldn't read from file");
        }
    }

    @Test
    public void testReaderGeneralPhotoLibrary() {
        JsonReader reader = new JsonReader("./data/testReaderGeneralPhotoLibrary.json");
        try {
            PhotoLibrary library = reader.read();
            List<Album> albums = library.getAlbums();

            assertEquals(2, albums.size());

            Album album1 = albums.get(0);
            assertEquals("Vacation", album1.getName());

            Photo p1 = album1.getPhotos().get(0);
            assertEquals("Beach Sunset", p1.getTitle());
            assertEquals(2, p1.getTags().size());

            Photo p2 = album1.getPhotos().get(1);
            assertEquals("Mountain View", p2.getTitle());
            assertEquals(0, p2.getTags().size());

            Album album2 = albums.get(1);
            assertEquals("Campus", album2.getName());

            Photo p3 = album2.getPhotos().get(0);
            assertEquals("UBC Clock Tower", p3.getTitle());
            assertEquals(1, p3.getTags().size());

        } catch (IOException e) {
            fail("Couldn't read from file");
        }
    }

}
