import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;


public class ResultController {

    @FXML
    private StackPane resultStack;

    @FXML
    private Label resultMessageLabel;

    @FXML
    private Label handResultAmountLabel;

    @FXML
    private VBox rootPane;

    private String originalRootStyle = "";


    private static String lastMessage = "Result not set";
    private static int lastDelta = 0;

    public static void setResultData(String message, int delta)
    {
        lastMessage = message;
        lastDelta = delta;
    }


    @FXML
    public void initialize() {
        // Apply current global theme to result screen
        ClientTheme.applyTheme(resultStack);

        // existing label setup:
        resultMessageLabel.setText(lastMessage);

        String prefix = (lastDelta >= 0) ? "This hand: +$" : "This hand: -$";
        handResultAmountLabel.setText(prefix + Math.abs(lastDelta));
    }


    @FXML
    private void onPlayAgainClicked()
    {
        Scene gameScene = SceneFactory.loadGameScene();
        JavaFXTemplate.switchScene(gameScene);
    }

    @FXML
    private void onExitClicked()
    {
        Platform.exit();
    }

}
