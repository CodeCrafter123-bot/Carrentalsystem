package Views;

import Model.Database;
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
import java.time.LocalDateTime;

public class showrentsView {

    public static Scene getscene(Stage stage, Database database) {


        Button backBtn = new Button("⬅ Back");
        backBtn.setOnAction(e -> stage.setScene(AdminView.getScene(stage, database)));

        Label title = new Label("Rental Management");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));

        HBox topBar = new HBox(15, backBtn, title);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(15, 20, 15, 20));
// show all rents using the table
        TableView<RentalRow> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<RentalRow, Integer> idCol = new TableColumn<>("Rental ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("rentalID"));
        idCol.setMaxWidth(120);

        TableColumn<RentalRow, Integer> userCol = new TableColumn<>("User ID");
        userCol.setCellValueFactory(new PropertyValueFactory<>("userID"));

        TableColumn<RentalRow, Integer> carCol = new TableColumn<>("Car ID");
        carCol.setCellValueFactory(new PropertyValueFactory<>("carID"));

        TableColumn<RentalRow, String> carNameCol = new TableColumn<>("Car Name");
        carNameCol.setCellValueFactory(new PropertyValueFactory<>("carName"));

        TableColumn<RentalRow, String> dateCol = new TableColumn<>("Start Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("datetime"));

        TableColumn<RentalRow, Integer> daysCol = new TableColumn<>("Days");
        daysCol.setCellValueFactory(new PropertyValueFactory<>("days"));

        TableColumn<RentalRow, Double> totalCol = new TableColumn<>("Total Price ($)");
        totalCol.setCellValueFactory(new PropertyValueFactory<>("totalPrice"));

        table.getColumns().addAll(idCol, userCol, carCol, carNameCol, dateCol, daysCol, totalCol);

        Label infoLabel = new Label();
        infoLabel.setFont(Font.font("Segoe UI", 13));

    //button that filter the rents between active returned (past)
        Button showActiveBtn = new Button("Show Currently Rented (Not Returned)");
        showActiveBtn.setOnAction(e -> loadActiveRents(database, table, infoLabel));

        Button showAllBtn = new Button("Show All Rentals");
        showAllBtn.setOnAction(e -> loadAllRents(database, table, infoLabel));

        HBox filterButtons = new HBox(10, showActiveBtn, showAllBtn);
        filterButtons.setAlignment(Pos.CENTER_LEFT);
        filterButtons.setPadding(new Insets(0, 20, 10, 20));

 //load all when starting the page
        loadAllRents(database, table, infoLabel);


        table.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(RentalRow item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || item == null) {
                    setStyle("");
                    return;
                }

                try {
                    LocalDateTime start = LocalDateTime.parse(item.getDatetime().replace(" ", "T"));
                    LocalDateTime expectedReturn = start.plusDays(item.getDays());
                    LocalDateTime now = LocalDateTime.now();

                    int availability = getCarAvailability(database, item.getCarID());

                    if (availability == 1) {
                        // Returned
                        setStyle("-fx-background-color: #b7f7c1;"); // GREEN
                    } else {
                        if (now.isAfter(expectedReturn)) {
                            setStyle("-fx-background-color: #ffb3b3;"); // RED (Late)
                        } else {
                            setStyle("-fx-background-color: #ffe5b4;"); // ORANGE (Active)
                        }
                    }

                } catch (Exception e) {
                    setStyle("");
                }
            }
        });

        VBox centerBox = new VBox(15, filterButtons, table, infoLabel);
        centerBox.setPadding(new Insets(20));

        BorderPane root = new BorderPane();
        root.setTop(topBar);
        root.setCenter(centerBox);

        return new Scene(root, 1000, 750);
    }

//check availabilitiy of the cars using the queries
    private static int getCarAvailability(Database database, int carID) {
        try {
            ResultSet rs = database.getStatement().executeQuery(
                    "SELECT available FROM cars WHERE ID = " + carID);
            if (rs.next())
                return rs.getInt("available");
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }
//load all rentals
    private static void loadAllRents(Database database, TableView<RentalRow> table, Label infoLabel) {
        table.getItems().clear();

        try {
            String sql = """
                    SELECT r.ID, r.user, r.car, r.datetime, r.days,
                           c.brand, c.model, c.price
                    FROM rents r
                    JOIN cars c ON r.car = c.ID;
                    """;

            ResultSet rs = database.getStatement().executeQuery(sql);

            int count = 0;

            while (rs.next()) {
                int rentalID = rs.getInt("ID");
                int userID = rs.getInt("user");
                int carID = rs.getInt("car");
                String datetime = rs.getString("datetime");
                int days = rs.getInt("days");
                String carName = rs.getString("brand") + " " + rs.getString("model");
                double pricePerDay = rs.getDouble("price");
                double totalPrice = pricePerDay * days;

                table.getItems().add(new RentalRow(
                        rentalID, userID, carID, carName, datetime, days, totalPrice
                ));

                count++;
            }

            infoLabel.setText(count == 0 ? "No rentals." : "Showing " + count + " rental(s).");

        } catch (Exception e) {
            infoLabel.setText("Error loading rentals.");
            e.printStackTrace();
        }
    }

//load only active rentals
    private static void loadActiveRents(Database database, TableView<RentalRow> table, Label infoLabel) {
        table.getItems().clear();

        try {
            String sql = """
                    SELECT r.ID, r.user, r.car, r.datetime, r.days,
                           c.brand, c.model, c.price
                    FROM rents r
                    JOIN cars c ON r.car = c.ID
                    WHERE c.available = 0;
                    """;

            ResultSet rs = database.getStatement().executeQuery(sql);

            int count = 0;

            while (rs.next()) {
                int rentalID = rs.getInt("ID");
                int userID = rs.getInt("user");
                int carID = rs.getInt("car");
                String datetime = rs.getString("datetime");
                int days = rs.getInt("days");
                String carName = rs.getString("brand") + " " + rs.getString("model");
                double totalPrice = rs.getDouble("price") * days;

                table.getItems().add(new RentalRow(
                        rentalID, userID, carID, carName, datetime, days, totalPrice
                ));

                count++;
            }

            infoLabel.setText(count == 0 ? "No active rentals." : "Showing " + count + " active rental(s).");

        } catch (Exception e) {
            e.printStackTrace();
            infoLabel.setText("Error loading active rentals.");
        }
    }

    public static class RentalRow {
        private int rentalID;
        private int userID;
        private int carID;
        private String carName;
        private String datetime;
        private int days;
        private double totalPrice;

        public RentalRow(int rentalID, int userID, int carID, String carName,
                         String datetime, int days, double totalPrice) {
            this.rentalID = rentalID;
            this.userID = userID;
            this.carID = carID;
            this.carName = carName;
            this.datetime = datetime;
            this.days = days;
            this.totalPrice = totalPrice;
        }

        public int getRentalID() {
            return rentalID;
        }
        public int getUserID() {
            return userID;
        }
        public int getCarID() {
            return carID;
        }
        public String getCarName() {
            return carName;
        }
        public String getDatetime() {
            return datetime;
        }
        public int getDays() {
            return days;
        }
        public double getTotalPrice() {
            return totalPrice;
        }
    }
}
