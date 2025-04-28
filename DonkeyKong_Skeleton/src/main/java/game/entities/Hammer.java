package game.entities;

import bagel.Image;
import bagel.util.Point;
import game.core.GameObject;

public class Hammer extends GameObject {
    private boolean collected = false;

    public Hammer(double x, double y) {
        super("res/hammer.png", x, y);
    }

    public void update(Mario mario) {
        if (!collected && intersects(mario)) {
            collected = true;
            mario.collectHammer();
        }
    }

    @Override
    public void render() {
        if (!collected) {
            super.render();
        }
    }

    private boolean intersects(GameObject other) {
        return super.intersects(other, 5.0, 5.0);
    }
}
