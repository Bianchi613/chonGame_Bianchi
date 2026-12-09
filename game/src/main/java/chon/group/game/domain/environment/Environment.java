package chon.group.game.domain.environment;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import chon.group.game.domain.agent.Agent;
import chon.group.game.domain.agent.Bullet;
import chon.group.game.domain.effect.Explosion;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

/**
 * Represents the game environment, including properties such as dimensions,
 * position,
 * background image, agents, and the protagonist.
 * The environment also controls rendering, restricts the environment area,
 * prints an agent's coordinates, and detects collisions between the protagonist
 * and agents.
 */
public class Environment {

    /** The X (horizontal) position of the environment. */
    private int posX;

    /** The Y (vertical) position of the environment. */
    private int posY;

    /** The width of the environment. */
    private int width;

    /** The height of the environment. */
    private int height;

    /** The background image of the environment. */
    private Image image;
    private Image groundImage;

    /** The background image of the pause. */
    private Image pauseImage;

    /** The protagonist instance. */
    private Agent protagonist;

    /** List of agents present in the environment. */
    private List<Agent> agents = new ArrayList<Agent>();
    private List<Bullet> bullets = new ArrayList<Bullet>();
    private List<Explosion> explosions = new ArrayList<Explosion>();
    private double backgroundOffset = 0;

    /**
     * Default constructor to create an empty environment.
     */
    public Environment() {
    }

    /**
     * Constructor to initialize the environment with dimensions, position, and a
     * background image.
     *
     * @param posX      the initial X (horizontal) position of the environment
     * @param posY      the initial Y (vertical) position of the environment
     * @param width     the width of the environment
     * @param height    the height of the environment
     * @param pathImage the path to the background image
     */
    public Environment(int posX, int posY, int width, int height, String pathImage) {
        this.posX = posX;
        this.posY = posY;
        this.height = height;
        this.width = width;
        this.setImage(pathImage);
        this.agents = new ArrayList<Agent>();
    }

    /**
     * Constructor to initialize the environment with dimensions, position, a
     * background image, and a list of agents.
     *
     * @param posX      the initial X (horizontal) position of the environment
     * @param posY      the initial Y (vertical) position of the environment
     * @param width     the width of the environment
     * @param height    the height of the environment
     * @param pathImage the path to the background image
     * @param agents    the list of agents in the environment
     */
    public Environment(int posX, int posY, int width, int height, String pathImage, ArrayList<Agent> agents) {
        this.posX = posX;
        this.posY = posY;
        this.height = height;
        this.width = width;
        this.setImage(pathImage);
        this.setAgents(agents);
    }

    /**
     * Gets the X (horizontal) position of the environment.
     *
     * @return the X position of the environment
     */
    public int getPosX() {
        return posX;
    }

    /**
     * Sets the X (horizontal) position of the environment.
     *
     * @param posX the new X position of the environment
     */
    public void setPosX(int posX) {
        this.posX = posX;
    }

    /**
     * Gets the Y (vertical) position of the environment.
     *
     * @return the Y position of the environment
     */
    public int getPosY() {
        return posY;
    }

    /**
     * Sets the Y (vertical) position of the environment.
     *
     * @param posY the new Y position of the environment
     */
    public void setPosY(int posY) {
        this.posY = posY;
    }

    /**
     * Gets the width of the environment.
     *
     * @return the width of the environment
     */
    public int getWidth() {
        return width;
    }

    /**
     * Sets the width of the environment.
     *
     * @param width the new width of the environment
     */
    public void setWidth(int width) {
        this.width = width;
    }

    /**
     * Gets the height of the environment.
     *
     * @return the height of the environment
     */
    public int getHeight() {
        return height;
    }

    /**
     * Sets the height of the environment.
     *
     * @param height the new height of the environment
     */
    public void setHeight(int height) {
        this.height = height;
    }

    /**
     * Gets the background image of the environment.
     *
     * @return the background image of the environment
     */
    public Image getImage() {
        return image;
    }

    /**
     * Sets the background image of the environment.
     *
     * @param pathImage the path to the new background image
     */
    public void setImage(String pathImage) {
        this.image = new Image(getClass().getResource(pathImage).toExternalForm());
    }

    public Image getGroundImage() {
        return groundImage;
    }

    public void setGroundImage(String pathImage) {
        this.groundImage = new Image(getClass().getResource(pathImage).toExternalForm());
    }

    public Image getPauseImage() {
        return pauseImage;
    }

    public void setPauseImage(String pathImage) {
        this.pauseImage = new Image(getClass().getResource(pathImage).toExternalForm());
    }

    /**
     * Gets the protagonist of the environment.
     *
     * @return the protagonist of the environment
     */
    public Agent getProtagonist() {
        return protagonist;
    }

    /**
     * Sets the protagonist of the environment.
     *
     * @param protagonist the new protagonist of the environment
     */
    public void setProtagonist(Agent protagonist) {
        this.protagonist = protagonist;
    }

    /**
     * Gets the list of agents present in the environment.
     *
     * @return the list of agents
     */
    public List<Agent> getAgents() {
        return agents;
    }

    public List<Bullet> getBullets() {
        return bullets;
    }

    public List<Explosion> getExplosions() {
        return explosions;
    }

    public void explodeProtagonist() {
        if (protagonist == null) return;
        explosions.add(new Explosion(protagonist.getPosX() + protagonist.getWidth() / 2.0,
                protagonist.getPosY() + protagonist.getHeight() / 2.0,
                Math.max(protagonist.getWidth(), protagonist.getHeight()) * 1.4));
    }

    /** Scrolls only the lunar ground; ships move under their own control. */
    public void scrollWorld(int pixels) {
        if (width <= 0) return;
        backgroundOffset += pixels;
    }

