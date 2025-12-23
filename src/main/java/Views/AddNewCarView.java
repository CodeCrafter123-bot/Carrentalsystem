package Views;

import Model.Database;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.sql.ResultSet;

public class AddNewCarView {

    private static String selectedPhoto = null;  // NEW FIELD

    public static Scene getScene(Stage stage, Database database) {
// textfields and buttons and labels
        BorderPane root = new BorderPane();
        Button backBtn = new Button("⬅ Back");
        backBtn.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        backBtn.setPrefWidth(90);
        backBtn.setStyle(
                "-fx-background-color: #ffffff;" +
                        "-fx-border-color: #b8c0c9;" +
                        "-fx-border-radius: 10;" +
                        "-fx-background-radius: 10;" +
                        "-fx-padding: 6;"
        );
        backBtn.setOnAction(e -> stage.setScene(new AdminView().getScene(stage, database)));
        BorderPane.setAlignment(backBtn, Pos.TOP_LEFT);
        BorderPane.setMargin(backBtn, new Insets(20, 0, 0, 20));
        root.setTop(backBtn);
        Label title = new Label("Add New Car");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        Label subtitle = new Label("Fill in the car details below");
        subtitle.setFont(Font.font("Segoe UI", 14));
        subtitle.setTextFill(Color.web("#5d5d5d"));
        TextField brandtxt = createField("Brand");
        TextField modeltxt = createField("Model");
        TextField colortxt = createField("Color");
        TextField yeartxt = createField("Year");
        TextField pricetxt = createField("Price per day");
        Button photoBtn = new Button("Choose Car Photo");
        photoBtn.setPrefWidth(260);
        photoBtn.setStyle(
                "-fx-background-color: #ffffff;" +
                        "-fx-border-color: #b8c0c9;" +
                        "-fx-border-radius: 10;" +
                        "-fx-padding: 10;"
        );

        Label photoLabel = new Label("No photo selected.");
        photoLabel.setTextFill(Color.GRAY);
        photoBtn.setOnAction(event -> {
            FileChooser chooser = new FileChooser();
            chooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("Images", "*.jpg", "*.png")
            );
            File file = chooser.showOpenDialog(stage);
            if (file != null) {
                // Only save filename
                selectedPhoto = file.getName();
                photoLabel.setText("Selected: " + selectedPhoto);

            }
        });

        // combo for dispalying all branches
        ComboBox<String> branchCombo = new ComboBox<>();
        branchCombo.setPromptText("Select Branch");
        branchCombo.setPrefWidth(260);

        try {
            ResultSet rs = database.getStatement().executeQuery("SELECT ID, Name FROM Branch");
            while (rs.next()) {
                branchCombo.getItems().add(rs.getInt("ID") + " - " + rs.getString("Name"));
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        Button addCar = new Button("Add Car");
        addCar.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 14));
        addCar.setPrefWidth(260);
        //adding car
        addCar.setOnAction(e -> {
            try {
                String brand = brandtxt.getText().trim();
                String model = modeltxt.getText().trim();
                String color = colortxt.getText().trim();
                String yearStr = yeartxt.getText().trim();
                String priceStr = pricetxt.getText().trim();
                if (brand.isEmpty() || model.isEmpty() || color.isEmpty() ||
                        yearStr.isEmpty() || priceStr.isEmpty() ||
                        branchCombo.getValue() == null || selectedPhoto == null) {

                    showAlert("Missing Data",
                            "Please fill all fields, choose a branch, and select a photo.");
                    return;
                }

                int year = Integer.parseInt(yearStr);
                double price = Double.parseDouble(priceStr);
                int branchID = Integer.parseInt(branchCombo.getValue().split(" - ")[0]);
                String query =
                        "INSERT INTO cars (brand, model, color, year, price, available, BranchID, photo) VALUES (" +
                                "'" + brand + "', '" + model + "', '" + color + "', " +
                                year + ", " + price + ", 1, " + branchID + ", '" + selectedPhoto + "')";

                database.getStatement().executeUpdate(query);
// car is added
                showAlert("Success", "Car added successfully!");

                // Clearing
                brandtxt.clear();
                modeltxt.clear();
                colortxt.clear();
                yeartxt.clear();
                pricetxt.clear();
                branchCombo.setValue(null);
                selectedPhoto = null;
                photoLabel.setText("No photo selected.");

            } catch (Exception ex) {
                showAlert("Error", "Failed to add car.");
                ex.printStackTrace();
            }
        });
        VBox form = new VBox(15,
                brandtxt, modeltxt, colortxt, yeartxt, pricetxt,
                photoBtn, photoLabel,
                branchCombo, addCar
        );
        form.setAlignment(Pos.CENTER);
        form.setPadding(new Insets(30));
        VBox content = new VBox(20, title, subtitle, form);
        content.setAlignment(Pos.CENTER);
        root.setCenter(content);
        root.setStyle("-fx-background-color: linear-gradient(to bottom right, #eef3f7, #d6dde4);");

        return new Scene(root, 1000, 750);
    }
//helpers
    private static TextField createField(String placeholder) {
        TextField field = new TextField();
        field.setPromptText(placeholder);
        field.setPrefWidth(260);
        field.setStyle(
                "-fx-background-radius: 12;" +
                        "-fx-border-radius: 12;" +
                        "-fx-padding: 10;" +
                        "-fx-background-color: #ffffff;" +
                        "-fx-border-color: #c9cfd6;"
        );
        return field;
    }

    private static void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Car Rental System");
        alert.setHeaderText(title);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
