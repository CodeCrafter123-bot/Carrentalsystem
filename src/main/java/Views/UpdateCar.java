package Views;

import Model.Database;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UpdateCar {

    private static final String IMAGE_FOLDER = "carimages/";

    public static Scene getScene(Stage stage, Database database, int carID, int accType) {


        Label title = new Label("Update Car");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 32));


        Label message = new Label("");
        message.setFont(Font.font(15));
        message.setStyle("-fx-font-weight: bold;");


        TextField brandTxt = createInput("Brand");
        TextField modelTxt = createInput("Model");
        TextField colorTxt = createInput("Color");
        TextField yearTxt  = createInput("Year");
        TextField priceTxt = createInput("Price");
        TextField photoTxt = createInput("Photo filename (e.g., car.jpg)");

        ImageView preview = new ImageView();
        preview.setFitWidth(180);
        preview.setFitHeight(140);
        preview.setPreserveRatio(true);
        preview.setStyle("-fx-border-color: #ccc; -fx-padding: 5;");

//load data exist
        try {
            ResultSet rs = database.getStatement().executeQuery(
                    "SELECT * FROM cars WHERE ID=" + carID
            );

            if (rs.next()) {
                brandTxt.setText(rs.getString("Brand"));
                modelTxt.setText(rs.getString("Model"));
                colorTxt.setText(rs.getString("Color"));
                yearTxt.setText(String.valueOf(rs.getInt("Year")));
                priceTxt.setText(String.valueOf(rs.getDouble("Price")));
                photoTxt.setText(rs.getString("photo"));

                File f = new File(IMAGE_FOLDER + rs.getString("photo"));
                if (f.exists())
                    preview.setImage(new Image(f.toURI().toString()));

            } else {
                message.setTextFill(Color.RED);
                message.setText("Car not found.");
            }

        } catch (SQLException ex) {
            message.setTextFill(Color.RED);
            message.setText("Error loading car.");
        }

        // photo upload
        Button uploadBtn = new Button("Upload New Photo");
        uploadBtn.setPrefWidth(260);
        styleButton(uploadBtn);

        uploadBtn.setOnAction(e -> {
            FileChooser chooser = new FileChooser();
            chooser.setTitle("Select Car Photo");
            chooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg")
            );

            File selected = chooser.showOpenDialog(stage);
            if (selected != null) {
                try {
                    File dest = new File(IMAGE_FOLDER + selected.getName());
                    Files.copy(selected.toPath(), dest.toPath(), StandardCopyOption.REPLACE_EXISTING);

                    photoTxt.setText(selected.getName());
                    preview.setImage(new Image(dest.toURI().toString()));

                } catch (Exception ex) {
                    message.setTextFill(Color.RED);
                    message.setText("Failed to upload photo.");
                }
            }
        });

      //update delete logic wiht buttons
        //using the queries
        Button updateBtn = new Button("Update");
        updateBtn.setPrefWidth(120);
        styleButton(updateBtn);

        updateBtn.setOnAction(e -> {
            try {
                int year = Integer.parseInt(yearTxt.getText());
                double price = Double.parseDouble(priceTxt.getText());

                String query =
                        "UPDATE cars SET " +
                                "Brand='" + brandTxt.getText() + "', " +
                                "Model='" + modelTxt.getText() + "', " +
                                "Color='" + colorTxt.getText() + "', " +
                                "Year=" + year + ", " +
                                "Price=" + price + ", " +
                                "photo='" + photoTxt.getText() + "' " +
                                "WHERE ID=" + carID;

                database.getStatement().execute(query);

                message.setTextFill(Color.GREEN);
                message.setText("Car updated successfully!");

            } catch (Exception ex) {
                message.setTextFill(Color.RED);
                message.setText("Invalid input.");
            }
        });

        Button deleteBtn = new Button("Delete");
        deleteBtn.setPrefWidth(120);
        styleButton(deleteBtn);

        deleteBtn.setOnAction(e -> {
            try {
                database.getStatement().execute(
                        "UPDATE cars SET available = 2 WHERE ID=" + carID
                );
                message.setTextFill(Color.GREEN);
                message.setText("Car deleted.");

            } catch (SQLException ex) {
                message.setTextFill(Color.RED);
                message.setText("Error deleting.");
            }
        });

        // side-by-side buttons
        HBox updateDeleteRow = new HBox(20, updateBtn, deleteBtn);
        updateDeleteRow.setAlignment(Pos.CENTER);

        VBox.setMargin(message, new Insets(10, 0, 0, 0));

        Button backBtn = new Button("⬅");
        backBtn.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        backBtn.setPrefSize(45, 45);
        backBtn.setStyle("-fx-background-radius: 50; -fx-background-color: #EEE;");

        backBtn.setOnAction(e -> {
            if (accType == 1)
                stage.setScene(new AdminView().getScene(stage, database));
            else
                stage.setScene(new ClientView().getScene(stage, database));
        });
        BorderPane root = new BorderPane();


        root.setTop(backBtn);
        BorderPane.setAlignment(backBtn, Pos.TOP_LEFT);
        BorderPane.setMargin(backBtn, new Insets(20, 0, 0, 20));

        VBox form = new VBox(15,
                title,
                brandTxt, modelTxt, colorTxt, yearTxt, priceTxt,
                photoTxt, uploadBtn, preview,
                updateDeleteRow,
                message
        );

        form.setAlignment(Pos.TOP_CENTER);
        form.setPadding(new Insets(30));

        root.setCenter(form);

        return new Scene(root, 1000, 850);
    }

    private static TextField createInput(String placeholder) {
        TextField tf = new TextField();
        tf.setPromptText(placeholder);
        tf.setPrefWidth(260);
        tf.setStyle("-fx-padding: 10; -fx-background-radius: 12; -fx-border-radius: 12;");
        return tf;
    }

    private static void styleButton(Button btn) {
        btn.setStyle(
                "-fx-background-color: white;" +
                        "-fx-border-color: #b8c0c9;" +
                        "-fx-border-radius: 12;" +
                        "-fx-background-radius: 12;" +
                        "-fx-padding: 10;" +
                        "-fx-text-fill: #2d2d2d;"
        );
    }
}
