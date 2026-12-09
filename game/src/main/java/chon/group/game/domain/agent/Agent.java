package chon.group.game.domain.agent;

import java.util.List;

import javafx.scene.SnapshotParameters;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;

/**
 * Represents an agent in the game, with properties such as position, size,
 * speed, and image.
 * The agent can move in specific directions and chase a target.
 */
public class Agent {

    public enum FlightPattern { PATROL, WAVE, LEVEL, DIVE, ZIGZAG }

    /** X position (horizontal) of the agent. */
    private int posX;

    /** Y (vertical) position of the agent. */
    private int posY;

    /** Height of the agent. */
    private int height;

    /** Width of the agent. */
    private int width;

    /** Agent speed. */
    private int speed;

    /** Image representing the agent. */
    private Image image;

    /** Indicates if the agent is facing left. */
    private boolean flipped = false;

    /** The initial agent's health. */
    private int health;
    private boolean boss = false;
    private int scoreValue = 100;

    /** The maximum agent's health. */
    private int fullHealth;

    /* The time of the last hit taken. */
    private long lastHitTime = 0;
    private long nextShotTime = 0;
    private long protectedUntil = 0;

    /* Flag to control the invulnerability status of the agent. */
    private boolean invulnerable;

    /* Invulnerability (in milliseconds) */
    private final long INVULNERABILITY_COOLDOWN = 500;

    private volatile int jetDirection = 0;
    private int verticalPatrolDirection = 1;
    private FlightPattern flightPattern = FlightPattern.PATROL;
    private int horizontalSpeed = 2;
    private int flightAnchorY;
    private int flightTick;
    private double flightPhase;

    // Movement boundaries
    private int minX = 0;
    private int maxX = 1300; // Assuming the right side boundary
    private int minY = 0;
    private int maxY = 780;

    /**
     * Constructor to initialize the agent properties including its direction.
     *
     * @param posX      the agent's initial X (horizontal) position
     * @param posY      the agent's initial Y (vertical) position
     * @param height    the agent's height
     * @param width     the agent's width
     * @param speed     the agent's speed
     * @param health    the agent's health
     * @param pathImage the path to the agent's image
     * @param flipped   the agent's direction (RIGHT=0 or LEFT=1)
     */
    public Agent(int posX, int posY, int height, int width, int speed, int health, String pathImage, boolean flipped) {
        this.posX = Math.max(minX, Math.min(posX, maxX - width));  // Limite horizontal
        this.posY = Math.max(minY, Math.min(posY, maxY - height));  // Limite vertical
        this.height = height;
        this.width = width;
        this.speed = speed;
        this.health = health;
        this.fullHealth = health;
        this.image = new Image(getClass().getResource(pathImage).toExternalForm());
        this.flipped = flipped;
        this.flightAnchorY = this.posY;
    }

    /**
     * Constructor to initialize the agent properties without direction.
     *
     * @param posX      the agent's initial X (horizontal) position
     * @param posY      the agent's initial Y (vertical) position
     * @param height    the agent's height
     * @param width     the agent's width
     * @param speed     the agent's speed
     * @param health    the agent's health
     * @param pathImage the path to the agent's image
     */
    public Agent(int posX, int posY, int height, int width, int speed, int health, String pathImage) {
        this(posX, posY, height, width, speed, health, pathImage, false);
    }

    // Getter and setter methods

    public int getPosX() {
        return posX;
    }

    public void setPosX(int posX) {
        this.posX = Math.max(minX, Math.min(posX, maxX - width));  // Limite horizontal
    }

    /** Moves an agent with the scrolling world, including beyond screen edges. */
    public void shiftX(int amount) {
        this.posX += amount;
    }

    public int getPosY() {
        return posY;
    }

    public void setPosY(int posY) {
        this.posY = Math.max(minY, Math.min(posY, maxY - height));
    }

