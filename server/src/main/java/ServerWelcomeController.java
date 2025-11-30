import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class ServerWelcomeController {

    @FXML
    private TextField portField;

    @FXML
    private Button startButton;

    @FXML
    private Label statusLabel;

    @FXML
    public void initialize() {
        setStatus("Enter a port and click Start Server.");
    }

    // executes the code on when the start button is clicked
    // Connects to the default port
    @FXML
    private void onStartServerClicked() {
        int port = 5555;
        if (portField != null) {
            String text = portField.getText();
            if (text != null && !text.trim().isEmpty()) {
                try {
                    port = Integer.parseInt(text.trim());
                } catch (NumberFormatException e) {
                    setStatus("Invalid port; using 5555.");
                    port = 5555;
                }
            }
        }

        // Tries and checks if the server has connected to the port
        try {
            PokerServer server = new PokerServer(port);
            ServerContext.setServer(server);

            Thread t = new Thread(server, "PokerServer-main");
            t.setDaemon(true);
            t.start();

            setStatus("Server started on port " + port);
            JavaFXTemplate.switchScene(ServerSceneFactory.loadMainScene());
        } catch (Exception e) {
            e.printStackTrace();
            setStatus("Failed to start: " + e.getMessage());
        }
    }

    private void setStatus(String msg) {
        if (statusLabel != null) {
            statusLabel.setText(msg);
        }
    }
}
