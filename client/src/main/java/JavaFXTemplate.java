import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.animation.RotateTransition;
import javafx.animation.SequentialTransition;
import javafx.application.Application;

import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.util.Duration;


public class JavaFXTemplate extends Application {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		launch(args);
	}

    // creates a class object by calling new internally, and then it calls the start(Stage stage) on it
    private static Stage primaryStage;


	@Override
	public void start(Stage stage) throws Exception {

		primaryStage = stage;

        Scene welcomeScene = SceneFactory.loadWelcomeScene();

        stage.setTitle("3 Card Poker - Client");
        stage.setScene(welcomeScene);
        stage.show();

	}

    public static void switchScene(Scene scene)
    {
        primaryStage.setScene(scene);
        primaryStage.centerOnScreen();
    }


}