    public int getHeight() {
        return height;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public int getWidth() {
        return width;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public int getSpeed() {
        return speed;
    }

    public void setSpeed(int speed) {
        this.speed = speed;
    }

    public int getHealth() {
        return health;
    }

    public void setHealth(int health) {
        this.health = health;
    }

    public int getFullHealth() {
        return fullHealth;
    }

    public boolean isBoss() {
        return boss;
    }

    public void setBoss(boolean boss) {
        this.boss = boss;
    }

    public int getScoreValue() {
        return scoreValue;
    }

    public void setScoreValue(int scoreValue) {
        this.scoreValue = scoreValue;
    }

    public void setFullHealth(int fullHealth) {
        this.fullHealth = fullHealth;
    }

    public Image getImage() {
        return image;
    }

    public void setImage(Image image) {
        this.image = image;
    }

    public boolean isFlipped() {
        return flipped;
    }

    public void setFlipped(boolean flipped) {
        this.flipped = flipped;
    }

    public long getLastHitTime() {
        return lastHitTime;
    }

    public void setLastHitTime(long lastHitTime) {
        this.lastHitTime = lastHitTime;
    }

    public long getInvulnerabilityCooldown() {
        return INVULNERABILITY_COOLDOWN;
    }

    public boolean isInvulnerable() {
        return invulnerable;
    }

    public void setInvulnerable(boolean invulnerable) {
        this.invulnerable = invulnerable;
    }

    // Flip image horizontally for direction
    private void flipImage() {
        ImageView flippedImage = new ImageView(image);
        flippedImage.setScaleX(-1);
        SnapshotParameters params = new SnapshotParameters();
        params.setFill(Color.TRANSPARENT);
        this.flipped = !this.flipped;
        this.image = flippedImage.snapshot(params, null);
    }

    // Moves the agent based on input directions (RIGHT, LEFT, UP, DOWN)
    public void move(List<String> movements) {
        int deltaX = 0;
        int deltaY = 0;
        if (movements.contains("RIGHT") && !movements.contains("LEFT")) {
            deltaX = speed;
            if (flipped) {
                this.flipImage();
            }
        } else if (movements.contains("LEFT") && !movements.contains("RIGHT")) {
            deltaX = -speed;
            if (!flipped) {
                this.flipImage();
            }
        }
        if (movements.contains("UP") && !movements.contains("DOWN")) deltaY = -speed;
        else if (movements.contains("DOWN") && !movements.contains("UP")) deltaY = speed;

        // Keep diagonal movement at roughly the same speed as straight movement.
        if (deltaX != 0 && deltaY != 0) {
            int diagonalSpeed = Math.max(1, (int) Math.round(speed / Math.sqrt(2)));
            deltaX = deltaX > 0 ? diagonalSpeed : -diagonalSpeed;
            deltaY = deltaY > 0 ? diagonalSpeed : -diagonalSpeed;
        }
        jetDirection = deltaY < 0 ? -1 : (deltaY > 0 ? 1 : (deltaX != 0 ? 2 : 0));
        setPosX(posX + deltaX);
        setPosY(posY + deltaY);
    }

    // Take damage and handle invulnerability
    public boolean takeDamage(int damage) {
        if (isProtected()) return false;
        this.invulnerable = this.updateInvulnerability();
        if (!this.invulnerable && this.health > 0) {
            this.health = Math.max(0, this.health - damage);
            this.lastHitTime = System.currentTimeMillis();
            this.invulnerable = true;
            return true;
        }
        return false;
    }

    public void protectFor(long milliseconds) {
        protectedUntil = System.currentTimeMillis() + milliseconds;
    }

    public boolean isProtected() {
        return System.currentTimeMillis() < protectedUntil;
    }

    /** True briefly after damage, for the hit flash effect. */
    public boolean isHit() {
        long elapsed = System.currentTimeMillis() - lastHitTime;
        return lastHitTime > 0 && elapsed >= 0 && elapsed < 180;
    }

    /** Returns -1 while rising, 1 while descending, and 0 while level. */
    public int getJetDirection() {
        return jetDirection;
    }

    public boolean canShoot(long now, long cooldown) {
        if (now < nextShotTime) return false;
        nextShotTime = now + cooldown;
        return true;
    }

    public void setNextShotTime(long nextShotTime) {
        this.nextShotTime = nextShotTime;
    }

    public void setFlight(FlightPattern pattern, int leftSpeed, double phase) {
        this.flightPattern = pattern;
        this.horizontalSpeed = Math.max(1, leftSpeed);
        this.flightPhase = phase;
        this.flightAnchorY = posY;
        this.flightTick = 0;
    }

    /** Every enemy pattern moves left; only the vertical path changes. */
    public void advanceEnemy(int minY, int maxY) {
        shiftX(-horizontalSpeed);
        flightTick++;
        int previousY = posY;
        int targetY;
        switch (flightPattern) {
            case WAVE:
                targetY = flightAnchorY + (int) Math.round(
                        48 * Math.sin(flightTick * (0.065 + 0.003 * (flightPhase % 3))));
                break;
            case LEVEL:
                targetY = flightAnchorY + (int) Math.round(
                        9 * Math.sin(flightTick * 0.045));
                break;
            case DIVE:
                targetY = flightAnchorY + (int) Math.round(
                        45 * (1 - Math.cos(flightTick * Math.PI * 2 / 140)));
                break;
            case ZIGZAG:
                int zigTick = flightTick % 128;
                if (zigTick < 32) targetY = flightAnchorY + zigTick;
                else if (zigTick < 64) targetY = flightAnchorY + 64 - zigTick;
                else if (zigTick < 96) targetY = flightAnchorY - (zigTick - 64);
                else targetY = flightAnchorY - (128 - zigTick);
                break;
            default:
                patrolVertically(minY, maxY);
                return;
        }
        setPosY(Math.max(minY, Math.min(targetY, maxY - height)));
        jetDirection = posY < previousY ? -1 : (posY > previousY ? 1 : 2);
    }

    /** Advances an enemy left while it patrols vertically. */
    public void advanceLeftAndPatrol(int minY, int maxY) {
        shiftX(-2);
        patrolVertically(minY, maxY);
    }

    /** Patrols vertically without changing horizontal position. */
    public void patrolVertically(int minY, int maxY) {
        if (posY <= minY) verticalPatrolDirection = 1;
        else if (posY + height >= maxY) verticalPatrolDirection = -1;
        jetDirection = verticalPatrolDirection < 0 ? -1 : 1;
        setPosY(posY + (verticalPatrolDirection < 0 ? -speed : speed));
    }

    // Update invulnerability status
    private boolean updateInvulnerability() {
        if (System.currentTimeMillis() - lastHitTime >= INVULNERABILITY_COOLDOWN) {
            return false;
        }
        return true;
    }

}
