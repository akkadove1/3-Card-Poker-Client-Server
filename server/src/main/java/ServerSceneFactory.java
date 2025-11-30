import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;

public class ServerSceneFactory {

    private static final double WIDTH = 800;
    private static final double HEIGHT = 600;

    // Loads the welcome screen
    public static Scene loadWelcomeScene() {
        return loadScene("/fxml/server-welcome-view.fxml");
    }

    // Loads the main screen
    public static Scene loadMainScene() {
        return loadScene("/fxml/server-main-view.fxml");
    }

    // Loads and changes the scenes
    private static Scene loadScene(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    ServerSceneFactory.class.getResource(fxmlPath)
            );
            Parent root = loader.load();
            Scene scene = new Scene(root, WIDTH, HEIGHT);
            scene.getStylesheets().add(
                    ServerSceneFactory.class
                            .getResource("/css/server-app.css")
                            .toExternalForm()
            );
            return scene;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
