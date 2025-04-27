package game;

import bagel.*;
import java.util.Properties;
import java.util.HashSet;
import java.util.Set;
import game.core.Config;
import game.IOUtils;
import game.entities.Mario;
import game.entities.Platform;
import game.entities.DonkeyKong;
import java.util.ArrayList;
import java.util.List;
import game.entities.Barrel;
import game.entities.Hammer;
import game.entities.Ladder;

/**
 * The main class for the Shadow Donkey Kong game.
 * This class extends {@code AbstractGame} and is responsible for managing game initialization,
 * updates, rendering, and handling user input.
 */
public class ShadowDonkeyKong extends AbstractGame {
    // Game state enum
    private enum GameState { TITLE, PLAYING, GAME_OVER, WIN }
    
    // Game properties
    private final Properties GAME_PROPS;
    private final Properties MESSAGE_PROPS;
    private Image background;
    private GameState currentState = GameState.TITLE;
    private int maxFrames;
    private int currentFrame = 0;

    
    // Game entities
    private Mario mario;
    private DonkeyKong donkey;
    private Hammer hammer;
    private final List<Platform> platforms = new ArrayList<>();
    private final List<Barrel> barrels = new ArrayList<>();
    private final List<Ladder> ladders = new ArrayList<>();
    private Set<Barrel> jumpedThisAirTime = new HashSet<>();    


    /**
     * Initializes the game with the provided properties
     */
    public ShadowDonkeyKong(Properties gameProps, Properties messageProps) {
        super(Integer.parseInt(gameProps.getProperty("window.width")),
              Integer.parseInt(gameProps.getProperty("window.height")),
              messageProps.getProperty("home.title"));

        this.GAME_PROPS = gameProps;
        this.MESSAGE_PROPS = messageProps;
        this.background = new Image(GAME_PROPS.getProperty("backgroundImage"));
        
        initializeGame();
    }
    
    /**
     * Initializes or resets all game entities to their starting state
     */
    private void initializeGame() {
        loadPlatforms();
        loadLadders();
        connectLadders();
        loadBarrels();
        loadHammer();
        
        mario = new Mario(platforms);
        donkey = new DonkeyKong();
        donkey.snapToPlatform(platforms);

        this.maxFrames = Config.getAppInt("gamePlay.maxFrames"); 
        this.currentFrame = 0;

    }

    /**
     * Loads platforms from configuration
     */
    private void loadPlatforms() {
        platforms.clear();
        String raw = Config.getApp("platforms");
        
        if (raw.isEmpty()) {
            System.err.println("No platform data found!");
            return;
        }

        for (String pair : raw.split(";")) {
            String[] coords = pair.trim().split(",");
            platforms.add(new Platform(
                Double.parseDouble(coords[0]),
                Double.parseDouble(coords[1])
            ));
        }
    }

    /**
     * Loads barrels from configuration
     */
    private void loadBarrels() {
        barrels.clear();
        int barrelCount = Config.getAppInt("barrel.count");
        
        for (int i = 1; i <= barrelCount; i++) {
            String[] coords = Config.getApp("barrel." + i).split(",");
            barrels.add(new Barrel(
                Double.parseDouble(coords[0]),
                Double.parseDouble(coords[1])
            ));
        }
    }
    
    /**
     * Loads the hammer from configuration
     */
    private void loadHammer() {
        hammer = new Hammer(
            Double.parseDouble(Config.getApp("hammer.start.x")),
            Double.parseDouble(Config.getApp("hammer.start.y"))
        );
    }  
    
    private void loadLadders() {
        ladders.clear();
        int ladderCount = Config.getAppInt("ladder.count");
    
        for (int i = 1; i <= ladderCount; i++) {
            String[] coords = Config.getApp("ladder." + i).split(",");
            ladders.add(new Ladder(
                Double.parseDouble(coords[0]),
                Double.parseDouble(coords[1])
            ));
        }
    }    

    /**
     * Connects ladders to the appropriate platforms
     */
    private void connectLadders() {
        for (Ladder ladder : ladders) {
            ladder.connectToPlatformAbove(platforms);
        }
    }

    @Override
    protected void update(Input input) {
        if (input.wasPressed(Keys.ESCAPE)) {
            Window.close();
        }

        // Draw background for all game states
        background.draw(Window.getWidth() / 2.0, Window.getHeight() / 2.0);

        // Handle different game states
        switch (currentState) {
            case TITLE:
                updateTitleScreen(input);
                break;
            case GAME_OVER:
                updateGameOverScreen(input);
                break;
            case WIN:
                updateWinScreen(input);
                break;
            case PLAYING:
                updateGamePlay(input);
                break;
        }
    }
    
    /**
     * Updates and renders the title screen
     */
    private void updateTitleScreen(Input input) {
        drawCenteredText("home.title", "home.title.fontSize", Config.getAppInt("home.title.y"));
        drawCenteredText("home.prompt", "home.prompt.fontSize", Config.getAppInt("home.prompt.y"));
    
        if (input.wasPressed(Keys.ENTER)) {
            currentState = GameState.PLAYING;
        }
    }
    
    /**
     * Updates and renders the game over screen
     */
    private void updateGameOverScreen(Input input) {
        Font font = new Font(Config.getApp("font"), Config.getAppInt("gameEnd.status.fontSize"));
        drawCenteredString(font, "GAME OVER, YOU LOST!", Config.getAppInt("gameEnd.status.y"));

        font = new Font(Config.getApp("font"), Config.getAppInt("gameEnd.scores.fontSize"));

        drawCenteredString(font, "YOUR FINAL SCORE " + mario.getFinalScore(), Config.getAppInt("gameEnd.status.y") + 60);
        drawCenteredString(font, "PRESS SPACE TO CONTINUE...", Window.getHeight() - 100);
        
        if (input.wasPressed(Keys.SPACE)) {
            restartGame();
        }
    }

