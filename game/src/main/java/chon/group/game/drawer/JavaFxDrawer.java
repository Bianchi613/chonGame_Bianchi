/**
 * The {@code JavaFxDrawer} class is responsible for rendering various elements
 * of the game environment using JavaFX. It provides methods to draw images,
 * life bars, status panels, and the pause screen.
 */


package chon.group.game.drawer;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import chon.group.game.domain.effect.Explosion;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * Handles rendering elements of the game environment using JavaFX.
 */
public class JavaFxDrawer {

    /** The graphics context used to render the environment. */
    private final GraphicsContext gc;

    /**
     * Constructor to initialize the JavaFxDrawer.
     *
     * @param gc       The GraphicsContext instance used for rendering.
     */
    public JavaFxDrawer(GraphicsContext gc) {
        this.gc = gc;
    }

    /**
     * Clears the canvas area, removing previously drawn elements.
     *
     * @param width  The width of the area to clear.
     * @param height The height of the area to clear.
     */
    public void clearScreen(int width, int height) {
        this.gc.clearRect(0, 0, width, height);
    }

    /**
     * Renders an image at the specified position and dimensions.
     *
     * @param image The image to be drawn.
     * @param posX  The x-coordinate position.
     * @param posY  The y-coordinate position.
     * @param width The width of the image.
     * @param height The height of the image.
     */
    public void drawImage(Image image, int posX, int posY, int width, int height) {
        this.gc.drawImage(image, posX, posY, width, height);
    }

    public void drawImage(Image image, double sourceX, double sourceY, double sourceWidth,
                          double sourceHeight, double posX, double posY,
                          double width, double height) {
        this.gc.drawImage(image, sourceX, sourceY, sourceWidth, sourceHeight,
                posX, posY, width, height);
    }

    public void drawMirroredImage(Image image, double posX, double posY,
                                  double width, double height) {
        gc.save();
        gc.translate(posX + width, 0);
        gc.scale(-1, 1);
        gc.drawImage(image, 0, 0, image.getWidth(), image.getHeight(),
                0, posY, width, height);
        gc.restore();
    }

    public void drawActor(Image image, int posX, int posY, int width, int height, boolean hit) {
        gc.setGlobalAlpha(hit ? 0.55 : 1.0);
        gc.drawImage(image, posX, posY, width, height);
        gc.setGlobalAlpha(1.0);
    }

    public void drawJets(int posX, int posY, int width, int height,
                         int direction, boolean facingLeft, int verticalOffset, long timeMillis) {
        if (direction == 0) return;
        double flicker = (timeMillis % 90) / 90.0;
        double flameLength = 14 + flicker * 10;
        double nozzleX = facingLeft ? posX + width - 3 : posX + 3;
        double centerY = posY + height / 2.0 + verticalOffset;
        double tipX = nozzleX + (facingLeft ? flameLength : -flameLength);

        gc.setFill(Color.rgb(255, 75, 20, 0.9));
        gc.fillPolygon(new double[] { nozzleX, nozzleX, tipX, nozzleX },
                new double[] { centerY - 8, centerY + 8, centerY, centerY }, 4);
        gc.setFill(Color.rgb(255, 220, 95, 0.95));
        double innerLength = flameLength * 0.62;
        double innerTipX = nozzleX + innerLength;
        gc.fillPolygon(new double[] { nozzleX, nozzleX, innerTipX, nozzleX },
                new double[] { centerY - 4, centerY + 4, centerY, centerY }, 4);
    }

    public void drawProjectile(double posX, double posY, int size, Color color) {
        gc.setFill(color);
        gc.fillOval(posX, posY, size, size);
        gc.setFill(Color.WHITE);
        gc.fillOval(posX + size * 0.3, posY + size * 0.3, size * 0.4, size * 0.4);
    }

    public void drawExplosion(Explosion explosion) {
        double progress = explosion.getProgress();
        double alpha = 1.0 - progress;
        double maxRadius = Math.min(explosion.getSize() * 1.35, 150);
        double radius = 5 + maxRadius * progress;
        double innerRadius = radius * (1.0 - progress * 0.55);
        double x = explosion.getX();
        double y = explosion.getY();

        gc.save();
        gc.setGlobalAlpha(alpha);
        gc.setFill(Color.ORANGERED);
        gc.fillOval(x - radius, y - radius, radius * 2, radius * 2);
        gc.setFill(Color.ORANGE);
        gc.fillOval(x - innerRadius, y - innerRadius, innerRadius * 2, innerRadius * 2);
        gc.setFill(Color.YELLOW);
        double core = Math.max(2, innerRadius * 0.42);
        gc.fillOval(x - core, y - core, core * 2, core * 2);

        gc.setStroke(Color.YELLOW);
        gc.setLineWidth(2.5);
        for (int i = 0; i < 8; i++) {
            double angle = (Math.PI * 2 * i / 8) + progress * 0.8;
            double inner = radius * 0.7;
            double outer = radius * (1.1 + (i % 3) * 0.1);
            gc.strokeLine(x + Math.cos(angle) * inner, y + Math.sin(angle) * inner,
                    x + Math.cos(angle) * outer, y + Math.sin(angle) * outer);
        }
        gc.restore();
    }

    public void drawHitEffect(int posX, int posY, int width, int height) {
        gc.setGlobalAlpha(0.65);
        gc.setFill(Color.WHITE);
        gc.fillRect(posX, posY, width, height);
        gc.setGlobalAlpha(1.0);
    }

