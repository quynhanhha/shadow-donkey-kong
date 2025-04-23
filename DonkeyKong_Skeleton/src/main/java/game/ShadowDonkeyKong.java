package game;

import bagel.*;
import java.util.Properties;
import game.core.Config;
import game.IOUtils;
import game.entities.Mario;
import game.entities.Platform;
import game.entities.DonkeyKong;
import java.util.ArrayList;
import java.util.List;


/**
 * The main class for the Shadow Donkey Kong game.
 * This class extends {@code AbstractGame} and is responsible for managing game initialization,
 * updates, rendering, and handling user input.
 */
public class ShadowDonkeyKong extends AbstractGame {
    private final Properties GAME_PROPS;
    private final Properties MESSAGE_PROPS;
    private Mario mario;
    private DonkeyKong donkey;
    private final List<Platform> platforms = new ArrayList<>();

    public ShadowDonkeyKong(Properties gameProps, Properties messageProps) {
        super(Integer.parseInt(gameProps.getProperty("window.width")),
                Integer.parseInt(gameProps.getProperty("window.height")),
                messageProps.getProperty("home.title"));

        this.GAME_PROPS = gameProps;
        this.MESSAGE_PROPS = messageProps;
        loadPlatforms();
        mario = new Mario(platforms);
        donkey = new DonkeyKong();
    }

    private void loadPlatforms() {
        String raw = Config.getApp("platforms");
        if (raw.isEmpty()) {
            System.err.println("No platform data found!");
            return;
        }

        String[] pairs = raw.split(";");
        for (String pair : pairs) {
            String[] coords = pair.trim().split(",");
            double x = Double.parseDouble(coords[0]);
            double y = Double.parseDouble(coords[1]);
            platforms.add(new Platform(x, y));
        }
    }

    @Override
    protected void update(Input input) {
        if (input.wasPressed(Keys.ESCAPE)) {
            Window.close();
        }

        mario.update(input);
        mario.checkPlatformCollision(platforms);

        for (Platform p : platforms) {
            p.render();
        }
        donkey.render();
        mario.render();
    }

    public static void main(String[] args) {
        Properties gameProps = IOUtils.readPropertiesFile("res/app.properties");
        Properties messageProps = IOUtils.readPropertiesFile("res/message_en.properties");
        ShadowDonkeyKong game = new ShadowDonkeyKong(gameProps, messageProps);
        game.run();
    }
} 