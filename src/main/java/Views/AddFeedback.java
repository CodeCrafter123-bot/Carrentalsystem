package Views;

import Model.Database;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.sql.ResultSet;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class AddFeedback {

    public static Scene getScene(Stage stage, Database database) {

        int clientID = database.loggedUserID;
      // labels and textfileds and buttons
        Label title = new Label("Add Feedback");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 30));
        title.setTextFill(Color.web("#222"));
        //back btn takes me to the client view
        Button back = new Button("⬅ Back");
        styleButton(back);
        back.setOnAction(e -> stage.setScene(ClientView.getScene(stage, database)));

        //select the car to make feedback
        Label select = new Label("Select a car you rented");
        select.setFont(Font.font("Segoe UI", 15));
//combo box that will get all the car rented by this user
        ComboBox<String> combo = new ComboBox<>();
        combo.setPrefWidth(300);
        Label infoLabel = new Label();
        infoLabel.setTextFill(Color.web("#b71c1c"));
        infoLabel.setFont(Font.font("Segoe UI", 13));
//a function boolean that return if the following user has rented a car or not
        boolean hasCars = loadUserCars(database, clientID, combo);


        Label ratingLabel = new Label("Rate your experience");
        ratingLabel.setFont(Font.font("Segoe UI", 15));

        HBox starsBox = new HBox(10);
        starsBox.setAlignment(Pos.CENTER);
        Label[] stars = new Label[5];
        int[] selectedRating = {0};
//star method
        for (int i = 0; i < 5; i++) {
            Label star = new Label("☆");
            star.setFont(Font.font("Segoe UI", 36));
            star.setTextFill(Color.web("#999"));
            star.setCursor(Cursor.HAND);

            final int index = i;

            star.setOnMouseEntered(e -> highlightStars(stars, index + 1));
            star.setOnMouseExited(e -> highlightStars(stars, selectedRating[0]));

            star.setOnMouseClicked(e -> {
                selectedRating[0] = index + 1;
                highlightStars(stars, selectedRating[0]);
            });

            stars[i] = star;
            starsBox.getChildren().add(star);
        }


        Label commentLabel = new Label("Write a comment");
        commentLabel.setFont(Font.font("Segoe UI", 15));

        TextArea comment = new TextArea();
        comment.setPromptText("Share your feedback about the car...");
        comment.setPrefWidth(350);
        comment.setPrefHeight(140);
        comment.setWrapText(true);
        comment.setStyle(
                "-fx-background-radius: 12;" +
                        "-fx-border-radius: 12;" +
                        "-fx-padding: 12;" +
                        "-fx-border-color: #c9cfd6;" +
                        "-fx-font-size: 13px;"
        );


        Button submit = new Button("Submit Feedback");
        submit.setPrefWidth(200);
        submit.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
        submit.setStyle(
                "-fx-background-color: #4c6ef5;" +
                        "-fx-text-fill: white;" +
                        "-fx-background-radius: 12;"
        );
//if the function say that the user has not rented a car yet so he cannot submit a feedback
        if (!hasCars) {
            infoLabel.setText("You cannot submit feedback because you have no rental history.");
            combo.setDisable(true);
            comment.setDisable(true);
            submit.setDisable(true);
        }
// making sure all fields are filled
        submit.setOnAction(e -> {
            if (combo.getValue() == null || selectedRating[0] == 0 || comment.getText().isEmpty()) {
                showAlert("Please complete all fields.");
                return;
            }

            int rating = selectedRating[0];
            String feedbackComment = comment.getText();
            String selectedCar = combo.getValue();
            int carID = Integer.parseInt(selectedCar.split("-")[0].trim());

            String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
//adding  to the database
            try {
                String sql = "INSERT INTO feedback (`user`, car, rating, comment, date) VALUES (" +
                        clientID + ", " + carID + ", " + rating + ", '" + feedbackComment + "', '" + date + "');";

                database.getStatement().executeUpdate(sql);

                showAlert("Feedback submitted successfully!");

                selectedRating[0] = 0;
                highlightStars(stars, 0);
                comment.clear();

            } catch (Exception ex) {
                ex.printStackTrace();
                showAlert("Error submitting feedback.");
            }
        });


        VBox card = new VBox(20,
                title,
                select, combo,
                ratingLabel, starsBox,
                commentLabel, comment,
                infoLabel,
                submit
        );

        card.setAlignment(Pos.TOP_CENTER);
        card.setPadding(new Insets(35));
        card.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 20;" +
                        "-fx-border-radius: 20;" +
                        "-fx-border-color: #e3e6eb;" +
                        "-fx-border-width: 1;"
        );
        card.setEffect(new DropShadow(18, Color.rgb(0, 0, 0, 0.12)));

        BorderPane root = new BorderPane();
        root.setTop(back);
        BorderPane.setMargin(back, new Insets(15));
        root.setCenter(card);
        BorderPane.setAlignment(card, Pos.CENTER);

        root.setStyle("-fx-background-color: linear-gradient(to bottom right, #f1f3f7, #d9dfe6);");

        return new Scene(root, 1000, 750);
    }
    //helping functions

    // star logic
    private static void highlightStars(Label[] stars, int count) {
        for (int i = 0; i < stars.length; i++) {
            if (i < count) {
                stars[i].setText("★");
                stars[i].setTextFill(Color.web("#ffb400"));
            } else {
                stars[i].setText("☆");
                stars[i].setTextFill(Color.web("#999"));
            }
        }
    }

    // load cars from database rented by the client
    private static boolean loadUserCars(Database database, int clientID, ComboBox<String> combo) {
        boolean hasCar = false;

        try {
            String sql =
                    "SELECT DISTINCT c.ID, c.brand, c.model " +
                            "FROM rents r JOIN cars c ON r.car = c.ID " +
                            "WHERE r.user = " + clientID + ";";

            ResultSet rs = database.getStatement().executeQuery(sql);

            while (rs.next()) {
                hasCar = true;
                combo.getItems().add(
                        rs.getInt("ID") + " - " +
                                rs.getString("brand") + " " +
                                rs.getString("model")
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return hasCar;
    }

    //styles
    private static void styleButton(Button btn) {
        btn.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        btn.setPrefWidth(90);
        btn.setStyle(
                "-fx-background-color: #ffffff;" +
                        "-fx-border-color: #b8c0c9;" +
                        "-fx-border-radius: 10;" +
                        "-fx-background-radius: 10;" +
                        "-fx-text-fill: #2b2b2b;" +
                        "-fx-padding: 6;"
        );

        btn.setOnMouseEntered(e -> btn.setStyle(
                "-fx-background-color: #f2f4f7;" +
                        "-fx-border-color: #9ca7b2;" +
                        "-fx-border-radius: 10;" +
                        "-fx-background-radius: 10;" +
                        "-fx-text-fill: #1f1f1f;" +
                        "-fx-padding: 6;"
        ));

        btn.setOnMouseExited(e -> btn.setStyle(
                "-fx-background-color: #ffffff;" +
                        "-fx-border-color: #b8c0c9;" +
                        "-fx-border-radius: 10;" +
                        "-fx-background-radius: 10;" +
                        "-fx-text-fill: #2b2b2b;" +
                        "-fx-padding: 6;"
        ));
    }

    // alert to alert the client that feedback was added or cannot be added
    private static void showAlert(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
