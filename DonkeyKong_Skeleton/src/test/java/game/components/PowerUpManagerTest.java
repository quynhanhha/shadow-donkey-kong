package game.components;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PowerUpManagerTest {
    private PowerUpManager powerUps;

    @BeforeEach
    void setUp() {
        powerUps = new PowerUpManager();
    }

    @Test
    void startsWithNoPowerUps() {
        assertFalse(powerUps.hasHammer());
        assertFalse(powerUps.hasBlaster());
        assertEquals(0, powerUps.getBulletCount());
        assertTrue(powerUps.isOutOfBullets());
    }

    @Test
    void collectingBlasterGivesBullets() {
        powerUps.collectBlaster(5);

        assertTrue(powerUps.hasBlaster());
        assertEquals(5, powerUps.getBulletCount());
    }

    @Test
    void collectingSecondBlasterAccumulatesBullets() {
        powerUps.collectBlaster(5);
        powerUps.collectBlaster(5);

        assertEquals(10, powerUps.getBulletCount());
    }

    @Test
    void hammerReplacesBlasterAndClearsBullets() {
        powerUps.collectBlaster(5);
        powerUps.collectHammer();

        assertTrue(powerUps.hasHammer());
        assertFalse(powerUps.hasBlaster());
        assertEquals(0, powerUps.getBulletCount());
    }

    @Test
    void blasterReplacesHammer() {
        powerUps.collectHammer();
        powerUps.collectBlaster(5);

        assertFalse(powerUps.hasHammer());
        assertTrue(powerUps.hasBlaster());
    }

    @Test
    void useBulletDecrementsCount() {
        powerUps.collectBlaster(2);

        assertTrue(powerUps.useBullet());
        assertEquals(1, powerUps.getBulletCount());
    }

    @Test
    void usingLastBulletRemovesBlaster() {
        powerUps.collectBlaster(1);

        assertTrue(powerUps.useBullet());
        assertFalse(powerUps.hasBlaster());
        assertTrue(powerUps.isOutOfBullets());
    }

    @Test
    void cannotUseBulletWhenEmpty() {
        assertFalse(powerUps.useBullet());
        assertEquals(0, powerUps.getBulletCount());
    }

    @Test
    void resetClearsEverything() {
        powerUps.collectBlaster(5);
        powerUps.reset();

        assertFalse(powerUps.hasHammer());
        assertFalse(powerUps.hasBlaster());
        assertEquals(0, powerUps.getBulletCount());
    }
}
