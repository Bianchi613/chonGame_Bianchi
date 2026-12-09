package chon.group.game.domain.agent;

import javafx.scene.paint.Color;

/** A projectile fired by an agent. */
public class Bullet {
    private double x;
    private double y;
    private final double velocityX;
    private final double velocityY;
    private final int size = 12;
    private final int damage;
    private final Agent owner;
    private final Color color;

    public Bullet(double x, double y, double velocityX, double velocityY,
                  int damage, Agent owner, Color color) {
        this.x = x;
        this.y = y;
        this.velocityX = velocityX;
        this.velocityY = velocityY;
        this.damage = damage;
        this.owner = owner;
        this.color = color;
    }

    public void update() {
        x += velocityX;
        y += velocityY;
    }

    public void shiftX(double amount) {
        x += amount;
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public int getSize() { return size; }
    public int getDamage() { return damage; }
    public Agent getOwner() { return owner; }
    public Color getColor() { return color; }
}
