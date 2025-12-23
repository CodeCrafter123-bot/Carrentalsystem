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

public class ShowFeedBacks {

    public static Scene getscene(Stage stage, Database database) {

        Label title = new Label("Feedback Management");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));

        Label subtitle = new Label("View and manage all client feedbacks");
        subtitle.setFont(Font.font("Segoe UI", 15));
        subtitle.setStyle("-fx-text-fill: #555555;");

        Button back = new Button("⬅ Back");
        back.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        back.setPrefWidth(90);
        back.setOnAction(e -> stage.setScene(new AdminView().getScene(stage, database)));

        HBox topBar = new HBox(10, back, new VBox(title, subtitle));
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(15, 20, 15, 20));

        TableView<FeedbackRow> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        table.getColumns().addAll(
                makeColumn("ID", "id", 80),
                makeColumn("User", "user", 200),
                makeColumn("Car", "car", 200),
                makeColumn("Rating", "rating", 80),
                makeColumn("Comment", "comment", 300),
                makeColumn("Date", "date", 160),
                actionColumn(database, table)
        );

        // add coloring based on the feedbacks
        table.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(FeedbackRow row, boolean empty) {
                super.updateItem(row, empty);

                if (empty || row == null) {
                    setStyle("");
                    return;
                }

                int rating = row.getRating();

                // colors
                switch (rating) {
                    case 5 -> setStyle("-fx-background-color: #c8f7c5;");     // Green
                    case 4 -> setStyle("-fx-background-color: #e5fdd5;");     // Light green
                    case 3 -> setStyle("-fx-background-color: #ffe8b3;");     // Orange
                    case 2 -> setStyle("-fx-background-color: #ffcfcc;");     // Light red
                    case 1 -> setStyle("-fx-background-color: #ffb3b3;");     // Red
                    default -> setStyle("");
                }
            }
        });

        //load feedbacks through the list
        ObservableList<FeedbackRow> feedbackList = FXCollections.observableArrayList();
        loadFeedbacks(database, feedbackList);
        table.setItems(feedbackList);

        VBox centerBox = new VBox(15, table);
        centerBox.setPadding(new Insets(10, 20, 20, 20));

        BorderPane root = new BorderPane();
        root.setTop(topBar);
        root.setCenter(centerBox);

        return new Scene(root, 1200, 800);
    }

    private static TableColumn<FeedbackRow, ?> makeColumn(String title, String property, int width) {
        TableColumn<FeedbackRow, Object> col = new TableColumn<>(title);
        col.setCellValueFactory(new PropertyValueFactory<>(property));
        col.setMinWidth(width);
        return col;
    }

    private static TableColumn<FeedbackRow, Void> actionColumn(Database db, TableView<FeedbackRow> table) {
        TableColumn<FeedbackRow, Void> col = new TableColumn<>("Actions");
        col.setCellFactory(c -> new TableCell<>() {
            private final Button deleteBtn = new Button("Delete");

            {
                deleteBtn.setStyle(
                        "-fx-background-color: #e53935;" +
                                "-fx-text-fill: white;" +
                                "-fx-background-radius: 8;"
                );
                deleteBtn.setOnAction(e -> {
                    FeedbackRow row = getTableView().getItems().get(getIndex());
                    deleteFeedback(db, row, table);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : deleteBtn);
            }
        });
        return col;
    }

    private static void loadFeedbacks(Database database, ObservableList<FeedbackRow> list) {
        list.clear();

        try {
            String sql =
                    "SELECT f.ID AS feedbackID, f.rating, f.comment, f.date, " +
                            "u.ID AS userID, u.firstname, u.lastname, " +
                            "c.ID AS carID, c.brand, c.model " +
                            "FROM feedback f " +
                            "JOIN `user` u ON f.user = u.ID " +
                            "JOIN cars c ON f.car = c.ID " +
                            "ORDER BY f.date DESC;";

            ResultSet rs = database.getStatement().executeQuery(sql);

            while (rs.next()) {
                String user = rs.getInt("userID") + " - " +
                        rs.getString("firstname") + " " +
                        rs.getString("lastname");

                String car = rs.getInt("carID") + " - " +
                        rs.getString("brand") + " " +
                        rs.getString("model");

                list.add(new FeedbackRow(
                        rs.getInt("feedbackID"),
                        user,
                        car,
                        rs.getInt("rating"),
                        rs.getString("comment"),
                        rs.getString("date")
                ));
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Error loading feedbacks.");
        }
    }

    private static void deleteFeedback(Database db, FeedbackRow row, TableView<FeedbackRow> table) {
        try {
            String sql = "DELETE FROM feedback WHERE ID = " + row.getId();
            db.getStatement().execute(sql);
            table.getItems().remove(row);
            showAlert("Feedback deleted.");
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Delete failed.");
        }
    }

    // ===== ROW CLASS =====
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

    private static void showAlert(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
