package game.components;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import bagel.Image;
import game.core.GameObject;
import game.testutil.FakeImages;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ScoreComponentTest {
    private ScoreComponent score;

    @BeforeEach
    void setUp() {
        GameObject owner = mock(GameObject.class);
        Image image = FakeImages.of(28, 40);
        when(owner.getImage()).thenReturn(image);
        when(owner.getY()).thenReturn(100.0);

        score = new ScoreComponent(owner, mock(PhysicsComponent.class), mock(LadderManager.class));
    }

    @Test
    void startsAtZero() {
        assertEquals(0, score.getFinalScore());
    }

    @Test
    void destroyingBarrelAwardsPoints() {
        // Regression: destroyed barrels used to be counted but not scored
        score.incrementDestroyedBarrels();
        score.incrementDestroyedBarrels();

        assertEquals(2, score.getDestroyedBarrelsCount());
        assertEquals(2 * ScoreComponent.BARREL_DESTROY_POINTS, score.getFinalScore());
    }

    @Test
    void addToScoreAccumulates() {
        score.addToScore(100);
        score.addToScore(50);

        assertEquals(150, score.getFinalScore());
    }

    @Test
    void setScoreOverwrites() {
        score.addToScore(100);
        score.setScore(7);

        assertEquals(7, score.getFinalScore());
    }
}
