import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;


public class SceneFactory {

    private static final double WIDTH = 1000;
    private static final double HEIGHT = 600;

    public static Scene loadWelcomeScene()
    {
        return loadScene("/fxml/welcome-view.fxml");
    }

    public static Scene loadGameScene()
    {
        return loadScene("/fxml/game-view.fxml");
    }

    public static Scene loadResultScene()
    {
        return loadScene("/fxml/result-view.fxml");
    }

    private static Scene loadScene(String fxmlPath)
    {
        try
        {
            FXMLLoader loader = new FXMLLoader(
                    SceneFactory.class.getResource(fxmlPath)
            );
            Parent root = loader.load();
            Scene scene = new Scene(root, WIDTH, HEIGHT);

            scene.getStylesheets().add(
                    SceneFactory.class.getResource("/css/app.css").toExternalForm()
            );
            return scene;
        }
        catch (Exception e)
        {
            e.printStackTrace();
            return null;
        }
    }

}
