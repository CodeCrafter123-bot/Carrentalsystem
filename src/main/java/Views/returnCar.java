package Views;

import Model.Database;
import Utils.Camera;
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
import java.time.temporal.ChronoUnit;

public class returnCar {

    public static Scene getScene(Stage stage, Database database) {

        int clientID = database.loggedUserID;

        Label title = new Label("Return a Car");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 30));

        Button backBtn = new Button("⬅ Back");
        backBtn.setOnAction(e -> stage.setScene(ClientView.getScene(stage, database)));

        HBox topBar = new HBox(10, backBtn, title);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(15, 20, 15, 20));

        // TABLE
        TableView<RentRow> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<RentRow, Integer> idCol = new TableColumn<>("Rent ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("rentID"));

        TableColumn<RentRow, String> carCol = new TableColumn<>("Car");
        carCol.setCellValueFactory(new PropertyValueFactory<>("carName"));

        TableColumn<RentRow, String> startCol = new TableColumn<>("Start Date");
        startCol.setCellValueFactory(new PropertyValueFactory<>("start"));

        TableColumn<RentRow, Integer> daysCol = new TableColumn<>("Days");
        daysCol.setCellValueFactory(new PropertyValueFactory<>("days"));

        TableColumn<RentRow, Double> totalCol = new TableColumn<>("Total ($)");
        totalCol.setCellValueFactory(new PropertyValueFactory<>("total"));

        table.getColumns().addAll(idCol, carCol, startCol, daysCol, totalCol);

        loadActiveRents(database, table, clientID);

        // CALC BOX
        Label carLbl = new Label("Car: -");
        Label expLbl = new Label("Expected Return: -");
        Label nowLbl = new Label("Now: -");
        Label delayLbl = new Label("Delay: -");
        Label fineLbl = new Label("Fine: -");
        Label finalLbl = new Label("Final Amount: -");

        finalLbl.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        finalLbl.setStyle("-fx-text-fill: #b30000;");

        VBox calcBox = new VBox(8, carLbl, expLbl, nowLbl, delayLbl, fineLbl, finalLbl);
        calcBox.setPadding(new Insets(15));
        calcBox.setVisible(false);

        // STORED CALCULATIONS
        final long[] delayStore = {0};
        final double[] fineStore = {0};
        final double[] finalCostStore = {0};

        // TABLE CLICK EVENT
        table.setOnMouseClicked(e -> {

            RentRow r = table.getSelectionModel().getSelectedItem();
            if (r == null) return;

            calcBox.setVisible(true);

            LocalDateTime startTime = r.getStartDateTime();
            int expectedDays = r.getDays();
            LocalDateTime expectedReturn = startTime.plusDays(expectedDays);
            LocalDateTime now = LocalDateTime.now();

            long passedDays = ChronoUnit.DAYS.between(startTime.toLocalDate(), now.toLocalDate());
            long delayedDays = Math.max(0, passedDays - expectedDays);

            double fine = delayedDays * 5; // $5 fine per extra day
            double finalCost = r.getTotal() + fine;

            delayStore[0] = delayedDays;
            fineStore[0] = fine;
            finalCostStore[0] = finalCost;

            carLbl.setText("Car: " + r.getCarName());
            expLbl.setText("Expected Return: " + expectedReturn.toLocalDate());
            nowLbl.setText("Now: " + now.toLocalDate());
            delayLbl.setText("Delay: " + delayedDays + " day(s)");
            fineLbl.setText("Fine: " + fine + " $");
            finalLbl.setText("Final Amount: " + finalCost + " $");
        });

        // CONFIRM BUTTON
        Button confirmBtn = new Button("Confirm Return");
        confirmBtn.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        confirmBtn.setStyle("-fx-background-color: #0275d8; -fx-text-fill: white;");

        confirmBtn.setOnAction(e -> {

            RentRow r = table.getSelectionModel().getSelectedItem();
            if (r == null) { showAlert("Select a car first."); return; }

            try {

                // Take return photo

                String photoPath = Camera.takePhoto(clientID, "Return");

                if (photoPath != null)
                    System.out.println("Return photo saved at: " + photoPath);

               //update the rent table
                database.getStatement().executeUpdate(
                        "UPDATE rents SET status=1 WHERE ID=" + r.getRentID()
                );

                // update the car available
                database.getStatement().executeUpdate(
                        "UPDATE cars SET available=1 WHERE ID=" + r.getCarID()
                );

                showAlert("Car returned successfully!");

                // refresh
                table.getItems().clear();
                loadActiveRents(database, table, clientID);
                calcBox.setVisible(false);

            } catch (Exception ex) {
                ex.printStackTrace();
                showAlert("Error returning car.");
            }
        });

        VBox center = new VBox(15, table, calcBox, confirmBtn);
        center.setPadding(new Insets(20));

        BorderPane root = new BorderPane();
        root.setTop(topBar);
        root.setCenter(center);

        return new Scene(root, 1000, 750);
    }

    // helping functions
    // load the active rents
    private static void loadActiveRents(Database database, TableView<RentRow> table, int clientID) {
        try {
            String sql = """
                    SELECT r.ID AS rid, r.datetime, r.days, r.total,
                           c.ID AS cid, c.brand, c.model
                    FROM rents r
                    JOIN cars c ON r.car = c.ID
                    WHERE r.user = %d AND r.status = 0;
                    """.formatted(clientID);

            ResultSet rs = database.getStatement().executeQuery(sql);

            while (rs.next()) {
                String carName = rs.getString("brand") + " " + rs.getString("model");

                table.getItems().add(new RentRow(
                        rs.getInt("rid"),
                        rs.getInt("cid"),
                        carName,
                        rs.getString("datetime"),
                        rs.getInt("days"),
                        rs.getDouble("total")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static class RentRow {
        private final int rentID;
        private final int carID;
        private final String carName;
        private final LocalDateTime start;
        private final int days;
        private final double total;

        public RentRow(int rentID, int carID, String carName,
                       String datetime, int days, double total) {

            this.rentID = rentID;
            this.carID = carID;
            this.carName = carName;
            this.start = LocalDateTime.parse(datetime.replace(" ", "T"));
            this.days = days;
            this.total = total;
        }

        public int getRentID() { return rentID; }
        public int getCarID() { return carID; }
        public String getCarName() { return carName; }
        public String getStart() { return start.toString(); }
        public LocalDateTime getStartDateTime() { return start; }
        public int getDays() { return days; }
        public double getTotal() { return total; }
    }

    private static void showAlert(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK);
        a.showAndWait();
    }
}
