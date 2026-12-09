package chon.group;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import chon.group.game.domain.agent.Agent;
import chon.group.game.domain.agent.Agent.FlightPattern;
import chon.group.game.domain.environment.Environment;
import chon.group.game.drawer.EnvironmentDrawer;
import chon.group.game.drawer.JavaFxMediator;
import chon.group.game.audio.SoundManager;
import chon.group.game.score.ScoreBoard;
import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.event.EventHandler;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.StackPane;

/**
 * The {@code Engine} class represents the main entry point of the application
 * and serves as the game engine for "Moon Patrol."
 */
public class Engine extends Application {

    private static final String[] ENEMY_SPRITES = {
            "/images/agents/moonE-4x.png",
            "/images/agents/enemy-scout-white.png",
            "/images/agents/enemy-scout-cyan.png",
            "/images/agents/enemy-gunship-white.png",
            "/images/agents/enemy-gunship-orange.png",
            "/images/agents/enemy-interceptor-white.png",
            "/images/agents/enemy-interceptor-purple.png"
    };
    private static final int[][] WAVE_FLEETS = {
            {0, 1, 0},
            {2, 1, 2, 0},
            {3, 0, 3, 1},
            {5, 2, 5, 0, 2},
            {4, 3, 1, 4, 0},
            {6, 5, 2, 6, 1},
            {3, 4, 5, 6, 0, 2},
            {2, 6, 4, 1, 5, 3, 0},
            {6, 4, 5, 2, 3, 1, 6},
            {4, 6, 3, 5, 2, 1, 0}
    };
    private static final String[] STORY = {
            "NO ANO 2142, A TERRA ENFRENTA UM COLAPSO ENERGÉTICO.",
            "A HUMANIDADE DEPENDE DO TRALPHIUM EXTRAÍDO NA LUA.",
            "A DISPUTA PELAS MINAS DIVIDIU COLÔNIAS E CORPORAÇÕES.",
            "A TROPA LUNAR PROTEGE AS ROTAS DE EXTRAÇÃO.",
            "MAS SINAIS ESTRANHOS VÊM DAS PROFUNDEZAS.",
            "EQUIPAMENTOS SOMEM. TRANSMISSÕES SÃO INTERROMPIDAS.",
            "ALGO ANTIGO ESTÁ DESPERTANDO SOB A SUPERFÍCIE."
    };
    private static final double STORY_LINE_GAP = 54;
    private static final double STORY_SCROLL_SPEED = 58;
    private static final double LOGO_SECONDS = 5;
    private static final double DEMO_SECONDS = 14;
    private static final double RECORDS_SECONDS = 7;

    private boolean isPaused = false;
    private int credits = 0;
    private final ScoreBoard scoreBoard = new ScoreBoard();
    private int highScore = scoreBoard.getHighScore();

    private boolean addCredit() {
        if (credits >= 9) return false;
        credits++;
        return true;
    }

