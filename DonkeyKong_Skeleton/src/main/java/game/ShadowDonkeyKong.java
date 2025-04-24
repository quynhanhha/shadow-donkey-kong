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
import game.entities.Barrel;
import game.entities.Hammer;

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
    private final List<Barrel> barrels = new ArrayList<>();
    private Hammer hammer;
    private enum GameState { TITLE, PLAYING }
    private GameState currentState = GameState.TITLE;
    private Image background;




    public ShadowDonkeyKong(Properties gameProps, Properties messageProps) {
        super(Integer.parseInt(gameProps.getProperty("window.width")),
                Integer.parseInt(gameProps.getProperty("window.height")),
                messageProps.getProperty("home.title"));

        this.GAME_PROPS = gameProps;
        this.MESSAGE_PROPS = messageProps;
        background = new Image(GAME_PROPS.getProperty("backgroundImage"));
        loadPlatforms();
        loadBarrels();
        loadHammer();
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

    private void loadBarrels() {
        int barrelCount = Config.getAppInt("barrel.count");
        for (int i = 1; i <= barrelCount; i++) {
            String key = "barrel." + i;
            String[] coords = Config.getApp(key).split(",");
            double x = Double.parseDouble(coords[0]);
            double y = Double.parseDouble(coords[1]);
            barrels.add(new Barrel(x, y));
        }
    }
    
    private void loadHammer() {
        double x = Double.parseDouble(Config.getApp("hammer.start.x"));
        double y = Double.parseDouble(Config.getApp("hammer.start.y"));
        hammer = new Hammer(x, y);
    }    

    @Override
    protected void update(Input input) {
        if (input.wasPressed(Keys.ESCAPE)) {
            Window.close();
        }

        if (currentState == GameState.TITLE) {
            drawTitleScreen(input);
            return;
        }

        background.draw(Window.getWidth() / 2.0, Window.getHeight() / 2.0);
    
        mario.update(input);
        mario.checkPlatformCollision(platforms);
    
        for (Barrel b : barrels) {
            if (!b.trySnapToPlatform(platforms)) {
                b.update();
            }
            b.render();
        }        

        donkey.snapToPlatform(platforms);
    
        //mario.checkBarrelCollisions(barrels);  // 🔥 You'll implement this in 8d
    
        //hammer.update(mario);  // 🔥 You'll implement this in 8c
    
        for (Platform p : platforms) {
            p.render();
        }
    
        hammer.render();
    
        donkey.render();
        mario.render();
    }

    private void drawTitleScreen(Input input) {
        background.draw(Window.getWidth() / 2.0, Window.getHeight() / 2.0);
        drawCenteredText("home.title", "home.title.fontSize", Config.getAppInt("home.title.y"));
        drawCenteredText("home.prompt", "home.prompt.fontSize", Config.getAppInt("home.prompt.y"));
    
        if (input.wasPressed(Keys.ENTER)) {
            currentState = GameState.PLAYING;
        }
    }
    
    private void drawCenteredText(String textKey, String fontSizeKey, int y) {
        String text = Config.getApp(textKey);
        int fontSize = Config.getAppInt(fontSizeKey);
        Font font = new Font(Config.getApp("font"), fontSize);
        double x = (Window.getWidth() - font.getWidth(text)) / 2.0;
        font.drawString(text, x, y);
    }    

    public static void main(String[] args) {
        Properties gameProps = IOUtils.readPropertiesFile("res/app.properties");
        Properties messageProps = IOUtils.readPropertiesFile("res/message_en.properties");
        ShadowDonkeyKong game = new ShadowDonkeyKong(gameProps, messageProps);
        game.run();
    }
} 