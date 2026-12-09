package chon.group.game.domain.effect;

/** Short-lived visual effect created when an enemy is destroyed. */
public class Explosion {
    private final double x;
    private final double y;
    private final double size;
    private final long startedAt;
    private static final long DURATION_MILLIS = 650;

    public Explosion(double x, double y, double size) {
        this.x = x;
        this.y = y;
        this.size = size;
        this.startedAt = System.currentTimeMillis();
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public double getSize() { return size; }

    public double getProgress() {
        return Math.min(1.0, (double) (System.currentTimeMillis() - startedAt) / DURATION_MILLIS);
    }

    public boolean isExpired() {
        return System.currentTimeMillis() - startedAt >= DURATION_MILLIS;
    }
}
