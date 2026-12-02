package game.core;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bagel.Image;
import game.testutil.FakeImages;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;

/**
 * Tests the box-overlap collision helpers shared by every entity.
 * All test objects are 20x20, centred at the given position.
 */
class GameObjectTest {
    private MockedConstruction<Image> images;

    /** Minimal concrete subclass, since GameObject is abstract. */
    private static GameObject box(double x, double y) {
        return new GameObject("unused.png", x, y) {};
    }

    @BeforeEach
    void setUp() {
        images = FakeImages.withSize(20, 20);
    }

    @AfterEach
    void tearDown() {
        images.close();
    }

    @Test
    void overlappingObjectsIntersect() {
        assertTrue(box(0, 0).intersects(box(10, 10), 0, 0));
    }

    @Test
    void distantObjectsDoNotIntersect() {
        assertFalse(box(0, 0).intersects(box(100, 0), 0, 0));
    }

    @Test
    void touchingEdgesDoNotIntersect() {
        // Right edge of the first box is exactly the left edge of the second
        assertFalse(box(0, 0).intersects(box(20, 0), 0, 0));
    }

    @Test
    void intersectionIsSymmetric() {
        GameObject a = box(0, 0);
        GameObject b = box(15, 5);
        assertEquals(a.intersects(b, 0, 0), b.intersects(a, 0, 0));
    }

    @Test
    void marginsShrinkTheHitbox() {
        GameObject a = box(0, 0);
        GameObject b = box(18, 0); // overlap of 2px

        assertTrue(a.intersects(b, 0, 0));
        assertFalse(a.intersects(b, 5, 5));
    }

    @Test
    void boundsAreCentredOnPosition() {
        assertArrayEquals(new double[] {40, 90, 60, 110}, box(50, 100).getBoundsArray());
    }

    @Test
    void collisionSideReportsNoCollision() {
        assertEquals(0, box(0, 0).getCollisionSide(box(100, 100)));
    }

    @Test
    void collisionSideDetectsTopHit() {
        // This box sits slightly above the other: smallest overlap is vertical, from the top
        assertEquals(1, box(0, 0).getCollisionSide(box(0, 18)));
    }

    @Test
    void collisionSideDetectsLeftHit() {
        assertEquals(4, box(0, 0).getCollisionSide(box(18, 0)));
    }
}
