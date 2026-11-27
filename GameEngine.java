import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;import javafx.scene.Scene;
import javafx.scene.input.KeyCode;import javafx.scene.layout.*;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import javafx.scene.image.Image;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

public class GameEngine extends Application {
    private final Pane gameRoot = new Pane();
    private final StackPane mainRoot = new StackPane();
    private static final int GAME_WIDTH = 960, GAME_HEIGHT = 480;
    private static final int VIEWPORT_WIDTH = 480, VIEWPORT_HEIGHT = 480;
    private long lastSpawnTime = 0;
    private Label scoreLabel;
    private Label spikesLabel;
    private Label applesLabel;

    private List<Terrain> terrains = new ArrayList<>();
    private List<Block> blocks = new ArrayList<>();
    private List<Apple> apples = new ArrayList<>();
    private List<Spike> spikes = new ArrayList<>();

    private Player player;

    private boolean isWPressed = false;
    private boolean isAPressed = false;
    private boolean isDPressed = false;
    private boolean isSpacePressed = false;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {

        Image bgImage = new Image(new File("assets/Background(960x480x1).png").toURI().toString());
        BackgroundSize bgSize = new BackgroundSize(GAME_WIDTH, GAME_HEIGHT, false, false, false, false);
        BackgroundImage backgroundImage = new BackgroundImage(bgImage,
                BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT,
                BackgroundPosition.DEFAULT, bgSize);

        if (!mainRoot.getChildren().contains(gameRoot)) {
            mainRoot.getChildren().add(gameRoot);
            StackPane.setAlignment(gameRoot, Pos.TOP_LEFT);
        }
        reset();

        mainRoot.setBackground(new Background(backgroundImage));

        Scene scene = new Scene(mainRoot, VIEWPORT_WIDTH, VIEWPORT_HEIGHT);

        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.W || e.getCode() == KeyCode.UP) isWPressed = true;
            if (e.getCode() == KeyCode.A || e.getCode() == KeyCode.LEFT) isAPressed = true;
            if (e.getCode() == KeyCode.D || e.getCode() == KeyCode.RIGHT) isDPressed = true;
            if (e.getCode() == KeyCode.SPACE) isSpacePressed = true;
        });

        scene.setOnKeyReleased(e -> {
            if (e.getCode() == KeyCode.W || e.getCode() == KeyCode.UP) isWPressed = false;
            if (e.getCode() == KeyCode.A || e.getCode() == KeyCode.LEFT) isAPressed = false;
            if (e.getCode() == KeyCode.D || e.getCode() == KeyCode.RIGHT) isDPressed = false;
            if (e.getCode() == KeyCode.SPACE) isSpacePressed = false;
        });

        stage.setTitle("BBM104 Assignment 3 Platform Game");
        stage.setScene(scene);
        stage.show();
        gameRoot.requestFocus();

        new GameLoop().start();

    }

    private void reset() {
        gameRoot.getChildren().clear();

        gameRoot.setMinWidth(GAME_WIDTH);

        gameRoot.setTranslateX(0);
        gameRoot.setTranslateY(0);

        if (scoreLabel == null) {
            scoreLabel = new Label("Score: 0");
            scoreLabel.setStyle("-fx-font-size: 20px; -fx-text-fill: white; -fx-font-weight: bold;");
            StackPane.setAlignment(scoreLabel, Pos.BOTTOM_LEFT);
            StackPane.setMargin(scoreLabel, new Insets(0, 0, 5, 10));
            mainRoot.getChildren().add(scoreLabel);

            spikesLabel = new Label("Spikes: 0");
            spikesLabel.setStyle("-fx-font-size: 20px; -fx-text-fill: white; -fx-font-weight: bold;");
            StackPane.setAlignment(spikesLabel, Pos.BOTTOM_RIGHT);
            StackPane.setMargin(spikesLabel, new Insets(0, 10, 5, 0));
            mainRoot.getChildren().add(spikesLabel);

            applesLabel = new Label("Apples: 0");
            applesLabel.setStyle("-fx-font-size: 20px; -fx-text-fill: white; -fx-font-weight: bold;");
            StackPane.setAlignment(applesLabel, Pos.BOTTOM_CENTER);
            StackPane.setMargin(applesLabel, new Insets(0, 0, 5, 0));
            mainRoot.getChildren().add(applesLabel);
        } else {
            scoreLabel.setText("Score: 0");
            spikesLabel.setText("Spikes: 0");
            applesLabel.setText("Apples: 0");
        }

        scoreLabel.toFront();
        spikesLabel.toFront();
        applesLabel.toFront();

        isWPressed = false;
        isAPressed = false;
        isDPressed = false;
        isSpacePressed = false;

        terrains.clear();
        blocks.clear();
        apples.clear();
        spikes.clear();

        try {
            File file = new File("level.txt");
            Scanner scanner = new Scanner(file);
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if (line.isEmpty()) continue;

                String[] p = line.split(",");
                if (p.length < 3) continue;

                String type = p[0];
                double x = Double.parseDouble(p[1]);
                double y = Double.parseDouble(p[2]);

                if (type.equals("Terrain")) {
                    Terrain t = new Terrain();
                    t.setLayoutX(x);
                    t.setLayoutY(y);
                    gameRoot.getChildren().add(t);
                    terrains.add(t);
                } else if (type.equals("Block")) {
                    Block b = new Block();
                    b.setLayoutX(x);
                    b.setLayoutY(y);
                    gameRoot.getChildren().add(b);
                    blocks.add(b);
                } else if (type.equals("Apple")) {
                    Apple a = new Apple();
                    a.setLayoutX(x);
                    a.setLayoutY(y);
                    gameRoot.getChildren().add(a);
                    apples.add(a);
                } else if (type.equals("Spike")) {
                    Spike s = new Spike();
                    s.setLayoutX(x);
                    s.setLayoutY(y);
                    gameRoot.getChildren().add(s);
                    spikes.add(s);
                } else if (type.equalsIgnoreCase("Player")) {
                    player = new Player();
                    player.setLayoutX(x);
                    player.setLayoutY(y);
                    gameRoot.getChildren().add(player);
                }
            }
            scanner.close();

        } catch (Exception e) {
            System.out.println("Error reading level.txt file: " + e.getMessage());
        }
        if (player != null) {
            player.toFront();
        }
        scoreLabel.toFront();
        applesLabel.toFront();
        spikesLabel.toFront();

        Image bgImage = new Image(new File("assets/Background(960x480x1).png").toURI().toString());
        BackgroundSize bgSize = new BackgroundSize(GAME_WIDTH, GAME_HEIGHT, false, false, false, false);
        BackgroundImage backgroundImage = new BackgroundImage(bgImage,
                BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT,
                BackgroundPosition.DEFAULT, bgSize);
        gameRoot.setBackground(new Background(backgroundImage));
    }

