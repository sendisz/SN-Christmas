package me.sendisz.snchristmas.Update;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UpdateVersionTest {
    @Test
    void comparesPatchNumbersNumerically() {
        assertTrue(updateChecker.isNewerVersion("2.0.10", "2.0.2"));
        assertFalse(updateChecker.isNewerVersion("2.0.2", "2.0.10"));
    }

    @Test
    void equalOrMalformedRepliesDoNotTriggerAnUpdate() {
        assertFalse(updateChecker.isNewerVersion("v2.0.2", "2.0.2"));
        assertFalse(updateChecker.isNewerVersion("Not Found", "2.0.2"));
    }

    @Test
    void migratesTheRetiredFeedAndRespectsAnExplicitCustomFeed() {
        assertEquals("https://api.spigotmc.org/legacy/update.php?resource=121114",
                updateChecker.resolveVersionUrl("https://raw.githubusercontent.com/sendisz/latest-version.txt/main/sn-christmas"));
        String custom = "https://example.org/releases/current.txt";
        assertEquals(custom, updateChecker.resolveVersionUrl(custom));
    }
}
