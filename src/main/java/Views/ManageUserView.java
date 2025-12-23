package Views;

import Model.Database;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.sql.ResultSet;
import java.sql.SQLException;

public class ManageUserView {

    public static Scene getScene(Stage stage, Database database) {

        Label title = new Label("User Management");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 26));
        title.setTextFill(Color.web("#222222"));
        Button backBtn = new Button("⬅ Back");
        styleBackButton(backBtn);
        backBtn.setOnAction(e -> stage.setScene(new AdminView().getScene(stage, database)));

        // search feature to search for a specific user to manager
        TextField searchField = new TextField();
        searchField.setPromptText("Search users...");
        searchField.setPrefWidth(260);
        searchField.setStyle(
                "-fx-background-radius: 12;" +
                        "-fx-border-radius: 12;" +
                        "-fx-padding: 8;" +
                        "-fx-background-color: #ffffff;" +
                        "-fx-border-color: #c9cfd6;" +
                        "-fx-font-size: 13px;"
        );

        // btn
        Button searchBtn = new Button("Search");
        searchBtn.setPrefWidth(100);
        searchBtn.setStyle("-fx-background-color: #4c6ef5; -fx-text-fill: white; -fx-background-radius: 10;");

        // show all
        Button showAllBtn = new Button("Show All");
        showAllBtn.setPrefWidth(100);
        showAllBtn.setStyle("-fx-background-color: #e0e0e0; -fx-text-fill: #333; -fx-background-radius: 10;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox topBar = new HBox(15, backBtn, title, spacer, searchField, searchBtn, showAllBtn);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(15, 20, 10, 20));

        // table to show users in a table view
        TableView<UserRow> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<UserRow, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        idCol.setMaxWidth(60);

        TableColumn<UserRow, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("fullName"));

        TableColumn<UserRow, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));

        TableColumn<UserRow, String> phoneCol = new TableColumn<>("Phone");
        phoneCol.setCellValueFactory(new PropertyValueFactory<>("phone"));

        TableColumn<UserRow, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setMaxWidth(120);
        statusCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item);
                    setTextFill(item.equals("Frozen") ? Color.web("#d32f2f") : Color.web("#2e7d32"));
                }
            }
        });

        TableColumn<UserRow, Integer> totalRentsCol = new TableColumn<>("Total Rents");
        totalRentsCol.setCellValueFactory(new PropertyValueFactory<>("totalRents"));

        table.getColumns().addAll(idCol, nameCol, emailCol, phoneCol, statusCol, totalRentsCol);

        // load data from database
        ObservableList<UserRow> users = loadUsers(database);
        FilteredList<UserRow> filtered = new FilteredList<>(users, p -> true);
        table.setItems(filtered);

        // details
        Label detailTitle = new Label("User Details");
        detailTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));

        Label nameDetail = createDetailLabel("Name: ");
        Label emailDetail = createDetailLabel("Email: ");
        Label phoneDetail = createDetailLabel("Phone: ");
        Label statusDetail = createDetailLabel("Status: ");
        Label totalRentsDetail = createDetailLabel("Total rentals: ");

        VBox detailBox = new VBox(8, detailTitle, nameDetail, emailDetail, phoneDetail, statusDetail, totalRentsDetail);
        detailBox.setPadding(new Insets(15));

        VBox detailCard = new VBox(detailBox);
        detailCard.setPadding(new Insets(15));
        detailCard.setStyle(
                "-fx-background-color: #ffffff;" +
                        "-fx-background-radius: 16;" +
                        "-fx-border-radius: 16;" +
                        "-fx-border-color: #d8dde6;" +
                        "-fx-border-width: 1;"
        );
        detailCard.setEffect(new DropShadow(12, Color.rgb(0, 0, 0, 0.1)));

        // update view when user is selected
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, u) -> {
            if (u == null) {
                nameDetail.setText("Name: ");
                emailDetail.setText("Email: ");
                phoneDetail.setText("Phone: ");
                statusDetail.setText("Status: ");
                totalRentsDetail.setText("Total rentals: ");
            } else {
                nameDetail.setText("Name: " + u.getFullName());
                emailDetail.setText("Email: " + u.getEmail());
                phoneDetail.setText("Phone: " + u.getPhone());
                statusDetail.setText("Status: " + u.getStatus());
                totalRentsDetail.setText("Total rentals: " + u.getTotalRents());
            }
        });

        // freeze and unfreeze method
        Button freezeBtn = new Button("Freeze");
        freezeBtn.setPrefWidth(110);
        freezeBtn.setStyle("-fx-background-color: #ffe4e4; -fx-text-fill: #b71c1c; -fx-background-radius: 10;");

        Button unfreezeBtn = new Button("Unfreeze");
        unfreezeBtn.setPrefWidth(110);
        unfreezeBtn.setStyle("-fx-background-color: #e3f2fd; -fx-text-fill: #1565c0; -fx-background-radius: 10;");

        Label actionMsg = new Label();
        actionMsg.setFont(Font.font("Segoe UI", 12));
        actionMsg.setTextFill(Color.web("#555"));
//freezing by making the status true cannot login
        freezeBtn.setOnAction(e -> {
            UserRow u = table.getSelectionModel().getSelectedItem();
            if (u == null) {
                showAlert("Select a user to freeze.");
                return;
            }
            if (u.getStatus().equals("Frozen")) {
                showAlert("User is already frozen.");
                return;
            }
            updateFrozenStatus(database, u.getId(), true);
            u.setStatus("Frozen");
            table.refresh();
            actionMsg.setText(u.getFullName() + " has been frozen.");
        });