    private void updateWinScreen(Input input) {
        Font font = new Font(Config.getApp("font"), Config.getAppInt("gameEnd.status.fontSize"));
        drawCenteredString(font, "CONGRATULATIONS, YOU WON!", Config.getAppInt("gameEnd.status.y"));
    
        font = new Font(Config.getApp("font"), Config.getAppInt("gameEnd.scores.fontSize"));
    
        drawCenteredString(font, "YOUR FINAL SCORE " + mario.getFinalScore(), Config.getAppInt("gameEnd.status.y") + 60);
        drawCenteredString(font, "PRESS SPACE TO CONTINUE...", Window.getHeight() - 100);
    
        if (input.wasPressed(Keys.SPACE)) {
            restartGame();
        }
    }    
    
    /**
     * Updates and renders the main gameplay
     */
    private void updateGamePlay(Input input) {
        currentFrame++;
        System.out.println("\n=== Frame: " + currentFrame + " ===");
        
        if (currentFrame >= maxFrames) {
            currentState = GameState.GAME_OVER;
            return;
        }

        // Reset barrel scoring flags at the start of each frame
        System.out.println("\n=== NEW FRAME: " + currentFrame + " ===");
        System.out.println("Resetting barrel flags for " + barrels.size() + " barrels");
        barrels.forEach(Barrel::resetFrameFlags);

        // First check ladder collisions to detect climbing opportunities
        mario.checkLadderCollisions(ladders, input);

        double oldBottomY = mario.getBottomY();
        System.out.println("Capturing oldBottomY = " + oldBottomY + " before update");

        // Process input and handle vertical movement (gravity) first
        mario.update(input);

        // Very important: check for jump scoring BEFORE platform collision
        // This ensures we score jumps while Mario is still falling, before being snapped to platform
        System.out.println("After update, calling awardJumpPoints with oldBottomY = " + oldBottomY);
        mario.awardJumpPoints(barrels, oldBottomY);

        mario.checkBarrelCollisions(barrels);

        // Platform collision check AFTER jump scoring
        if (!mario.isClimbing()) {
            mario.checkPlatformCollision(platforms);
        }

        // Check win condition
        if (mario.intersects(donkey) && mario.hasHammer()) {
            currentState = GameState.WIN;
            return;
        }
        
        // Update other game elements
        hammer.update(mario);
        
        // Update barrels and check for death collisions
        updateBarrels();

        // Check collision with Donkey Kong for game over
        if (mario.intersects(donkey) && !mario.hasHammer()) {
            currentState = GameState.GAME_OVER;
        }
        
        // Render everything
        renderGameEntities();
        renderHUD();
    }
    
    /**
     * Updates all barrels and checks for collisions
     */
    private void updateBarrels() {
        for (Barrel barrel : barrels) {
            if (!barrel.isDestroyed()) {
                barrel.update();
                barrel.trySnapToPlatform(platforms);
                
                // Only trigger game over if not holding hammer and colliding with barrel
                if (mario.intersects(barrel) && !mario.hasHammer()) {
                    currentState = GameState.GAME_OVER;
                }
            }
        }
        
        // Print current score for debugging
        System.out.println("Current score: " + mario.getFinalScore() + 
                           " (Destroyed: " + mario.getDestroyedBarrelsCount() + 
                           ", Jumped: " + mario.getJumpedBarrelsCount() + ")");
    }
    
    /**
     * Renders all game entities
     */
    private void renderGameEntities() {
        // Render in order: platforms, ladders, hammer, barrels, donkey, mario
        platforms.forEach(Platform::render);
        ladders.forEach(Ladder::render);
        hammer.render();
        barrels.forEach(Barrel::render);
        donkey.render();
        mario.render();
    }

    private void renderHUD() {
        int fontSize = Config.getAppInt("gamePlay.score.fontSize");
        int x = Config.getAppInt("gamePlay.score.x");
        int y = Config.getAppInt("gamePlay.score.y");
    
        Font font = new Font(Config.getApp("font"), fontSize);
    
        int score = mario.getFinalScore();
        int timeLeft = (maxFrames - currentFrame) / 60;
    
        font.drawString("SCORE " + score, x, y);
        font.drawString("TIME LEFT " + timeLeft, x, y + 30);
    }    
    
    /**
     * Restarts the game after game over
     */
    private void restartGame() {
        initializeGame();
        currentState = GameState.PLAYING;
    }
    
    /**
     * Draws text centered horizontally at the given y position
     */
    private void drawCenteredText(String textKey, String fontSizeKey, int y) {
        String text = Config.getApp(textKey);
        int fontSize = Config.getAppInt(fontSizeKey);
        Font font = new Font(Config.getApp("font"), fontSize);
        drawCenteredString(font, text, y);
    }
    
    /**
     * Draws a string centered horizontally at the given y position
     */
    private void drawCenteredString(Font font, String text, int y) {
        double x = (Window.getWidth() - font.getWidth(text)) / 2.0;
        font.drawString(text, x, y);
    }

    public static void main(String[] args) {
        Properties gameProps = IOUtils.readPropertiesFile("res/app.properties");
        Properties messageProps = IOUtils.readPropertiesFile("res/message_en.properties");
        new ShadowDonkeyKong(gameProps, messageProps).run();
    }
} 