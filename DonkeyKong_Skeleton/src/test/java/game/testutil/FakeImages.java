package game.testutil;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.when;

import bagel.Image;
import org.mockito.MockedConstruction;

/**
 * Test helpers for code that creates {@link bagel.Image} objects.
 *
 * A real Image needs an open game window, so tests replace it with a mock that
 * only reports a fixed size.
 */
public final class FakeImages {
    private FakeImages() {}

    /**
     * Intercepts every {@code new Image(...)} until the returned scope is closed.
     * Each intercepted image reports the given size.
     */
    public static MockedConstruction<Image> withSize(double width, double height) {
        return mockConstruction(Image.class, (img, context) -> {
            when(img.getWidth()).thenReturn(width);
            when(img.getHeight()).thenReturn(height);
        });
    }

    /**
     * Creates a standalone mock image of the given size.
     */
    public static Image of(double width, double height) {
        Image img = mock(Image.class);
        when(img.getWidth()).thenReturn(width);
        when(img.getHeight()).thenReturn(height);
        return img;
    }
}