    private boolean spendCredit() {
        if (credits <= 0) return false;
        credits--;
        return true;
    }

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage theStage) {
        try {
            Image startImage = new Image(getClass()
                    .getResource("/images/environment/space-sky-earth.png").toExternalForm());
            SoundManager introSound = new SoundManager();
            introSound.playIntroMusic();
            Canvas canvas = new Canvas(950, 700);
            GraphicsContext gc = canvas.getGraphicsContext2D();
            Scene startScene = new Scene(new StackPane(canvas), 950, 700);
            boolean[] startRequested = {false};
            theStage.setTitle("Moon Patrol");
            theStage.setOnHidden(event -> introSound.close());
            theStage.setScene(startScene);
            theStage.sizeToScene();
            theStage.show();

            long introStart = System.nanoTime();
            List<ScoreBoard.ScoreEntry> records = scoreBoard.getTopRecords(5);
            double storySeconds = 1 + (canvas.getHeight() + STORY_LINE_GAP * STORY.length + 26)
                    / STORY_SCROLL_SPEED;
            double demoStartsAt = storySeconds + LOGO_SECONDS;
            double recordsStartAt = demoStartsAt + DEMO_SECONDS;
            double cycleSeconds = recordsStartAt + (records.isEmpty() ? 0 : RECORDS_SECONDS);
            startScene.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
                String key = event.getCode().toString();
                if (key.equals("C") || key.equals("DIGIT1") || key.equals("NUMPAD1")) {
                    addCredit();
                    event.consume();
                } else if (key.equals("ENTER") || key.equals("SPACE")) {
                    if (spendCredit()) startRequested[0] = true;
                    event.consume();
                }
            });
            startScene.setOnMouseClicked(event -> {
                if (credits == 0) addCredit();
                else if (spendCredit()) startRequested[0] = true;
            });

            new AnimationTimer() {
                private AttractDemo demo;
                private int previousPhase = -1;

                @Override
                public void handle(long now) {
                    if (startRequested[0]) {
                        stop();
                        introSound.stopIntroMusic();
                        introSound.close();
                        startGame(theStage);
                        return;
                    }
                    double elapsed = (now - introStart) / 1_000_000_000.0;
                    double cycleTime = elapsed % cycleSeconds;
                    int phase = cycleTime < storySeconds ? 0
                            : cycleTime < demoStartsAt ? 1
                            : cycleTime < recordsStartAt ? 2 : 3;
                    if (phase == 2) {
                        if (previousPhase != 2) demo = new AttractDemo(gc);
                        demo.draw(now);
                    } else {
                        if (previousPhase == 2) demo = null;
                        drawStarBackground(gc, startImage, canvas.getWidth(), canvas.getHeight());
                        if (phase == 0) drawStory(gc, canvas.getWidth(), canvas.getHeight(), cycleTime);
                        else if (phase == 1) drawLogo(gc, canvas.getWidth(), canvas.getHeight(),
                                cycleTime - storySeconds);
                        else drawRecords(gc, canvas.getWidth(), canvas.getHeight(), records);
                    }
                    drawCoinPrompt(gc, canvas.getWidth(), canvas.getHeight(), elapsed, credits);
                    previousPhase = phase;
                }
            }.start();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void drawStarBackground(GraphicsContext gc, Image background,
                                    double width, double height) {
        gc.clearRect(0, 0, width, height);
        // Crop to a star-only area while preserving the background's aspect ratio.
        double sourceHeight = background.getHeight() * 0.58;
        double sourceWidth = sourceHeight * width / height;
        double sourceX = (background.getWidth() - sourceWidth) / 2;
        gc.drawImage(background, sourceX, 0, sourceWidth, sourceHeight,
                0, 0, width, height);
    }

    private void drawStory(GraphicsContext gc, double width, double height, double elapsed) {
        double firstLineY = height + STORY_LINE_GAP;
        double scroll = Math.max(0, elapsed - 1.0) * STORY_SCROLL_SPEED;
        gc.save();
        gc.setTextAlign(javafx.scene.text.TextAlignment.CENTER);
        gc.beginPath();
        gc.rect(0, 0, width, height - 112);
        gc.clip();
        gc.setFill(javafx.scene.paint.Color.rgb(255, 205, 65));
        gc.setFont(javafx.scene.text.Font.font("Consolas",
                javafx.scene.text.FontWeight.BOLD, 25));
        for (int i = 0; i < STORY.length; i++) {
            double y = firstLineY + i * STORY_LINE_GAP - scroll;
            if (y < -12 || y > height - 112) continue;
            gc.fillText(STORY[i], width / 2, y, width - 60);
        }
        gc.restore();
    }

    private void drawLogo(GraphicsContext gc, double width, double height, double elapsed) {
        gc.save();
        gc.setTextAlign(javafx.scene.text.TextAlignment.CENTER);
        double blink = 0.38 + 0.62 * Math.abs(Math.sin(elapsed * 3.0));
        gc.setGlobalAlpha(blink);
        gc.setFill(javafx.scene.paint.Color.rgb(255, 205, 65));
        gc.setFont(javafx.scene.text.Font.font("Impact", 132));
        gc.setLineWidth(4);
        gc.setStroke(javafx.scene.paint.Color.rgb(15, 55, 115));
        gc.strokeText("MOON PATROL", width / 2, height / 2 + 32, width - 80);
        gc.fillText("MOON PATROL", width / 2, height / 2 + 32, width - 80);
        gc.restore();
    }

    private void drawRecords(GraphicsContext gc, double width, double height,
                             List<ScoreBoard.ScoreEntry> records) {
        gc.save();
        gc.setTextAlign(javafx.scene.text.TextAlignment.CENTER);
        gc.setFill(javafx.scene.paint.Color.rgb(255, 205, 65));
        gc.setFont(javafx.scene.text.Font.font("Arial Black",
                javafx.scene.text.FontWeight.BOLD, 54));
        gc.fillText("RECORDES", width / 2, 145);
        gc.setFill(javafx.scene.paint.Color.rgb(100, 220, 255));
        gc.setFont(javafx.scene.text.Font.font("Consolas",
                javafx.scene.text.FontWeight.BOLD, 22));
        gc.fillText("POSIÇÃO      PILOTO      PONTOS", width / 2, 205);
        gc.setFill(javafx.scene.paint.Color.WHITE);
        gc.setFont(javafx.scene.text.Font.font("Consolas",
                javafx.scene.text.FontWeight.BOLD, 25));
        for (int i = 0; i < records.size(); i++) {
            ScoreBoard.ScoreEntry record = records.get(i);
            String name = record.getName().trim();
            if (name.length() > 16) name = name.substring(0, 16);
            String row = String.format(Locale.ROOT, "%d       %-16s %06d",
                    i + 1, name, record.getPoints());
            gc.fillText(row, width / 2, 275 + i * 62, width - 80);
        }
        gc.restore();
    }

    private void drawCoinPrompt(GraphicsContext gc, double width, double height,
                                double elapsed, int credits) {
        gc.save();
        gc.setTextAlign(javafx.scene.text.TextAlignment.CENTER);
        gc.setGlobalAlpha(0.25 + 0.75 * Math.abs(Math.sin(elapsed * 4.5)));
        gc.setStroke(javafx.scene.paint.Color.BLACK);
        gc.setLineWidth(3);
        gc.setFill(javafx.scene.paint.Color.WHITE);
        gc.setFont(javafx.scene.text.Font.font("Consolas",
                javafx.scene.text.FontWeight.BOLD, 24));
        gc.strokeText(credits > 0 ? "PRESS START" : "INSERT COIN",
                width / 2, height - 89);
        gc.fillText(credits > 0 ? "PRESS START" : "INSERT COIN",
                width / 2, height - 89);
        gc.setGlobalAlpha(1.0);
        gc.setFont(javafx.scene.text.Font.font("Consolas",
                javafx.scene.text.FontWeight.BOLD, 18));
        gc.strokeText("CRÉDITOS: " + credits, width / 2, height - 64);
        gc.fillText("CRÉDITOS: " + credits, width / 2, height - 64);
        gc.restore();
    }

    /** A separate, automatic game scene for the arcade attract cycle. */
    private final class AttractDemo {
        private final Environment environment;
        private final EnvironmentDrawer drawer;
        private final GraphicsContext gc;
        private long previousFrame;
        private long lastShot;
        private double accumulatedTime;
        private int wave = 1;
        private int demoScore;

        private AttractDemo(GraphicsContext gc) {
            this.gc = gc;
            environment = new Environment(0, 0, 950, 700,
                    "/images/environment/space-sky-earth.png");
            environment.setGroundImage("/images/environment/lunar-ground-cutout.png");
            environment.setProtagonist(new Agent(150, 315, 60, 80, 3, 100,
                    "/images/agents/moon-4x.png", false));
            drawer = new JavaFxMediator(environment, gc);
            spawnWave(environment, wave);
        }

        private void draw(long now) {
            if (previousFrame != 0) {
                accumulatedTime += Math.min((now - previousFrame) / 1_000_000_000.0, 0.05);
            }
            previousFrame = now;
            while (accumulatedTime >= 1.0 / 60.0) {
                update();
                accumulatedTime -= 1.0 / 60.0;
            }
            drawer.clearEnvironment();
            drawer.drawBackground();
            drawer.drawAgents();
            drawer.drawBullets();
            drawer.drawExplosions();
            gc.save();
            gc.setFill(javafx.scene.paint.Color.WHITE);
            gc.setFont(javafx.scene.text.Font.font("Consolas",
                    javafx.scene.text.FontWeight.BOLD, 18));
            gc.fillText(String.format(Locale.ROOT, "1UP %06d", demoScore), 24, 32);
            gc.fillText(String.format(Locale.ROOT, "RECORDE %06d", highScore), 720, 32);
            gc.setTextAlign(javafx.scene.text.TextAlignment.CENTER);
            gc.setFill(javafx.scene.paint.Color.rgb(255, 205, 65));
            gc.setFont(javafx.scene.text.Font.font("Consolas",
                    javafx.scene.text.FontWeight.BOLD, 28));
            gc.fillText("DEMO", 475, 40);
            gc.restore();
        }

        private void update() {
            environment.scrollWorld(1);
            Agent hero = environment.getProtagonist();
            Agent target = null;
            for (Agent enemy : environment.getAgents()) {
                enemy.advanceEnemy(135, environment.getHeight() - 20);
                if (enemy.getPosX() > hero.getPosX() + hero.getWidth()
                        && enemy.getPosX() < environment.getWidth()
                        && (target == null || enemy.getPosX() < target.getPosX())) {
                    target = enemy;
                }
                long currentMillis = System.currentTimeMillis();
                if (enemy.getPosX() < environment.getWidth()
                        && enemy.getPosX() + enemy.getWidth() > 0
                        && enemy.canShoot(currentMillis, 1700)) {
                    environment.shootAt(enemy, hero,
                            javafx.scene.paint.Color.CRIMSON, 3);
                }
            }
            if (target != null) {
                int targetY = target.getPosY() + target.getHeight() / 2 - hero.getHeight() / 2;
                if (hero.getPosY() > targetY + 3)
                    hero.move(java.util.Collections.singletonList("UP"));
                else if (hero.getPosY() < targetY - 3)
                    hero.move(java.util.Collections.singletonList("DOWN"));
                else hero.move(java.util.Collections.emptyList());
            } else hero.move(java.util.Collections.emptyList());
            long currentMillis = System.currentTimeMillis();
            if (currentMillis - lastShot >= 240) {
                environment.protagonistShoot();
                lastShot = currentMillis;
            }
            environment.updateBullets();
            environment.detectBulletCollisions();
            for (Agent defeated : environment.removeDeadAgents()) {
                demoScore += defeated.getScoreValue();
            }
            if (hero.getHealth() <= 0) hero.setHealth(hero.getFullHealth());
            if (environment.getAgents().isEmpty()) {
                wave = wave % 3 + 1;
                spawnWave(environment, wave);
            }
        }
    }

    public void startGame(Stage theStage) {
        try {
            // Inicializa o ambiente do jogo e os agentes
            Environment environment = new Environment(0, 0, 1280, 780,
                    "/images/environment/space-sky-earth.png");
            environment.setGroundImage("/images/environment/lunar-ground-cutout.png");
            SoundManager sound = new SoundManager();
            theStage.setOnHidden(event -> sound.close());
            Agent chonBota = new Agent(400, 390, 60, 80, 3, 100, "/images/agents/moon-4x.png", false);
            environment.setProtagonist(chonBota);
            int[] currentWave = {1};
            boolean[] bossPhase = {false};
            final int totalWaves = 10;
            spawnWave(environment, currentWave[0]);
            sound.playWave();
            environment.setPauseImage("/images/environment/pause.png");

            // Configura o canvas gráfico
            Canvas canvas = new Canvas(environment.getWidth(), environment.getHeight());
            GraphicsContext gc = canvas.getGraphicsContext2D();
            EnvironmentDrawer mediator = new JavaFxMediator(environment, gc);

            // Configura a cena do jogo
            StackPane root = new StackPane();
            Scene scene = new Scene(root, environment.getWidth(), environment.getHeight());
            theStage.setScene(scene);
            theStage.sizeToScene();
            root.getChildren().add(canvas);

            // Configura os controles do teclado
            ArrayList<String> input = new ArrayList<>();
            long[] lastPlayerShot = {0};
            long[] previousFrame = {0};
            double[] scrollRemainder = {0};
            String[] gameMessage = {null};
            long[] returnToIntroAt = {0};
            long[] respawnAt = {0};
            int[] lives = {3};
            int[] score = {0};
            boolean[] enteringName = {false};
            boolean[] recordSaved = {false};
            boolean[] saveError = {false};
            StringBuilder playerName = new StringBuilder();
            Runnable continueGame = () -> {
                if (!"GAME OVER".equals(gameMessage[0]) || !spendCredit()) return;
                lives[0] = 3;
                Agent hero = environment.getProtagonist();
                hero.setPosX(180);
                hero.setPosY(360);
                hero.setHealth(hero.getFullHealth());
                hero.protectFor(2200);
                environment.getBullets().clear();
                respawnAt[0] = 0;
                gameMessage[0] = null;
                returnToIntroAt[0] = 0;
                isPaused = false;
                input.clear();
                sound.playWave();
            };
            scene.addEventFilter(KeyEvent.KEY_PRESSED, new EventHandler<KeyEvent>() {
                public void handle(KeyEvent e) {
                    String code = e.getCode().toString();
                    if (enteringName[0]) {
                        if (!recordSaved[0] && code.equals("BACK_SPACE")
                                && playerName.length() > 0) {
                            playerName.deleteCharAt(playerName.length() - 1);
                        } else if (!recordSaved[0] && code.equals("ENTER")
                                && !playerName.toString().trim().isEmpty()) {
                            try {
                                scoreBoard.saveVictory(playerName.toString(), score[0]);
                                highScore = Math.max(highScore, scoreBoard.getHighScore());
                                recordSaved[0] = true;
                                saveError[0] = false;
                                returnToIntroAt[0] = System.nanoTime() + 3_000_000_000L;
                            } catch (IOException error) {
                                saveError[0] = true;
                            }
                        }
                        e.consume();
                        return;
                    }
                    if ("GAME OVER".equals(gameMessage[0])) {
                        if (code.equals("C") || code.equals("DIGIT1") || code.equals("NUMPAD1")) {
                            addCredit();
                        } else if (code.equals("ENTER") || code.equals("SPACE")) {
                            continueGame.run();
                        }
                        e.consume();
                        return;
                    }
                    if (code.equals("P")) {
                        if (gameMessage[0] == null) isPaused = !isPaused;
                    }

                    if (!isPaused && !input.contains(code)) {
                        input.add(code);
                    }
                }
            });

            scene.setOnKeyTyped(event -> {
                if (!enteringName[0] || recordSaved[0]) return;
                String typed = event.getCharacter();
                for (int i = 0; i < typed.length() && playerName.length() < 16; i++) {
                    char letter = typed.charAt(i);
                    if (Character.isLetterOrDigit(letter) || letter == ' ') {
                        playerName.append(String.valueOf(letter).toUpperCase(Locale.ROOT));
                        saveError[0] = false;
                    }
                }
                event.consume();
            });

            scene.setOnKeyReleased(new EventHandler<KeyEvent>() {
                public void handle(KeyEvent e) {
                    String code = e.getCode().toString();
                    input.remove(code);
                }
            });

            // Começa o loop do jogo
            new AnimationTimer() {
                @Override
                public void handle(long arg0) {
                    if (returnToIntroAt[0] != 0 && arg0 >= returnToIntroAt[0]) {
                        stop();
                        sound.close();
                        isPaused = false;
                        Engine.this.start(theStage);
                        return;
                    }
                    mediator.clearEnvironment();
                    if (previousFrame[0] == 0) previousFrame[0] = arg0;
                    double elapsedSeconds = Math.min((arg0 - previousFrame[0]) / 1_000_000_000.0, 0.05);
                    previousFrame[0] = arg0;
                    if (isPaused) {
                        mediator.drawBackground();
                        mediator.drawAgents();
                        mediator.drawBullets();
                        mediator.drawExplosions();
                        mediator.drawHud(lives[0], score[0], highScore);
                        mediator.drawPauseScreen();
                    } else {
                        if (gameMessage[0] == null) {
                            if (respawnAt[0] != 0 && arg0 >= respawnAt[0]) {
                                Agent hero = environment.getProtagonist();
                                hero.setPosX(180);
                                hero.setPosY(360);
                                hero.setHealth(hero.getFullHealth());
                                hero.protectFor(2200);
                                respawnAt[0] = 0;
                            }
                            if (respawnAt[0] == 0 && input.contains("Z")) {
                                long shotTime = System.currentTimeMillis();
                                if (shotTime - lastPlayerShot[0] >= 220) {
                                    environment.protagonistShoot();
                                    sound.playPlayerShot();
                                    lastPlayerShot[0] = shotTime;
                                }
                            }
                            if (respawnAt[0] == 0) environment.getProtagonist().move(input);
                            environment.checkBorders();

                            // The lunar ground scrolls independently from the moving ships.
                            scrollRemainder[0] += 60 * elapsedSeconds;
                            int scrollPixels = (int) scrollRemainder[0];
                            scrollRemainder[0] -= scrollPixels;
                            environment.scrollWorld(scrollPixels);
                            long now = System.currentTimeMillis();
                            for (Agent enemy : environment.getAgents()) {
                                boolean boss = enemy.isBoss();
                                if (boss && enemy.getPosX() <= environment.getWidth() - 500) {
                                    enemy.patrolVertically(150, environment.getHeight() - 70);
                                } else {
                                    enemy.advanceEnemy(150, environment.getHeight() - 70);
                                }
                                long fireCooldown = boss ? 1100 : 1800;
                                int damage = boss ? 5 : 3;
                                if (enemy.getPosX() < environment.getWidth()
                                        && enemy.getPosX() + enemy.getWidth() > 0
                                        && enemy.canShoot(now, fireCooldown)) {
                                    environment.shootAt(enemy, environment.getProtagonist(),
                                            boss ? javafx.scene.paint.Color.ORANGE
                                                    : javafx.scene.paint.Color.CRIMSON,
                                            damage);
                                    sound.playEnemyShot();
                                }
                            }
                            boolean shipContact = environment.detectCollision();
                            environment.updateBullets();
                            if (environment.detectBulletCollisions()) sound.playImpact();
                            for (Agent defeated : environment.removeDeadAgents()) {
                                score[0] += defeated.getScoreValue();
                                highScore = Math.max(highScore, score[0]);
                                sound.playExplosion();
                            }

                            if (respawnAt[0] == 0 && (shipContact
                                    || environment.getProtagonist().getHealth() <= 0)) {
                                lives[0]--;
                                environment.explodeProtagonist();
                                environment.getProtagonist().setHealth(0);
                                sound.playExplosion();
                                if (lives[0] == 0) {
                                    gameMessage[0] = "GAME OVER";
                                    returnToIntroAt[0] = arg0 + 10_000_000_000L;
                                    sound.playDefeat();
                                } else {
                                    respawnAt[0] = arg0 + 1_200_000_000L;
                                }
                            } else if (respawnAt[0] == 0 && environment.getAgents().isEmpty()) {
                                if (bossPhase[0]) {
                                    gameMessage[0] = "VITÓRIA!";
                                    enteringName[0] = true;
                                    sound.playVictory();
                                } else if (currentWave[0] < totalWaves) {
                                    currentWave[0]++;
                                    spawnWave(environment, currentWave[0]);
                                    sound.playWave();
                                } else {
                                    bossPhase[0] = true;
                                    spawnBoss(environment);
                                    sound.playWave();
                                }
                            }
                        }
                        mediator.drawBackground();
                        mediator.drawAgents();
                        mediator.drawBullets();
                        mediator.drawExplosions();
                        mediator.drawHud(lives[0], score[0], highScore);
                        if (enteringName[0]) {
                            mediator.drawVictoryEntry(playerName.toString(), score[0],
                                    scoreBoard.getHighScore(), scoreBoard.getHighScoreName(),
                                    recordSaved[0], saveError[0]);
                        } else if (gameMessage[0] != null) {
                            int countdown = (int) Math.max(0,
                                    Math.ceil((returnToIntroAt[0] - arg0) / 1_000_000_000.0) - 1);
                            mediator.drawGameMessage(gameMessage[0], credits, countdown);
                        }
                    }
                }
            }.start();
            theStage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /** Each phase has a distinct mix of normal enemies and flight paths. */
    private void spawnWave(Environment environment, int wave) {
        int[] fleet = WAVE_FLEETS[wave - 1];
        int[] lanes = {205, 315, 425, 535, 635, 255, 575};
        for (int i = 0; i < fleet.length; i++) {
            int type = fleet[i];
            boolean scout = type == 1 || type == 2;
            boolean gunship = type == 3 || type == 4;
            boolean interceptor = type == 5 || type == 6;
            int width = scout ? 100 : (gunship ? 118 : (interceptor ? 108 : 80));
            int height = scout ? 58 : (gunship ? 76 : (interceptor ? 70 : 60));
            int health = (scout ? 22 : (gunship ? 54 : (interceptor ? 34 : 30)))
                    + (wave - 1) * 2;
            Agent enemy = new Agent(environment.getWidth() - 80,
                    lanes[i] + (wave % 3 - 1) * 12,
                    height, width, 1, health, ENEMY_SPRITES[type], true);
            int spawnX = environment.getWidth() + 90 + i * 230;
            enemy.shiftX(spawnX - enemy.getPosX());
            FlightPattern pattern;
            if (scout) pattern = wave % 2 == 0 ? FlightPattern.WAVE : FlightPattern.ZIGZAG;
            else if (gunship) pattern = wave % 3 == 0 ? FlightPattern.DIVE : FlightPattern.LEVEL;
            else if (interceptor) pattern = wave % 2 == 0 ? FlightPattern.DIVE : FlightPattern.ZIGZAG;
            else pattern = wave % 3 == 0 ? FlightPattern.LEVEL : FlightPattern.PATROL;
            enemy.setFlight(pattern, 3, i * 0.75 + wave * 0.35);
            enemy.setScoreValue((scout ? 150 : (gunship ? 300 : (interceptor ? 200 : 100)))
                    + (wave - 1) * 20);
            enemy.setNextShotTime(System.currentTimeMillis() + 500 + i * 320);
            environment.getAgents().add(enemy);
        }
    }

    /** Spawns a larger, tougher final enemy after the ten regular phases. */
    private void spawnBoss(Environment environment) {
        Agent boss = new Agent(environment.getWidth() - 80, 300,
                240, 480, 1, 500, "/images/agents/moonBoss.png", true);
        boss.shiftX(environment.getWidth() + 80 - boss.getPosX());
        boss.setBoss(true);
        boss.setScoreValue(5000);
        boss.setNextShotTime(System.currentTimeMillis() + 1500);
        environment.getAgents().add(boss);
    }
}
