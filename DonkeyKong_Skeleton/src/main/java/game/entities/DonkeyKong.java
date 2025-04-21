package main.java.game.entities;

import main.java.game.core.Config;
import main.java.game.core.GameObject;

public class DonkeyKong extends GameObject {
    public DonkeyKong() {
        super("res/donkey_kong.png",
              Config.getAppInt("donkey.x"),
              Config.getAppInt("donkey.y"));
    }
}
