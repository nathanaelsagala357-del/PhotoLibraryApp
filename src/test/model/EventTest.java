package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Calendar;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit tests for the Event class
 */
public class EventTest {
    private Event event;
    private Date date;

    // NOTE: these tests might fail if time at which line (2) below is executed
    // is different from time that line (1) is executed. Lines (1) and (2) must
    // run in same millisecond for this test to make sense and pass.

    @BeforeEach
    public void runBefore() {
        event = new Event("Sensor open at door"); // (1)
        date = Calendar.getInstance().getTime(); // (2)
    }

    @Test
    public void testEvent() {
        assertEquals("Sensor open at door", event.getDescription());
        assertEquals(date, event.getDate());
    }

    @Test
    public void testToString() {
        assertEquals(date.toString() + "\n" + "Sensor open at door", event.toString());
    }

    @Test
    public void testEquals() {
        Event sameEvent = new Event("Sensor open at door");
        Event differentEvent = new Event("Sensor closed at door");

        assertEquals(true, event.equals(event)); 
        assertEquals(true, event.equals(sameEvent)); 
        assertEquals(false, event.equals(differentEvent)); 
        assertEquals(false, event.equals(null)); 
        assertEquals(false, event.equals((Object)"not an event")); 
    }

    @Test
    public void testHashCode() {
        Event sameEvent = new Event("Sensor open at door");
        Event differentEvent = new Event("Sensor closed at door");

        assertEquals(event.hashCode(), sameEvent.hashCode()); 
        assertEquals(false, event.hashCode() == differentEvent.hashCode()); 
    }
}
