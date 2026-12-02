package game.entities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bagel.Image;
import game.testutil.FakeImages;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;

class DonkeyKongTest {
    private MockedConstruction<Image> images;
    private DonkeyKong donkey;

    @BeforeEach
    void setUp() {
        images = FakeImages.withSize(108, 75);
        donkey = new DonkeyKong(60, 150);
    }

    @AfterEach
    void tearDown() {
        images.close();
    }

    @Test
    void startsWithFiveHealthAndAlive() {
        assertEquals(5, donkey.getHealth());
        assertFalse(donkey.isDead());
    }

    @Test
    void reduceHealthRemovesOnePoint() {
        donkey.reduceHealth();

        assertEquals(4, donkey.getHealth());
        assertFalse(donkey.isDead());
    }

    @Test
    void diesAfterFiveHits() {
        for (int i = 0; i < 5; i++) {
            donkey.reduceHealth();
        }

        assertEquals(0, donkey.getHealth());
        assertTrue(donkey.isDead());
    }

    @Test
    void healthNeverGoesBelowZero() {
        for (int i = 0; i < 8; i++) {
            donkey.reduceHealth();
        }

        assertEquals(0, donkey.getHealth());
        assertTrue(donkey.isDead());
    }
}