//unfreezing by making the status of the user false so can login
        unfreezeBtn.setOnAction(e -> {
            UserRow u = table.getSelectionModel().getSelectedItem();
            if (u == null) {
                showAlert("Select a user to unfreeze.");
                return;
            }
            if (u.getStatus().equals("Active")) {
                showAlert("User is already active.");
                return;
            }
            updateFrozenStatus(database, u.getId(), false);
            u.setStatus("Active");
            table.refresh();
            actionMsg.setText(u.getFullName() + " is now active.");
        });

        HBox actionButtons = new HBox(10, freezeBtn, unfreezeBtn);
        actionButtons.setAlignment(Pos.CENTER_LEFT);

        VBox rightPanel = new VBox(15, detailCard, actionButtons, actionMsg);
        rightPanel.setPadding(new Insets(10, 0, 0, 20));

        VBox tableCard = new VBox(table);
        tableCard.setPadding(new Insets(15));
        tableCard.setStyle(
                "-fx-background-color: #ffffff;" +
                        "-fx-background-radius: 16;" +
                        "-fx-border-radius: 16;" +
                        "-fx-border-color: #d8dde6;" +
                        "-fx-border-width: 1;"
        );
        tableCard.setEffect(new DropShadow(12, Color.rgb(0, 0, 0, 0.1)));

        HBox center = new HBox(20, tableCard, rightPanel);
        center.setPadding(new Insets(10, 20, 20, 20));

        // search on action for the search button by predicting
//taking whatever user entered convert to lower case remove spaces and show anything containing the entered values
        searchBtn.setOnAction(e -> {
            String keyword = searchField.getText().toLowerCase().trim();

            filtered.setPredicate(u ->
                    u.getFullName().toLowerCase().contains(keyword) ||
                            u.getEmail().toLowerCase().contains(keyword) ||
                            u.getPhone().contains(keyword) ||
                            u.getStatus().toLowerCase().contains(keyword) ||
                            String.valueOf(u.getId()).contains(keyword)
            );
            table.refresh();
        });

        showAllBtn.setOnAction(e -> {
            searchField.clear();
            filtered.setPredicate(u -> true);
            table.refresh();
        });

        BorderPane root = new BorderPane();
        root.setTop(topBar);
        root.setCenter(center);
        root.setStyle("-fx-background-color: linear-gradient(to bottom right, #f1f3f7, #d9dfe6);");

        return new Scene(root, 1050, 650);
    }


//load users through the database
    private static ObservableList<UserRow> loadUsers(Database database) {
        ObservableList<UserRow> list = FXCollections.observableArrayList();

        try {
            String sql =
                    "SELECT u.ID, u.firstname, u.lastname, u.email, u.phoneNumber, " +
                            "COALESCE(u.isFrozen, 0) AS isFrozen, " +
                            "COUNT(r.ID) AS totalRents " +
                            "FROM user u " +
                            "LEFT JOIN rents r ON r.user = u.ID " +
                            "WHERE u.type = 0 " +
                            "GROUP BY u.ID, u.firstname, u.lastname, u.email, u.phoneNumber, isFrozen " +
                            "ORDER BY u.ID;";

            ResultSet rs = database.getStatement().executeQuery(sql);

            while (rs.next()) {
                list.add(new UserRow(
                        rs.getInt("ID"),
                        rs.getString("firstname") + " " + rs.getString("lastname"),
                        rs.getString("email"),
                        rs.getString("phoneNumber"),
                        rs.getInt("isFrozen") == 1 ? "Frozen" : "Active",
                        rs.getInt("totalRents")
                ));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

   // helper for freeze for database
    private static boolean updateFrozenStatus(Database database, int userId, boolean frozen) {
        try {
            String sql = "UPDATE user SET isFrozen = " + (frozen ? 1 : 0) + " WHERE ID = " + userId;
            database.getStatement().executeUpdate(sql);
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    private static Label createDetailLabel(String text) {
        Label lbl = new Label(text);
        lbl.setFont(Font.font("Segoe UI", 13));
        lbl.setTextFill(Color.web("#444"));
        return lbl;
    }

    private static void styleBackButton(Button btn) {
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

    public static class UserRow {
        private final SimpleIntegerProperty id;
        private final SimpleStringProperty fullName;
        private final SimpleStringProperty email;
        private final SimpleStringProperty phone;
        private final SimpleStringProperty status;
        private final SimpleIntegerProperty totalRents;

        public UserRow(int id, String fullName, String email, String phone,
                       String status, int totalRents) {
            this.id = new SimpleIntegerProperty(id);
            this.fullName = new SimpleStringProperty(fullName);
            this.email = new SimpleStringProperty(email);
            this.phone = new SimpleStringProperty(phone);
            this.status = new SimpleStringProperty(status);
            this.totalRents = new SimpleIntegerProperty(totalRents);
        }

        public int getId() { return id.get(); }
        public String getFullName() { return fullName.get(); }
        public String getEmail() { return email.get(); }
        public String getPhone() { return phone.get(); }
        public String getStatus() { return status.get(); }
        public int getTotalRents() { return totalRents.get(); }

        public void setStatus(String status) { this.status.set(status); }
    }

    private static void showAlert(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
