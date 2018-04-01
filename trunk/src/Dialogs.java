/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
import static java.lang.System.out;
import java.util.Optional;
import static javafx.application.Platform.runLater;
import javafx.scene.control.*;
import static javafx.scene.control.ButtonBar.ButtonData.OK_DONE;
import static javafx.scene.control.ButtonType.CANCEL;
import javafx.scene.layout.GridPane;
import javafx.util.Pair;

/**
 *
 * @author USER
 */
public class Dialogs {
    public static void ResizeMapDialog() {
        // Create the custom dialog.
        Dialog<Pair<String, String>> dialog = new Dialog<>();
        dialog.setTitle("Login Dialog");
        dialog.setHeaderText("Look, a Custom Login Dialog");

        // Set the icon (must be included in the project).
        //dialog.setGraphic(new ImageView(this.getClass().getResource("login.png").toString()));

        // Set the button types.
        ButtonType loginButtonType = new ButtonType("Login", OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(loginButtonType, CANCEL);

        // Create the width and height labels and fields.
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        //grid.setPadding(new Insets(20, 150, 10, 10));

        TextField width = new TextField();
        width.setPromptText("30");
        TextField height = new TextField();
        height.setPromptText("30");

        grid.add(new Label("New Width:"), 0, 0);
        grid.add(width, 1, 0);
        grid.add(new Label("New Height:"), 0, 1);
        grid.add(height, 1, 1);

        // Enable/Disable login button depending on whether a width was entered.
        ButtonType buttonTypeOk = new ButtonType("Okay", OK_DONE);
        buttonTypeOk.setDisable(true);
        
        dialog.getDialogPane().getButtonTypes().add(buttonTypeOk);

        // Do some validation (using the Java 8 lambda syntax).
        //username.textProperty().addListener((observable, oldValue, newValue) -> {
        //    loginButton.setDisable(newValue.trim().isEmpty());
        //});

        dialog.getDialogPane().setContent(grid);

        // Request focus on the width field by default.
        runLater(() -> width.requestFocus());

        Optional<Pair<String, String>> result = dialog.showAndWait();

        if(result.ifPresent()) {
            out.println("width=" + width.getText() + ", height=" + height.getText());
        }
    }
}
