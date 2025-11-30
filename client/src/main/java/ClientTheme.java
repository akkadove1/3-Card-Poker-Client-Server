
import javafx.scene.Parent;

public final class ClientTheme {

    private static boolean newLookEnabled = false;

    private ClientTheme() {}

    public static boolean isNewLookEnabled() {
        return newLookEnabled;
    }

    public static void setNewLookEnabled(boolean enabled) {
        newLookEnabled = enabled;
    }

    // Add/remove "green-theme" style class based on current flag
    public static void applyTheme(Parent root) {
        if (root == null) return;

        var styles = root.getStyleClass();
        if (newLookEnabled) {
            if (!styles.contains("green-theme")) {
                styles.add("green-theme");
            }
        } else {
            styles.remove("green-theme");
        }
    }
}
