package Views;

import Model.Database;
import Model.Payment;
import Utils.Camera;
import Views.ClientView;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.io.File;
import java.sql.ResultSet;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class rentcarView {

    public static Scene getScene(Stage stage, Database database) {

        int clientID = database.loggedUserID;

        // TITLE
        Label title = new Label("Rent a Car");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 30));

        Label subtitle = new Label("Choose a car and select rental duration (in days)");
        subtitle.setFont(Font.font("Segoe UI", 15));

        Button backBtn = new Button("⬅ Back");
        backBtn.setOnAction(e -> stage.setScene(ClientView.getScene(stage, database)));

        HBox topBar = new HBox(10, backBtn, new VBox(title, subtitle));
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(15, 20, 15, 20));

        // TABLE
        TableView<CarRow> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<CarRow, ImageView> photoCol = new TableColumn<>("Photo");
        photoCol.setCellValueFactory(new PropertyValueFactory<>("photo"));
        photoCol.setPrefWidth(180);

        TableColumn<CarRow, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<CarRow, String> brandCol = new TableColumn<>("Brand");
        brandCol.setCellValueFactory(new PropertyValueFactory<>("brand"));

        TableColumn<CarRow, String> modelCol = new TableColumn<>("Model");
        modelCol.setCellValueFactory(new PropertyValueFactory<>("model"));

        TableColumn<CarRow, String> colorCol = new TableColumn<>("Color");
        colorCol.setCellValueFactory(new PropertyValueFactory<>("color"));

        TableColumn<CarRow, Integer> yearCol = new TableColumn<>("Year");
        yearCol.setCellValueFactory(new PropertyValueFactory<>("year"));

        TableColumn<CarRow, Double> priceCol = new TableColumn<>("Price / Day");
        priceCol.setCellValueFactory(new PropertyValueFactory<>("price"));

        table.getColumns().addAll(photoCol, idCol, brandCol, modelCol, colorCol, yearCol, priceCol);

        loadAvailableCars(database, table);

        // RENT CONTROLS
        Label daysLabel = new Label("Days to rent:");
        TextField daysField = new TextField();
        daysField.setPromptText("e.g. 3");

        Button confirmBtn = new Button("Confirm Rent");
        confirmBtn.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));

        Label message = new Label();

        confirmBtn.setOnAction(e -> {
            CarRow selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                message.setText(" Please select a car.");
                return;
            }

            int days;
            try {
                days = Integer.parseInt(daysField.getText().trim());
                if (days <= 0) {
                    message.setText(" Days must be positive.");
                    return;
                }
            } catch (Exception ex) {
                message.setText(" Invalid number of days.");
                return;
            }

            int carID = selected.getId();
            String carName = selected.getBrand() + " " + selected.getModel();
            double totalAmount = selected.getPrice() * days;

            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            String now = LocalDateTime.now().format(fmt);

            try {
                String insert =
                        "INSERT INTO rents (`user`, car, datetime, days, total, status) VALUES (" +
                                clientID + ", " +
                                carID + ", '" +
                                now + "', " +
                                days + ", " +
                                totalAmount + ", " +
                                "0);";

                database.getStatement().executeUpdate(insert);

                ResultSet rs = database.getStatement().executeQuery("SELECT LAST_INSERT_ID() AS rid;");
                rs.next();
                int rentalID = rs.getInt("rid");

                // UPDATE CAR STATUS
                String updateCar = "UPDATE cars SET available = 0 WHERE ID = " + carID + ";";
                database.getStatement().executeUpdate(updateCar);

                //  TAKE RENT PHOTO
                String photoPath = Camera.takePhoto(clientID, "Rent");
                System.out.println("Rent photo saved at: " + photoPath);

                // PREPARE PAYMENT
                Payment payment = new Payment(
                        rentalID,
                        clientID,
                        carID,
                        carName,
                        totalAmount,
                        0
                );

                stage.setScene(PaymentView.getScene(stage, database, payment));

            } catch (Exception ex) {
                ex.printStackTrace();
                message.setText(" Error while renting.");
            }
        });

        HBox controls = new HBox(10, daysLabel, daysField, confirmBtn);
        controls.setAlignment(Pos.CENTER_LEFT);
        controls.setPadding(new Insets(10, 20, 10, 20));

        VBox centerBox = new VBox(10, table, controls, message);
        centerBox.setPadding(new Insets(0, 20, 20, 20));

        BorderPane root = new BorderPane();
        root.setTop(topBar);
        root.setCenter(centerBox);

        return new Scene(root, 1000, 650);
    }


    // LOAD AVAILABLE CARS
    private static void loadAvailableCars(Database database, TableView<CarRow> table) {
        try {
            String sql = "SELECT ID, brand, model, color, year, price, photo FROM cars WHERE available = 1;";
            ResultSet rs = database.getStatement().executeQuery(sql);

            while (rs.next()) {

                String fileName = rs.getString("photo");
                ImageView img;

                File f = new File("carimages/" + fileName);
                if (f.exists()) {
                    img = new ImageView(new Image(f.toURI().toString()));
                } else {
                    img = new ImageView(new Image("https://via.placeholder.com/150"));
                }

                img.setFitWidth(150);
                img.setFitHeight(110);
                img.setPreserveRatio(true);

                table.getItems().add(new CarRow(
                        rs.getInt("ID"),
                        rs.getString("brand"),
                        rs.getString("model"),
                        rs.getString("color"),
                        rs.getInt("year"),
                        rs.getDouble("price"),
                        img
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    // CAR ROW CLASS
    public static class CarRow {
        private int id;
        private String brand;
        private String model;
        private String color;
        private int year;
        private double price;
        private ImageView photo;

        public CarRow(int id, String brand, String model, String color,
                      int year, double price, ImageView photo) {
            this.id = id;
            this.brand = brand;
            this.model = model;
            this.color = color;
            this.year = year;
            this.price = price;
            this.photo = photo;
        }

        public int getId() {
            return id;
        }
        public String getBrand() {
            return brand;
        }
        public String getModel() {
            return model;
        }
        public String getColor() {
            return color;
        }
        public int getYear() {
            return year;
        }
        public double getPrice() {
            return price;
        }
        public ImageView getPhoto() {
            return photo;
        }
    }
}