    public void drawGameMessage(String message, int credits, int countdown,
                                int width, int height) {
        gc.save();
        gc.setFill(Color.rgb(0, 0, 0, 0.68));
        gc.fillRect(0, 0, width, height);
        gc.setFill(Color.rgb(255, 205, 65));
        gc.setTextAlign(javafx.scene.text.TextAlignment.CENTER);
        gc.setFont(Font.font("Arial Black", FontWeight.BOLD, 54));
        gc.fillText(message, width / 2.0, height / 2.0 - 170);
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Consolas", FontWeight.BOLD, 34));
        gc.fillText("CONTINUE?", width / 2.0, height / 2.0 - 95);
        gc.setFill(Color.rgb(255, 205, 65));
        gc.setFont(Font.font("Consolas", FontWeight.BOLD, 150));
        gc.fillText(Integer.toString(countdown), width / 2.0, height / 2.0 + 95);
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Consolas", FontWeight.BOLD, 22));
        gc.fillText("CRÉDITOS: " + credits, width / 2.0, height / 2.0 + 140);
        gc.restore();
    }

    public void drawVictoryEntry(String name, int score, int highScore,
                                 String highScoreName,
                                 boolean saved, boolean saveError,
                                 int width, int height) {
        gc.save();
        gc.setFill(Color.rgb(0, 2, 13, 0.82));
        gc.fillRect(0, 0, width, height);
        gc.setTextAlign(javafx.scene.text.TextAlignment.CENTER);
        gc.setFill(Color.rgb(255, 205, 65));
        gc.setFont(Font.font("Arial Black", FontWeight.BOLD, 58));
        gc.fillText("VITÓRIA!", width / 2.0, height / 2.0 - 145);
        gc.setFont(Font.font("Consolas", FontWeight.BOLD, 26));
        gc.fillText(String.format("PONTOS: %06d", score), width / 2.0,
                height / 2.0 - 92);
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Consolas", FontWeight.BOLD, 19));
        gc.fillText(String.format("RECORDE: %06d  %s", highScore, highScoreName), width / 2.0,
                height / 2.0 - 54);
        gc.fillText(saved ? "NOME REGISTRADO" : "DIGITE SEU NOME",
                width / 2.0, height / 2.0 + 10);
        gc.setFill(Color.rgb(100, 220, 255));
        gc.setFont(Font.font("Consolas", FontWeight.BOLD, 34));
        gc.fillText(saved ? name : name + "_", width / 2.0, height / 2.0 + 62);
        if (!saved) {
            gc.setFill(saveError ? Color.ORANGERED : Color.WHITE);
            gc.setFont(Font.font("Consolas", FontWeight.BOLD, 19));
            gc.fillText(saveError ? "ERRO AO SALVAR. PRESSIONE ENTER NOVAMENTE"
                            : "ENTER PARA SALVAR O RECORDE",
                    width / 2.0, height / 2.0 + 112);
        }
        gc.restore();
    }

    public void drawHud(int lives, int score, int highScore) {
        gc.setFill(Color.rgb(0, 0, 0, 0.55));
        gc.fillRoundRect(12, 12, 132, 36, 8, 8);
        gc.fillRoundRect(156, 12, 430, 36, 8, 8);
        gc.fillRoundRect(12, 54, 375, 30, 8, 8);
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Verdana", FontWeight.BOLD, 15));
        gc.fillText("VIDAS: " + lives, 24, 35);
        gc.fillText(String.format("PONTOS: %06d   RECORDE: %06d", score, highScore),
                168, 35);
        gc.setFont(Font.font("Verdana", 13));
        gc.fillText("Setas: mover   Z: atirar   P: pausar", 22, 74);
    }

    /**
     * Renders the protagonist's life bar.
     *
     * @param health     The current health value.
     * @param fullHealth The maximum health value.
     * @param width      The width of the life bar.
     * @param posX       The x-coordinate position.
     * @param posY       The y-coordinate position.
     * @param color      The color of the life bar.
     */
    public void drawLifeBar(int health, int fullHealth, int width, int posX, int posY, Color color) {
        int borderThickness = 2;
        int barHeight = 5;
        int lifeSpan = Math.max(0, Math.round((float) ((health * 100 / fullHealth) * width) / 100));
        int barY = 15;
        
        this.gc.setFill(Color.BLACK);
        this.gc.fillRect(posX, posY - barY, width, barHeight + (borderThickness * 2));
        
        this.gc.setFill(color);
        this.gc.fillRect(posX + borderThickness,
                posY - (barY - borderThickness),
                Math.max(0, lifeSpan - (borderThickness * 2)),
                barHeight);
    }

    /**
     * Displays a status panel showing the protagonist's coordinates.
     *
     * @param posX The x-coordinate of the protagonist.
     * @param posY The y-coordinate of the protagonist.
     */
    public void drawStatusPanel(int posX, int posY) {
        Font theFont = Font.font("Verdana", FontWeight.BOLD, 14);
        this.gc.setFont(theFont);
        this.gc.setFill(Color.BLACK);
        this.gc.fillText("X: " + posX, posX + 10, posY - 40);
        this.gc.fillText("Y: " + posY, posX + 10, posY - 25);
    }

    /**
     * Renders the pause screen, centering the pause image within the environment.
     *
     * @param image       The image representing the pause screen.
     * @param imageWidth  The width of the pause image.
     * @param imageHeight The height of the pause image.
     * @param width       The total width of the environment.
     * @param height      The total height of the environment.
     */
    public void drawPauseScreen(Image image, int imageWidth, int imageHeight, int width, int height) {
        if (image != null && this.gc != null) {
            double centerX = (width - imageWidth) / 2;
            double centerY = (height - imageHeight) / 2;
            this.gc.drawImage(image, centerX, centerY);
        }
    }
}
