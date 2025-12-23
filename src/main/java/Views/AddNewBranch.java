package Views;

import Model.Database;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class AddNewBranch {

    public static Scene getScene(Stage stage, Database database) {
// labels and tetxfields and buttons
        BorderPane root = new BorderPane();
        Button backBtn = new Button("⬅");
        backBtn.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        backBtn.setPrefSize(60, 60);
        backBtn.setStyle("-fx-background-radius: 50; -fx-background-color: #EEE;");
//taking us to admin view
        backBtn.setOnAction(e ->
                stage.setScene(new AdminView().getScene(stage, database))
        );

        root.setTop(backBtn);
        BorderPane.setAlignment(backBtn, Pos.TOP_LEFT);
        BorderPane.setMargin(backBtn, new Insets(20, 0, 0, 20));
        Label title = new Label("Add New Branch");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        title.setTextFill(Color.web("#202020"));
        Label subtitle = new Label("Fill in the branch information below");
        subtitle.setFont(Font.font("Segoe UI", 14));
        subtitle.setTextFill(Color.web("#5a5a5a"));

        // taking inputs
        TextField nametxt = createTextField("Branch Name");
        TextField locationtxt = createTextField("Branch Location");
        TextField phonetxt = createTextField("Branch Phone");

   // add logic with some design
        Button addBranch = new Button("Add Branch");
        addBranch.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 14));
        addBranch.setPrefWidth(260);
        addBranch.setStyle(
                "-fx-background-color: #ffffff;" +
                        "-fx-border-color: #b8c0c9;" +
                        "-fx-border-radius: 12;" +
                        "-fx-background-radius: 12;" +
                        "-fx-padding: 10;" +
                        "-fx-text-fill: #2d2d2d;"
        );

        addBranch.setOnMouseEntered(e -> addBranch.setStyle(
                "-fx-background-color: #eef1f5;" +
                        "-fx-border-color: #9aa4ae;" +
                        "-fx-border-radius: 12;" +
                        "-fx-background-radius: 12;" +
                        "-fx-padding: 10;" +
                        "-fx-text-fill: #1d1d1d;"
        ));

        addBranch.setOnMouseExited(e -> addBranch.setStyle(
                "-fx-background-color: #ffffff;" +
                        "-fx-border-color: #b8c0c9;" +
                        "-fx-border-radius: 12;" +
                        "-fx-background-radius: 12;" +
                        "-fx-padding: 10;" +
                        "-fx-text-fill: #2d2d2d;"
        ));

        addBranch.setOnAction(e -> {
            String name = nametxt.getText().trim();
            String location = locationtxt.getText().trim();
            String phone = phonetxt.getText().trim();
//check if there any missed data
            if (name.isEmpty() || location.isEmpty() || phone.isEmpty()) {
                showAlert("⚠ Missing Data", "Please fill all fields.");
                return;
            }
//adding to database
            try {
                String insert =
                        "INSERT INTO Branches (Name, Location, Phone) VALUES ('" +
                                name + "', '" + location + "', '" + phone + "')";

                database.getStatement().executeUpdate(insert);

                showAlert("Success", "Branch added successfully!");
                nametxt.clear();
                locationtxt.clear();
                phonetxt.clear();

            } catch (Exception ex) {
                showAlert("Error", "Failed to add branch.");
                ex.printStackTrace();
            }
        });


        VBox form = new VBox(18, title, subtitle, nametxt, locationtxt, phonetxt, addBranch);
        form.setAlignment(Pos.CENTER);
        form.setPadding(new Insets(40, 50, 40, 50));
        form.setStyle(
                "-fx-background-color: rgba(255,255,255,0.85);" +
                        "-fx-background-radius: 18;" +
                        "-fx-border-radius: 18;" +
                        "-fx-border-color: #d4d7db;" +
                        "-fx-border-width: 1;"
        );

        form.setEffect(new DropShadow(20, Color.rgb(0,0,0,0.15)));

        root.setCenter(form);

        root.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, #eef3f7, #d6dde4);"
        );

        return new Scene(root, 1000, 750);
    }

    // helping functions
    //create field and use it
    private static TextField createTextField(String placeholder) {
        TextField field = new TextField();
        field.setPromptText(placeholder);
        field.setPrefWidth(260);
        field.setStyle(
                "-fx-background-radius: 12;" +
                        "-fx-border-radius: 12;" +
                        "-fx-padding: 10;" +
                        "-fx-border-color: #c9cfd6;" +
                        "-fx-background-color: #ffffff;" +
                        "-fx-font-size: 13px;"
        );
        return field;
    }
//alert
    private static void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Car Rental System");
        alert.setHeaderText(title);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
