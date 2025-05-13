package game.entities;

import game.core.GameObject;

public class Blaster extends GameObject {
    private boolean collected = false;

    public Blaster(double x, double y) {
        super("res/blaster.png", x, y);
    }

    public void update(Mario mario) {
        if (!collected && intersects(mario)) {
            collected = true;
            mario.collectBlaster(5); // always gives 5 bullets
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
