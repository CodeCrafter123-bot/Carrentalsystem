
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
import javafx.stage.FileChooser;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Optional;

import java.sql.ResultSet;

public class AdminPayments {

    public static Scene getScene(Stage stage, Database database) {
        //buttons and  labels
        Button backBtn = new Button("⬅ Back");
        backBtn.setOnAction(e -> stage.setScene(AdminView.getScene(stage, database)));
        Label title = new Label("All Payments");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        HBox topBar = new HBox(15, backBtn, title);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(15, 20, 15, 20));
        //table view for showing all payments
        TableView<AdminPaymentRow> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        TableColumn<AdminPaymentRow, Integer> idCol = new TableColumn<>("Payment ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        idCol.setMaxWidth(120);
        TableColumn<AdminPaymentRow, Integer> rentalCol = new TableColumn<>("Rental ID");
        rentalCol.setCellValueFactory(new PropertyValueFactory<>("rental"));
        TableColumn<AdminPaymentRow, Integer> userCol = new TableColumn<>("User ID");
        userCol.setCellValueFactory(new PropertyValueFactory<>("user"));
        TableColumn<AdminPaymentRow, String> carCol = new TableColumn<>("Car");
        carCol.setCellValueFactory(new PropertyValueFactory<>("car"));
        TableColumn<AdminPaymentRow, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("date"));
        TableColumn<AdminPaymentRow, Double> totalCol = new TableColumn<>("Total");
        totalCol.setCellValueFactory(new PropertyValueFactory<>("total"));
        TableColumn<AdminPaymentRow, Double> paidCol = new TableColumn<>("Paid");
        paidCol.setCellValueFactory(new PropertyValueFactory<>("paid"));
        TableColumn<AdminPaymentRow, Double> remainCol = new TableColumn<>("Remaining");
        remainCol.setCellValueFactory(new PropertyValueFactory<>("remaining"));
        table.getColumns().addAll(idCol, rentalCol, userCol, carCol, dateCol, totalCol, paidCol, remainCol);
        Label infoLabel = new Label();
        infoLabel.setFont(Font.font("Segoe UI", 13));
        //function that load payments from the database
        loadPayments(database, table, infoLabel);
        //generating reports
        Button reportBtn = new Button("📄 Generate Report");
        reportBtn.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        reportBtn.setOnAction(e -> {
            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("Generate Payment Report");
            dialog.setHeaderText("Enter Payment ID");
            dialog.setContentText("Payment ID:");
            Optional<String> result = dialog.showAndWait();
            if (!result.isPresent()) {
                return; // user cancelled
            }
            String input = result.get().trim();
            if (input.isEmpty()) {
                showAlert(Alert.AlertType.ERROR, "Invalid Input", "Payment ID cannot be empty.");
                return;
            }

            int paymentId;
            try {
                paymentId = Integer.parseInt(input);
            } catch (NumberFormatException ex) {
                showAlert(Alert.AlertType.ERROR, "Invalid Input", "Payment ID must be a number.");
                return;
            }

            // check if exist in the database
            try {
                String sql = "SELECT Payment_ID, Rental_ID, User_ID, Car_ID, CarName, PaymentDate, " +
                        "TotalAmount, AmountPaid, RemainingAmount " +
                        "FROM Payments WHERE Payment_ID = " + paymentId + ";";
                ResultSet rs = database.getStatement().executeQuery(sql);
                if (!rs.next()) {
                    showAlert(Alert.AlertType.ERROR, "Not Found",
                            "No payment found with ID: " + paymentId);
                    return;
                }

                // take it from the database
                int paymentID    = rs.getInt("Payment_ID");
                int rentalID     = rs.getInt("Rental_ID");
                int userID       = rs.getInt("User_ID");
                int carID        = rs.getInt("Car_ID");
                String carName   = rs.getString("CarName");
                String date      = rs.getString("PaymentDate");
                double total     = rs.getDouble("TotalAmount");
                double paid      = rs.getDouble("AmountPaid");
                double remaining = rs.getDouble("RemainingAmount");

                // asking where to save
                FileChooser fileChooser = new FileChooser();
                fileChooser.setTitle("Save Payment Report");
                fileChooser.getExtensionFilters().add(
                        new FileChooser.ExtensionFilter("CSV Files", "*.csv")
                );
                fileChooser.setInitialFileName("payment_" + paymentID + ".csv");

                File file = fileChooser.showSaveDialog(stage);
                if (file == null) {
                    // user closed without saving
                    return;
                }

                // write the file
                try (FileWriter writer = new FileWriter(file)) {
                    //header of the file (row )
                    writer.write("Payment_ID,Rental_ID,User_ID,Car_ID,CarName,PaymentDate,TotalAmount,AmountPaid,RemainingAmount\n");

                    //data of the file according to the database
                    writer.write(
                            paymentID + "," +
                                    rentalID + "," +
                                    userID + "," +
                                    carID + "," +
                                    "\"" + carName.replace("\"", "\"\"") + "\"," +
                                    date + "," +
                                    total + "," +
                                    paid + "," +
                                    remaining + "\n"
                    );

                    writer.flush();//forces the data to be written and not saved at the buffer


                    //showing success alert
                    showAlert(
                            Alert.AlertType.INFORMATION,
                            "Report Generated",
                            "CSV report saved to:\n" + file.getAbsolutePath()
                    );

                } catch (IOException ioEx) {
                    ioEx.printStackTrace();
                    showAlert(Alert.AlertType.ERROR, "File Error",
                            "Could not write to file:\n" + ioEx.getMessage());
                }

            } catch (Exception ex) {
                ex.printStackTrace();
                showAlert(Alert.AlertType.ERROR, "Database Error",
                        "Error while fetching payment from database.");
            }
        });
        Button reportAllBtn = new Button("📄 Generate All Payments");
        reportAllBtn.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));

        Button reportRangeBtn = new Button("📅 Generate by Date Range");
        reportRangeBtn.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        reportAllBtn.setOnAction(e -> {
            // saving(all reports) logic with the action

            try {
                String sql = "SELECT * FROM Payments;";
                ResultSet rs = database.getStatement().executeQuery(sql);


                FileChooser fc = new FileChooser();
                fc.setTitle("Save All Payments Report");
                fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));
                fc.setInitialFileName("all_payments.csv");

                File file = fc.showSaveDialog(stage);
                if (file == null) return;

                try (FileWriter writer = new FileWriter(file)) {
                    writer.write("Payment_ID,Rental_ID,User_ID,Car_ID,CarName,PaymentDate,TotalAmount,AmountPaid,RemainingAmount\n");

                    int count = 0;
                    while (rs.next()) {
                        writer.write(
                                rs.getInt("Payment_ID") + "," +
                                        rs.getInt("Rental_ID") + "," +
                                        rs.getInt("User_ID") + "," +
                                        rs.getInt("Car_ID") + "," +
                                        "\"" + rs.getString("CarName").replace("\"", "\"\"") + "\"," +
                                        rs.getString("PaymentDate") + "," +
                                        rs.getDouble("TotalAmount") + "," +
                                        rs.getDouble("AmountPaid") + "," +
                                        rs.getDouble("RemainingAmount") + "\n"
                        );
                        count++;
                    }

                    showAlert(Alert.AlertType.INFORMATION,
                            "Report Generated",
                            "All payments (" + count + ") exported successfully.\nSaved at:\n" + file.getAbsolutePath());

                } catch (IOException ex) {
                    ex.printStackTrace();
                    showAlert(Alert.AlertType.ERROR, "File Error", "Could not write to file.");
                }

            } catch (Exception ex) {
                ex.printStackTrace();
                showAlert(Alert.AlertType.ERROR, "Database Error", "Could not load payments.");
            }

        });
        //saving (specific range ) using queries
        reportRangeBtn.setOnAction(e -> {


            Dialog<ButtonType> dialog = new Dialog<>();
            dialog.setTitle("Generate Report (Date Range)");

            DatePicker startPicker = new DatePicker();
            DatePicker endPicker = new DatePicker();

            GridPane grid = new GridPane();
            grid.setHgap(10);
            grid.setVgap(10);

            grid.add(new Label("Start Date:"), 0, 0);
            grid.add(startPicker, 1, 0);
            grid.add(new Label("End Date:"), 0, 1);
            grid.add(endPicker, 1, 1);

            dialog.getDialogPane().setContent(grid);
            dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

            dialog.showAndWait();

            if (startPicker.getValue() == null || endPicker.getValue() == null) {
                showAlert(Alert.AlertType.ERROR, "Missing Dates", "Both dates must be selected.");
                return;
            }

            String start = startPicker.getValue().toString();
            String end = endPicker.getValue().toString();

            try {
                String sql =
                        "SELECT * FROM Payments WHERE PaymentDate BETWEEN '" + start + "' AND '" + end + "';";
                ResultSet rs = database.getStatement().executeQuery(sql);

                // same logic
                FileChooser fc = new FileChooser();
                fc.setTitle("Save Date Range Report");
                fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));
                fc.setInitialFileName("payments_" + start + "_to_" + end + ".csv");

                File file = fc.showSaveDialog(stage);
                if (file == null) return;

                try (FileWriter writer = new FileWriter(file)) {
                    writer.write("Payment_ID,Rental_ID,User_ID,Car_ID,CarName,PaymentDate,TotalAmount,AmountPaid,RemainingAmount\n");

                    int count = 0;
                    while (rs.next()) {
                        writer.write(
                                rs.getInt("Payment_ID") + "," +
                                        rs.getInt("Rental_ID") + "," +
                                        rs.getInt("User_ID") + "," +
                                        rs.getInt("Car_ID") + "," +
                                        "\"" + rs.getString("CarName").replace("\"", "\"\"") + "\"," +
                                        rs.getString("PaymentDate") + "," +
                                        rs.getDouble("TotalAmount") + "," +
                                        rs.getDouble("AmountPaid") + "," +
                                        rs.getDouble("RemainingAmount") + "\n"
                        );
                        count++;
                    }

                    showAlert(Alert.AlertType.INFORMATION,
                            "Report Generated",
                            "Payments between " + start + " and " + end +
                                    " (" + count + " rows) exported successfully.\nSaved at:\n" +
                                    file.getAbsolutePath());

                } catch (IOException ex) {
                    ex.printStackTrace();
                    showAlert(Alert.AlertType.ERROR, "File Error", "Could not write file.");
                }

            } catch (Exception ex) {
                ex.printStackTrace();
                showAlert(Alert.AlertType.ERROR, "Database Error", "Could not load payments.");
            }

        });



        VBox centerBox = new VBox(15, table, infoLabel, reportBtn, reportAllBtn, reportRangeBtn);

        centerBox.setPadding(new Insets(20));
        centerBox.setAlignment(Pos.CENTER);

        BorderPane root = new BorderPane();
        root.setTop(topBar);
        root.setCenter(centerBox);

        return new Scene(root, 1000, 750);


    }

    //helping functions
    private static void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }


    private static void loadPayments(Database database, TableView<AdminPaymentRow> table, Label infoLabel) {
        try {
            String sql =
                    "SELECT Payment_ID, Rental_ID, User_ID, Car_ID, CarName, PaymentDate, " +
                            "TotalAmount, AmountPaid, RemainingAmount FROM Payments;";

            ResultSet rs = database.getStatement().executeQuery(sql);

            int count = 0;

            while (rs.next()) {
                table.getItems().add(new AdminPaymentRow(
                        rs.getInt("Payment_ID"),
                        rs.getInt("Rental_ID"),
                        rs.getInt("User_ID"),
                        rs.getString("CarName"),
                        rs.getString("PaymentDate"),
                        rs.getDouble("TotalAmount"),
                        rs.getDouble("AmountPaid"),
                        rs.getDouble("RemainingAmount")
                ));
                count++;
            }

            if (count == 0) infoLabel.setText("No payments found.");
            else infoLabel.setText("Loaded " + count + " payment(s).");

        } catch (Exception e) {
            e.printStackTrace();
            infoLabel.setText("Error loading payments.");
        }
    }


    public static class AdminPaymentRow {
        private int id;
        private int rental;
        private int user;
        private String car;
        private String date;
        private double total;
        private double paid;
        private double remaining;

        public AdminPaymentRow(int id, int rental, int user, String car, String date,
                               double total, double paid, double remaining) {
            this.id = id;
            this.rental = rental;
            this.user = user;
            this.car = car;
            this.date = date;
            this.total = total;
            this.paid = paid;
            this.remaining = remaining;
        }

        public int getId() {
            return id;
        }
        public int getRental() {
            return rental;
        }
        public int getUser() {
            return user;
        }
        public String getCar() {
            return car;
        }
        public String getDate() {
            return date;
        }
        public double getTotal() {
            return total;
        }
        public double getPaid() {
            return paid;
        }
        public double getRemaining() {
            return remaining;
        }
    }
}
