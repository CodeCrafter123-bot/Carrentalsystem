package Views;

import Model.Database;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.sql.ResultSet;
import java.sql.SQLException;

public class feedbackView {

    public static Scene getscene(Stage stage, Database database) {
        Label title = new Label("Feedback Management");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        Label subtitle = new Label("View and manage all client feedbacks");
        subtitle.setFont(Font.font("Segoe UI", 15));
        subtitle.setStyle("-fx-text-fill: #555555;");
        Button backBtn = new Button("⬅");
        backBtn.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        backBtn.setPrefSize(45, 45);
        backBtn.setStyle(
                "-fx-background-color: rgba(255,255,255,0.2);" +
                        "-fx-text-fill: black;" +
                        "-fx-background-radius: 50;"
        );
        backBtn.setOnMouseEntered(e -> backBtn.setStyle(
                "-fx-background-color: rgba(0,0,0,0.1);" +
                        "-fx-background-radius: 50; -fx-text-fill: black;"
        ));
        backBtn.setOnMouseExited(e -> backBtn.setStyle(
                "-fx-background-color: rgba(255,255,255,0.2);" +
                        "-fx-background-radius: 50; -fx-text-fill: black;"
        ));


        backBtn.setOnAction(e -> stage.setScene(AdminView.getScene(stage, database)));

        HBox topBar = new HBox(10, backBtn, new VBox(title, subtitle));
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(15, 20, 15, 20));

        // show all feedbacks through a table view
        TableView<FeedbackRow> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<FeedbackRow, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        idCol.setMaxWidth(80);

        TableColumn<FeedbackRow, String> userCol = new TableColumn<>("User");
        userCol.setCellValueFactory(new PropertyValueFactory<>("user"));

        TableColumn<FeedbackRow, String> carCol = new TableColumn<>("Car");
        carCol.setCellValueFactory(new PropertyValueFactory<>("car"));

        TableColumn<FeedbackRow, Integer> ratingCol = new TableColumn<>("Rating");
        ratingCol.setCellValueFactory(new PropertyValueFactory<>("rating"));
        ratingCol.setMaxWidth(90);

        TableColumn<FeedbackRow, String> commentCol = new TableColumn<>("Comment");
        commentCol.setCellValueFactory(new PropertyValueFactory<>("comment"));

        TableColumn<FeedbackRow, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("date"));

        // allowing admin to delete a feedback
        TableColumn<FeedbackRow, Void> actionCol = new TableColumn<>("Actions");
        actionCol.setCellFactory(col -> new TableCell<>() {
            private final Button deleteBtn = new Button("Delete");

            {
                deleteBtn.setStyle(
                        "-fx-background-color: #e53935;" +
                                "-fx-text-fill: white;" +
                                "-fx-background-radius: 8;"
                );
                deleteBtn.setOnAction(e -> {
                    FeedbackRow row = getTableView().getItems().get(getIndex());
                    deleteFeedback(database, row, table);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(deleteBtn);
                }
            }
        });

        table.getColumns().addAll(idCol, userCol, carCol, ratingCol, commentCol, dateCol, actionCol);

        // loading all data
        ObservableList<FeedbackRow> feedbackList = FXCollections.observableArrayList();
        loadFeedbacks(database, feedbackList);
        table.setItems(feedbackList);

        VBox centerBox = new VBox(15, table);
        centerBox.setPadding(new Insets(10, 20, 20, 20));

        BorderPane root = new BorderPane();
        root.setTop(topBar);
        root.setCenter(centerBox);

        return new Scene(root, 1000, 750);
    }

    // helping
    private static void loadFeedbacks(Database database, ObservableList<FeedbackRow> list) {
        list.clear();

        try {
            String sql =
                    "SELECT f.Id, f.rating, f.comment, f.date, " +
                            "u.ID AS userID, u.FirstName, u.LastName, " +
                            "c.ID AS carID, c.brand, c.model " +
                            "FROM feedback f " +
                            "JOIN user u ON f.user = u.ID " +
                            "JOIN cars c ON f.car = c.ID " +
                            "ORDER BY f.date DESC;";

            ResultSet rs = database.getStatement().executeQuery(sql);

            while (rs.next()) {
                int id = rs.getInt("Id");
                String user = rs.getInt("userID") + " - " +
                        rs.getString("FirstName") + " " + rs.getString("LastName");
                String car = rs.getInt("carID") + " - " +
                        rs.getString("brand") + " " + rs.getString("model");
                int rating = rs.getInt("rating");
                String comment = rs.getString("comment");
                String date = rs.getString("date");

                list.add(new FeedbackRow(id, user, car, rating, comment, date));
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Error loading feedbacks from database.");
        }
    }

    // deleting logic
    private static void deleteFeedback(Database database, FeedbackRow row, TableView<FeedbackRow> table) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setHeaderText(null);
        confirm.setContentText("Are you sure you want to delete feedback ID " + row.getId() + "?");

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    String sql = "DELETE FROM feedback WHERE feedbackId = " + row.getId() + ";";
                    database.getStatement().execute(sql);

                    table.getItems().remove(row);
                    showAlert("Feedback deleted successfully.");

                } catch (SQLException e) {
                    e.printStackTrace();
                    showAlert("Error deleting feedback.");
                }
            }
        });
    }

    //
    public static class FeedbackRow {
        private int id;
        private String user;
        private String car;
        private int rating;
        private String comment;
        private String date;

        public FeedbackRow(int id, String user, String car, int rating, String comment, String date) {
            this.id = id;
            this.user = user;
            this.car = car;
            this.rating = rating;
            this.comment = comment;
            this.date = date;
        }

        public int getId() {
            return id;
        }
        public String getUser() {
            return user;
        }
        public String getCar() {
            return car;
        }
        public int getRating() {
            return rating;
        }
        public String getComment() {
            return comment;
        }
        public String getDate() {
            return date;
        }
    }

    // alert
    private static void showAlert(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
