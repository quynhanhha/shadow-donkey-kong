package game.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Tests Config against the real res/*.properties files.
 * Maven runs tests from the project folder, so the relative res/ paths resolve.
 */
class ConfigTest {

    @Test
    void loadsPropertiesFiles() {
        assertTrue(Config.getPropertyCount() > 0);
    }

    @Test
    void readsIntegerValues() {
        assertEquals(1024, Config.getAppInt("window.width"));
        assertEquals(768, Config.getAppInt("window.height"));
    }

    @Test
    void readsStringValues() {
        assertEquals("res/FSO8BITR.TTF", Config.getApp("font"));
        assertEquals("DONKEY KONG", Config.getMsg("home.title"));
    }

    @Test
    void missingKeyReturnsEmptyString() {
        assertEquals("", Config.getApp("no.such.key"));
        assertEquals("", Config.getMsg("no.such.key"));
    }

    @Test
    void missingOrNonNumericIntReturnsZero() {
        assertEquals(0, Config.getAppInt("no.such.key"));
        // "res/FSO8BITR.TTF" is not a number
        assertEquals(0, Config.getAppInt("font"));
    }

    @Test
    void readsDoubleValues() {
        assertEquals(1024.0, Config.getAppDouble("window.width"));
        assertEquals(0.0, Config.getAppDouble("font"));
    }

    @Test
    void nonBooleanValueReturnsFalse() {
        assertFalse(Config.getAppBoolean("font"));
        assertFalse(Config.getAppBoolean("no.such.key"));
    }

    @Test
    void levelDataIsWellFormed() {
        // Every configured count must have matching numbered entries
        for (String prefix : new String[] {"barrel.level1", "ladder.level1", "barrel.level2",
                                           "ladder.level2", "blaster.level2",
                                           "normalMonkey.level2", "intelligentMonkey.level2"}) {
            int count = Config.getAppInt(prefix + ".count");
            assertTrue(count > 0, prefix + ".count should be positive");
            for (int i = 1; i <= count; i++) {
                assertFalse(Config.getApp(prefix + "." + i).isEmpty(), "missing " + prefix + "." + i);
            }
        }
    }
}
