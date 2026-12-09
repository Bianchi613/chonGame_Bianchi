/**
 * The {@code JavaFxMediator} class serves as an intermediary for rendering the game environment
 * and its elements using JavaFX. It coordinates the interaction between the {@link Environment}
 * and the {@link JavaFxDrawer} to manage graphical rendering.
 */



package chon.group.game.drawer;

import chon.group.game.domain.agent.Agent;
import chon.group.game.domain.agent.Bullet;
import chon.group.game.domain.effect.Explosion;
import chon.group.game.domain.environment.Environment;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;


public class JavaFxMediator implements EnvironmentDrawer {

    private final Environment environment;
    private final JavaFxDrawer drawer;

    /**
     * Constructs a JavaFxMediator with the specified environment and graphics context.
     *
     * @param environment The game environment containing agents and the protagonist.
     * @param gc The {@link GraphicsContext} used for rendering.
     */
    public JavaFxMediator(Environment environment, GraphicsContext gc) {
        this.environment = environment;
        this.drawer = new JavaFxDrawer(gc);
    }

    /**
     * Clears the environment by erasing all drawn elements on the screen.
     */
    @Override
    public void clearEnvironment() {
        drawer.clearScreen(this.environment.getWidth(), this.environment.getHeight());
    }

    /**
     * Draws the background image of the environment.
     */
    @Override
    public void drawBackground() {
        // Keep the sky, Earth, and stars fixed together.
        javafx.scene.image.Image background = this.environment.getImage();
        drawer.drawImage(background, this.environment.getPosX(), this.environment.getPosY() - 70,
                this.environment.getWidth(), this.environment.getHeight());

        // Loop the transparent lunar terrain. Mirrored alternate tiles have
        // matching edge pixels, so the circular join does not create a seam.
        javafx.scene.image.Image ground = this.environment.getGroundImage();
        double tileHeight = this.environment.getHeight() + 20;
        double scale = tileHeight / ground.getHeight();
        double tileWidth = ground.getWidth() * scale;
        double scroll = this.environment.getBackgroundOffset();
        double offset = scroll % tileWidth;
        long firstTile = (long) (scroll / tileWidth);
        double groundY = this.environment.getHeight() - tileHeight;
        double firstX = -offset;
        drawGroundTile(ground, firstX, groundY, tileWidth, tileHeight, firstTile);
        drawGroundTile(ground, firstX + tileWidth, groundY, tileWidth, tileHeight, firstTile + 1);
    }

    /**
     * Renders all agents and the protagonist within the environment,
     * including their health bars and status panels.
     */
    @Override
    public void drawAgents() {
        for (Agent agent : this.environment.getAgents()) {
            boolean boss = agent.isBoss();
            drawer.drawJets(agent.getPosX(), agent.getPosY(), agent.getWidth(), agent.getHeight(),
                    agent.getJetDirection(), agent.isFlipped(), 0, System.currentTimeMillis());
            drawer.drawActor(agent.getImage(),
                    agent.getPosX(),
                    agent.getPosY(),
                    agent.getWidth(),
                    agent.getHeight(), agent.isHit());
            drawer.drawLifeBar(agent.getHealth(),
                    agent.getFullHealth(),
                    agent.getWidth(),
                    agent.getPosX(),
                    agent.getPosY(),
                    boss ? Color.ORANGERED : Color.DARKRED);
        }
        Agent protagonist = this.environment.getProtagonist();
        if (protagonist.getHealth() > 0) {
            boolean visible = !protagonist.isProtected()
                    || (System.currentTimeMillis() / 120) % 2 == 0;
            if (visible) {
                drawer.drawJets(protagonist.getPosX(), protagonist.getPosY(),
                        protagonist.getWidth(), protagonist.getHeight(),
                        protagonist.getJetDirection(), protagonist.isFlipped(),
                        -14, System.currentTimeMillis());
                drawer.drawActor(protagonist.getImage(), protagonist.getPosX(),
                        protagonist.getPosY(), protagonist.getWidth(),
                        protagonist.getHeight(), protagonist.isHit());
            }
            drawer.drawLifeBar(protagonist.getHealth(), protagonist.getFullHealth(),
                    protagonist.getWidth(), protagonist.getPosX(), protagonist.getPosY(),
                    Color.GREEN);
        }
    }

    /**
     * Draws the protagonist's life bar on the screen.
     */
    @Override
    public void drawLifeBar() {
        drawer.drawLifeBar(
                this.environment.getProtagonist().getHealth(),
                this.environment.getProtagonist().getFullHealth(),
                this.environment.getProtagonist().getWidth(),
                this.environment.getProtagonist().getPosX(),
                this.environment.getProtagonist().getPosY(),
                Color.GREEN);
    }

    /**
     * Draws the protagonist's status panel on the screen.
     */
    @Override
    public void drawStatusPanel() {
        drawer.drawStatusPanel(this.environment.getProtagonist().getPosX(),
                this.environment.getProtagonist().getPosY());
    }

    /**
     * Draws the pause screen overlay, displaying a pause image centered within the environment.
     */
    @Override
    public void drawPauseScreen() {
        drawer.drawPauseScreen(this.environment.getPauseImage(),
                (int) this.environment.getPauseImage().getWidth(),
                (int) this.environment.getPauseImage().getHeight(),
                this.environment.getWidth(),
                this.environment.getHeight());
    }

    @Override
    public void drawBullets() {
        for (Bullet bullet : environment.getBullets()) {
            drawer.drawProjectile(bullet.getX(), bullet.getY(), bullet.getSize(), bullet.getColor());
        }
    }

    @Override
    public void drawExplosions() {
        for (Explosion explosion : environment.getExplosions()) {
            drawer.drawExplosion(explosion);
        }
    }

    @Override
    public void drawGameMessage(String message, int credits, int countdown) {
        drawer.drawGameMessage(message, credits, countdown,
                environment.getWidth(), environment.getHeight());
    }

    @Override
    public void drawVictoryEntry(String name, int score, int highScore,
                                 String highScoreName,
                                 boolean saved, boolean saveError) {
        drawer.drawVictoryEntry(name, score, highScore, highScoreName, saved, saveError,
                environment.getWidth(), environment.getHeight());
    }

    @Override
    public void drawHud(int lives, int score, int highScore) {
        drawer.drawHud(lives, score, highScore);
    }

    private void drawGroundTile(javafx.scene.image.Image ground, double x, double y,
                                double width, double height, long tileIndex) {
        if (tileIndex % 2 == 0) drawer.drawImage(ground, (int) x, (int) y,
                (int) width, (int) height);
        else drawer.drawMirroredImage(ground, x, y, width, height);
    }
}
