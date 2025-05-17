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
            
            // Add 5 bullets to Mario's count (this will accumulate if Mario already has a blaster)
            mario.collectBlaster(5);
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
