package game.entities;

import bagel.Image;
import bagel.util.Point;

public class IntelligentMonkey extends NormalMonkey {
    private static final Image IMG_LEFT = new Image("res/intelli_monkey_left.png");
    private static final Image IMG_RIGHT = new Image("res/intelli_monkey_right.png");

    private static final int FIRE_INTERVAL_FRAMES = 300;
    private int fireCooldown = 0;

    public IntelligentMonkey(double x, double y, String direction, String routeStr) {
        super(x, y, direction, routeStr);
    }

    @Override
    public void update() {
        super.update();  // this handles movement, snapping, edge turning
        if (!isDestroyed()) {
            fireCooldown++;
        }
    }    

    public boolean shouldFireBanana() {
        if (isDestroyed()) return false;
        if (fireCooldown >= FIRE_INTERVAL_FRAMES) {
            fireCooldown = 0;
            return true;
        }
        return false;
    }

    public Point getBananaSpawnPoint() {
        return getPosition();
    }

    @Override
    protected void updateImage() {
        image = facingRight ? IMG_RIGHT : IMG_LEFT;
    }

    @Override
    public void render() {
        if (!destroyed) {
            super.render();
        }
    }

    public boolean isFacingRight() {
        return facingRight;
    }
}


