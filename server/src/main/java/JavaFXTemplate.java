import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class JavaFXTemplate extends Application {

    private static Stage primaryStage;

    @Override
    public void start(Stage stage) {
        primaryStage = stage;
        Scene scene = ServerSceneFactory.loadWelcomeScene();
        stage.setTitle("3 Card Poker - Server");
        stage.setScene(scene);
        stage.show();
    }

    public static void switchScene(Scene scene) {
        primaryStage.setScene(scene);
        primaryStage.centerOnScreen();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
