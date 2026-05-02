package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

public class TestPhoto {
    Photo photo;

    @BeforeEach
    public void setUp() {
        photo = new Photo("images/beach.jpg", "Beach Sunset");
    }
    
    @Test
    public void testConstructor() {
        assertEquals("Beach Sunset", photo.getTitle());
        assertEquals("images/beach.jpg", photo.getPhotoUrl());
        assertEquals("", photo.getCaption());
        assertTrue(photo.getTags().isEmpty());
    }

    @Test
    public void testSetCaption() {
        photo.setCaption("Summer 2025");
        assertEquals("Summer 2025", photo.getCaption());
    }

    @Test
    public void testAddNewTag() {
        List<String> added = new ArrayList<>();
        photo.addTag("summer");
        added.add("summer");
        assertEquals(1, photo.getTags().size());
        assertEquals(added, photo.getTags());
        photo.addTag("sunset");
        added.add("sunset");
        assertEquals(2, photo.getTags().size());
        assertEquals(added, photo.getTags());
    }

    @Test
    public void testAddPreviouslyAddedTag() {
        List<String> added = new ArrayList<>();
        photo.addTag("summer");
        added.add("summer");
        assertEquals(1, photo.getTags().size());
        assertEquals(added, photo.getTags());
        photo.addTag("summer");
        assertEquals(1, photo.getTags().size());
        assertEquals(added, photo.getTags());
    }

    @Test
    public void testHasTag() {
        photo.addTag("summer");
        assertFalse(photo.hasTag("winter"));
        assertTrue(photo.hasTag("summer"));
    }

    @Test
    public void testMatchesKeyword() {
        assertTrue(photo.matchesKeyword("Beach"));
        assertTrue(photo.matchesKeyword("Sunset"));
    }

    @Test
    public void testUnmatchedKeyword() {
        assertFalse(photo.matchesKeyword("abc"));
        assertFalse(photo.matchesKeyword("def"));
        assertFalse(photo.matchesKeyword("ghi"));
    }

    
}
