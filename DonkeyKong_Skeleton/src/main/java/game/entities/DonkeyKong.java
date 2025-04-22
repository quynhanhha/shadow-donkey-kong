package game.entities;

import game.core.Config;
import game.core.GameObject;

public class DonkeyKong extends GameObject {
    public DonkeyKong() {
        super("res/donkey_kong.png",
              Config.getAppInt("donkey.x"),
              Config.getAppInt("donkey.y"));
    }
}
