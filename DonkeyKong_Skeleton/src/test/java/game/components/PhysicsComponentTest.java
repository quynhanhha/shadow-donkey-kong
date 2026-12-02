package game.components;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import bagel.Image;
import bagel.util.Point;
import game.core.GameObject;
import game.entities.Platform;
import game.testutil.FakeImages;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests gravity, jumping and platform landing.
 * The owner is a 28x40 sprite; the platform is 700x30 with its top edge at y=100.
 */
class PhysicsComponentTest {
    private static final double PLATFORM_TOP = 100;

    private GameObject owner;
    private Platform platform;
    private PhysicsComponent physics;

    @BeforeEach
    void setUp() {
        // Owner is a mutable stand-in so setPosition/getPosition behave like a real entity
        owner = mock(GameObject.class);
        Image ownerImage = FakeImages.of(28, 40);
        Point[] pos = {new Point(350, PLATFORM_TOP - 20)}; // standing exactly on the platform
        when(owner.getImage()).thenReturn(ownerImage);
        when(owner.getPosition()).thenAnswer(i -> pos[0]);
        when(owner.getX()).thenAnswer(i -> pos[0].x);
        when(owner.getY()).thenAnswer(i -> pos[0].y);
        org.mockito.Mockito.doAnswer(i -> {
            pos[0] = i.getArgument(0);
            return null;
        }).when(owner).setPosition(org.mockito.ArgumentMatchers.any(Point.class));

        platform = mock(Platform.class);
        Image platformImage = FakeImages.of(700, 30);
        when(platform.getImage()).thenReturn(platformImage);
        when(platform.getX()).thenReturn(350.0);
        when(platform.getY()).thenReturn(PLATFORM_TOP + 15);

        physics = new PhysicsComponent(owner, List.of(platform), 4.0, 1.4);
    }

    @Test
    void landsOnPlatformWhenStandingOnIt() {
        physics.checkPlatformCollision();

        assertTrue(physics.isOnGround());
        assertEquals(0, physics.getVelocityY());
    }

    @Test
    void cannotJumpInTheAir() {
        assertFalse(physics.jump());
    }

    @Test
    void jumpFromGroundSetsUpwardVelocity() {
        physics.checkPlatformCollision();

        assertTrue(physics.jump());
        assertFalse(physics.isOnGround());
        assertEquals(physics.getJumpVelocity(), physics.getVelocityY());
    }

    @Test
    void doesNotSnapToPlatformWhileMovingUp() {
        // Regression: rising through a platform's top edge must not count as landing
        physics.setVelocityY(-3);

        assertFalse(physics.isStandingOn(platform));
    }

    @Test
    void gravityAcceleratesFallUpToMaxSpeed() {
        physics.setOnGround(false);
        for (int i = 0; i < 1000; i++) {
            physics.applyGravity();
        }

        assertEquals(10, physics.getVelocityY());
    }

    @Test
    void gravityIgnoredOnGround() {
        physics.setOnGround(true);
        physics.applyGravity();

        assertEquals(0, physics.getVelocityY());
    }

    @Test
    void moveVerticallyAppliesVelocity() {
        physics.setVelocityY(2);
        physics.moveVertically();

        assertEquals(PLATFORM_TOP - 20 + 2, owner.getY());
    }
}