private boolean isInvalid(GameObject obj) {
    if (obj.getLayoutX() < 0 ||
            obj.getLayoutX() + obj.getObjectWidth() > GameEngine.GAME_WIDTH ||
            obj.getLayoutY() < 0 ||
            obj.getLayoutY() + obj.getObjectHeight() > GameEngine.GAME_HEIGHT) {
        return true;
    }
    double tolerance = 0.1;

    for (Terrain t : terrains) {
        if (obj != t && obj.getBoundsInParent().intersects(
                t.getLayoutX() + tolerance, t.getLayoutY() + tolerance,
                t.getObjectWidth() - 2 * tolerance, t.getObjectHeight() - 2 * tolerance)) {
            return true;
        }
    }
    for (Block b : blocks) {
        if (obj != b && obj.getBoundsInParent().intersects(
                b.getLayoutX() + tolerance, b.getLayoutY() + tolerance,
                b.getObjectWidth() - 2 * tolerance, b.getObjectHeight() - 2 * tolerance)) {
            return true;
        }
    }

    return false;
}

    private void spawn() {
        Random random = new Random();

        List<GameObject> platforms = new ArrayList<>();
        platforms.addAll(terrains);
        platforms.addAll(blocks);

        if (!platforms.isEmpty()) {
            GameObject targetPlatform = platforms.get(random.nextInt(platforms.size()));

            Spike newSpike = new Spike();
            double randomX = targetPlatform.getLayoutX() +
                    random.nextDouble() * (targetPlatform.getObjectWidth() - newSpike.getObjectWidth());
            double spikeY = targetPlatform.getLayoutY() - newSpike.getObjectHeight();

            newSpike.setLayoutX(randomX);
            newSpike.setLayoutY(spikeY);

            if (!isInvalid(newSpike)) {
                gameRoot.getChildren().add(newSpike);
                spikes.add(newSpike);
            }
        }

        for (int i = 0; i < 2; i++) {
            Apple newApple = new Apple();
            double randomX = random.nextDouble() * (GAME_WIDTH - newApple.getObjectWidth());
            double randomY = random.nextDouble() * (GAME_HEIGHT - newApple.getObjectHeight());

            newApple.setLayoutX(randomX);
            newApple.setLayoutY(randomY);

            if (!isInvalid(newApple)) {
                gameRoot.getChildren().add(newApple);
                apples.add(newApple);
            }
        }
    }

    private void update() {

        for (Node node : gameRoot.getChildren()) {
            if (node instanceof GameObject) {
                ((GameObject) node).update();
            }
        }
        if (player == null) return;
        double oldX = player.getLayoutX();
        if (isAPressed) {
            player.setScaleX(-1); // Sola bak
            player.setLayoutX(player.getLayoutX() - 1);
        } else if (isDPressed) {
            player.setScaleX(1); // Sağa bak
            player.setLayoutX(player.getLayoutX() + 1);
        }
        if (isInvalid(player)) player.setLayoutX(oldX);

        double oldY = player.getLayoutY();
        player.setYVelocity(player.getYVelocity() + 0.1);
        player.setLayoutY(player.getLayoutY() + player.getYVelocity());

        if (isInvalid(player)) {
            player.setLayoutY(oldY);
            if (player.getYVelocity() > 0) player.setCanJump(true);
            player.setYVelocity(0);
        } else {
            player.setCanJump(false);
        }

        if (isWPressed && player.isCanJump()) {
            player.setYVelocity(-3.5);
            player.setCanJump(false);
        }

        // 3. DİKEN ÇARPIŞMASI (Game Over)
        for (Spike s : new ArrayList<>(spikes)) {
            if (player.getBoundsInParent().intersects(s.getBoundsInParent())) {
                reset();
                return;
            }
        }
        for (Apple a : new ArrayList<>(apples)) {
            if (player.getBoundsInParent().intersects(a.getBoundsInParent())) {
                gameRoot.getChildren().remove(a);
                apples.remove(a);
                int currentApples = apples.size();
                applesLabel.setText("Apples: " + currentApples);
                if ((apples.size() % 2 == 0) && !spikes.isEmpty()) {
                    Spike randomSpike = spikes.get(new Random().nextInt(spikes.size()));
                    gameRoot.getChildren().remove(randomSpike);
                    spikes.remove(randomSpike);
                    int currentScore = Integer.parseInt(scoreLabel.getText().replace("Score: ", "")) + 1;
                    scoreLabel.setText("Score: " + currentScore);
                    spikesLabel.setText("Spikes: " + spikes.size());
                }
            }
        }

        if (System.currentTimeMillis() - lastSpawnTime > 3000) {
            spawn();
            lastSpawnTime = System.currentTimeMillis();
            // Label'ları güncelle
            applesLabel.setText("Apples: " + apples.size());
            spikesLabel.setText("Spikes: " + spikes.size());
        }

        double targetX = -player.getLayoutX() + VIEWPORT_WIDTH / 2;
        if (targetX > 0) targetX = 0;
        if (targetX < -(GAME_WIDTH - VIEWPORT_WIDTH)) targetX = -(GAME_WIDTH - VIEWPORT_WIDTH);
        gameRoot.setTranslateX(targetX);

        if (isSpacePressed) {
            int currentScore = Integer.parseInt(scoreLabel.getText().replace("Score: ", ""));
            if (currentScore >= 5 && !spikes.isEmpty()) {
                Spike closest = spikes.get(0);
                double minDist = Double.MAX_VALUE;
                for (Spike s : spikes) {
                    double diffX = s.getLayoutX() - player.getLayoutX();
                    double diffY = s.getLayoutY() - player.getLayoutY();
                    double dist = Math.sqrt(diffX * diffX + diffY * diffY);
                    if (dist < minDist) {
                        minDist = dist;
                        closest = s;
                    }
                }

                gameRoot.getChildren().remove(closest);
                spikes.remove(closest);
                scoreLabel.setText("Score: " + (currentScore - 5));
                spikesLabel.setText("Spikes: " + spikes.size());
                isSpacePressed = false;
            }
        }

    }

    private class GameLoop extends AnimationTimer {
        @Override
        public void handle(long now) {
            update();
        }
    }
}