    public double getBackgroundOffset() {
        return backgroundOffset;
    }

    /** The protagonist fires horizontally in the direction she is facing. */
    public void protagonistShoot() {
        if (protagonist == null || protagonist.getHealth() <= 0) return;
        double direction = protagonist.isFlipped() ? -1 : 1;
        double startX = protagonist.getPosX() + (direction > 0 ? protagonist.getWidth() : 0);
        double startY = protagonist.getPosY() + protagonist.getHeight() / 2.0;
        bullets.add(new Bullet(startX, startY, direction * 8, 0, 25, protagonist, Color.LIMEGREEN));
    }

    /** An agent fires a projectile aimed at another agent. */
    public void shootAt(Agent shooter, Agent target, Color color, int damage) {
        if (shooter == null || target == null || shooter.getHealth() <= 0 || target.getHealth() <= 0) return;
        double startX = shooter.getPosX() + shooter.getWidth() / 2.0;
        double startY = shooter.getPosY() + shooter.getHeight() / 2.0;
        double targetX = target.getPosX() + target.getWidth() / 2.0;
        double targetY = target.getPosY() + target.getHeight() / 2.0;
        double deltaX = targetX - startX;
        double deltaY = targetY - startY;
        double distance = Math.sqrt(deltaX * deltaX + deltaY * deltaY);
        if (distance == 0) return;
        double speed = shooter.isBoss() ? 5.0 : 4.5;
        bullets.add(new Bullet(startX, startY, deltaX / distance * speed,
                deltaY / distance * speed, damage, shooter, color));
    }

    public void updateBullets() {
        for (Bullet bullet : bullets) bullet.update();
        bullets.removeIf(bullet -> bullet.getX() < -20 || bullet.getX() > width + 20
                || bullet.getY() < -20 || bullet.getY() > height + 20);
    }

    /** Applies projectile damage and removes bullets that hit a target. */
    public boolean detectBulletCollisions() {
        List<Bullet> hitBullets = new ArrayList<>();
        boolean damageApplied = false;
        for (Bullet bullet : bullets) {
            if (bullet.getOwner() == protagonist) {
                for (Agent enemy : agents) {
                    if (enemy.getHealth() > 0 && intersects(bullet, enemy)) {
                        damageApplied |= enemy.takeDamage(bullet.getDamage());
                        hitBullets.add(bullet);
                        break;
                    }
                }
            } else if (protagonist != null && protagonist.getHealth() > 0
                    && intersects(bullet, protagonist)) {
                damageApplied |= protagonist.takeDamage(bullet.getDamage());
                hitBullets.add(bullet);
            }
        }
        bullets.removeAll(hitBullets);
        return damageApplied;
    }

    public List<Agent> removeDeadAgents() {
        List<Agent> defeated = new ArrayList<>();
        Iterator<Agent> iterator = agents.iterator();
        while (iterator.hasNext()) {
            Agent agent = iterator.next();
            if (agent.getHealth() <= 0) {
                explosions.add(new Explosion(agent.getPosX() + agent.getWidth() / 2.0,
                        agent.getPosY() + agent.getHeight() / 2.0,
                        Math.max(agent.getWidth(), agent.getHeight())));
                iterator.remove();
                defeated.add(agent);
            } else if (!agent.isBoss() && agent.getPosX() + agent.getWidth() < 0) {
                iterator.remove();
            }
        }
        explosions.removeIf(Explosion::isExpired);
        return defeated;
    }

    private boolean intersects(Bullet bullet, Agent agent) {
        return bullet.getX() < agent.getPosX() + agent.getWidth()
                && bullet.getX() + bullet.getSize() > agent.getPosX()
                && bullet.getY() < agent.getPosY() + agent.getHeight()
                && bullet.getY() + bullet.getSize() > agent.getPosY();
    }

    /**
     * Sets the list of agents present in the environment.
     *
     * @param agents the new list of agents
     */
    public void setAgents(ArrayList<Agent> agents) {
        this.agents = agents;
    }

    /**
     * Checks if the protagonist is within the environment's boundaries and adjusts
     * its position if necessary.
     */
    public void checkBorders() {
        if (this.protagonist.getPosX() < 0) {
            this.protagonist.setPosX(0);
        } else if ((this.protagonist.getPosX() + this.protagonist.getWidth()) > this.width) {
            this.protagonist.setPosX(this.width - protagonist.getWidth());
        } else if (this.protagonist.getPosY() < 0) {
            this.protagonist.setPosY(0);
        } else if ((this.protagonist.getPosY() + this.protagonist.getHeight()) > this.height) {
            this.protagonist.setPosY(this.height - this.protagonist.getHeight());
        }
    }

    /**
     * Detects collisions between the protagonist and other agents in the
     * environment.
     */
    public boolean detectCollision() {
        if (protagonist == null || protagonist.getHealth() <= 0 || protagonist.isProtected()) {
            return false;
        }
        for (Agent agent : this.agents) {
            if (agent.getHealth() > 0 && intersect(this.protagonist, agent)) return true;
        }
        return false;
    }

    /**
     * Checks if two agents collide with each other based on their positions and
     * dimensions.
     *
     * This method uses the coordinates and dimensions of both agents to determine
     * if their areas overlap. The collision is calculated by comparing the edges
     * of the image represented by each agent.
     *
     * @param a the first agent
     * @param b the second agent
     * @return true if the agents collide, otherwise false
     */

    private boolean intersect(Agent a, Agent b) {
        // Returns true if there is a collision between two agents
        return a.getPosX() < b.getPosX() + b.getWidth() &&
                a.getPosX() + a.getWidth() > b.getPosX() &&
                a.getPosY() < b.getPosY() + b.getHeight() &&
                a.getPosY() + a.getHeight() > b.getPosY();
    }

}
