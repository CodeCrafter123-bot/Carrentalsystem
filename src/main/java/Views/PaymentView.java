package Views;

import Model.Database;
import Model.Payment;
import Utils.Camera;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.sql.ResultSet;
import java.time.LocalDate;

public class PaymentView {

    public static Scene getScene(Stage stage, Database database, Payment payment) {

        Button backBtn = new Button("⬅ Back");
        backBtn.setOnAction(e -> stage.setScene(rentcarView.getScene(stage, database)));

        Label title = new Label("Confirm Payment");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));

        HBox topBar = new HBox(15, backBtn, title);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(15, 20, 15, 20));

        // ===========================
        // GET LOYALTY POINTS
        // ===========================
        int loyaltyPoints = 0;
        double discountPercent = 0;

        try {
            String lpSQL = "SELECT loyaltyPoints FROM user WHERE ID = " + payment.getUserID();
            ResultSet rs = database.getStatement().executeQuery(lpSQL);
            if (rs.next()) {
                loyaltyPoints = rs.getInt("loyaltyPoints");
            }
        } catch (Exception ignored) {}

        // Discount system
        if (loyaltyPoints >= 300) discountPercent = 0.15;
        else if (loyaltyPoints >= 150) discountPercent = 0.10;
        else if (loyaltyPoints >= 50) discountPercent = 0.05;

        double discountAmount = payment.getTotalAmount() * discountPercent;
        double discountedTotal = payment.getTotalAmount() - discountAmount;

        // ===========================
        // SUMMARY BOX
        // ===========================
        Label userLabel = new Label("User ID: " + payment.getUserID());
        Label rentalLabel = new Label("Rental ID: " + payment.getRentalID());
        Label carLabel = new Label("Car: " + payment.getCarName());
        Label pointsLabel = new Label("Loyalty Points: " + loyaltyPoints);
        pointsLabel.setTextFill(Color.DARKGREEN);

        Label discountLabel = new Label("Discount Applied: " + (discountPercent * 100) + "%");
        discountLabel.setTextFill(Color.DARKBLUE);

        Label totalLabel = new Label("Final Amount: $" + String.format("%.2f", discountedTotal));

        VBox summaryBox = new VBox(8, userLabel, rentalLabel, carLabel,
                pointsLabel, discountLabel, totalLabel);

        summaryBox.setPadding(new Insets(15));
        summaryBox.setStyle(
                "-fx-background-color: #f5f5f5;" +
                        "-fx-background-radius: 12;" +
                        "-fx-border-color: #dddddd;" +
                        "-fx-border-radius: 12;"
        );

        // ===========================
        // PAYMENT INPUTS
        // ===========================
        DatePicker datePicker = new DatePicker(LocalDate.now());

        TextField amountPaidField = new TextField();
        amountPaidField.setPromptText("Enter amount paid");

        Label remainingLabel = new Label("Remaining: $" + String.format("%.2f", discountedTotal));

        amountPaidField.textProperty().addListener((obs, oldV, newV) -> {
            try {
                double paid = Double.parseDouble(newV.trim());
                double remaining = discountedTotal - paid;
                remainingLabel.setText("Remaining: $" + String.format("%.2f", remaining));
                remainingLabel.setTextFill(Color.BLACK);
            } catch (Exception ex) {
                remainingLabel.setText("Remaining: -");
                remainingLabel.setTextFill(Color.RED);
            }
        });

        Label messageLabel = new Label("");

        Button confirmBtn = new Button("Confirm Payment");
        confirmBtn.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        confirmBtn.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white;");

        Button cancelBtn = new Button("Cancel");
        cancelBtn.setFont(Font.font("Segoe UI", 14));
        cancelBtn.setOnAction(e -> stage.setScene(rentcarView.getScene(stage, database)));

        HBox buttons = new HBox(10, confirmBtn, cancelBtn);
        buttons.setAlignment(Pos.CENTER_RIGHT);

        // ===========================
        // CONFIRM PAYMENT LOGIC
        // ===========================
        confirmBtn.setOnAction(e -> {
            try {
                if (datePicker.getValue() == null) {
                    messageLabel.setText("⚠ Please select a valid date.");
                    messageLabel.setTextFill(Color.RED);
                    playErrorTone();
                    return;
                }

                double paid = Double.parseDouble(amountPaidField.getText().trim());
                if (paid < 0) {
                    messageLabel.setText("⚠ Amount cannot be negative.");
                    messageLabel.setTextFill(Color.RED);
                    playErrorTone();
                    return;
                }

                double remaining = discountedTotal - paid;
                if (remaining < 0) {
                    messageLabel.setText("⚠ Cannot pay more than total.");
                    messageLabel.setTextFill(Color.RED);
                    playErrorTone();
                    return;
                }


                // 📸 TAKE PAYMENT PHOTO

                String photoPath = Camera.takePhoto(payment.getUserID(), "Payment");
                if (photoPath != null)
                    System.out.println("📷 Payment photo saved: " + photoPath);


                // Saving the payment to database

                String sql = "INSERT INTO Payments " +
                        "(Rental_ID, User_ID, Car_ID, CarName, PaymentDate, TotalAmount, DiscountApplied, AmountPaid, RemainingAmount) " +
                        "VALUES (" +
                        payment.getRentalID() + ", " +
                        payment.getUserID() + ", " +
                        payment.getCarID() + ", '" +
                        payment.getCarName() + "', '" +
                        datePicker.getValue() + "', " +
                        discountedTotal + ", " +
                        discountAmount + ", " +
                        paid + ", " +
                        remaining + ");";

                database.getStatement().executeUpdate(sql);

                messageLabel.setText("✔ Payment saved successfully!");
                messageLabel.setTextFill(Color.GREEN);
                playSuccessTone();

                amountPaidField.clear();
                datePicker.setValue(LocalDate.now());
                remainingLabel.setText("Remaining: $" + String.format("%.2f", discountedTotal));

                confirmBtn.setDisable(true);

            } catch (NumberFormatException ex) {
                messageLabel.setText(" Invalid amount.");
                messageLabel.setTextFill(Color.RED);
                playErrorTone();
            } catch (Exception ex) {
                messageLabel.setText(" Error saving payment.");
                messageLabel.setTextFill(Color.RED);
                playErrorTone();
                ex.printStackTrace();
            }
        });

        VBox center = new VBox(15,
                summaryBox,
                new HBox(10, new Label("Payment Date:"), datePicker),
                new HBox(10, new Label("Amount Paid:"), amountPaidField),
                remainingLabel,
                messageLabel,
                buttons
        );
        center.setPadding(new Insets(20));

        BorderPane root = new BorderPane();
        root.setTop(topBar);
        root.setCenter(center);

        return new Scene(root, 1000, 750);
    }

    // ===========================
    // SOUND EFFECTS
    // ===========================
    private static void playSuccessTone() {
        playTone(700, 120);
    }

    private static void playErrorTone() {
        playTone(350, 150);
    }

    private static void playTone(double freq, int durationMs) {
        try {
            float sampleRate = 44100;
            byte[] buf = new byte[1];

            javax.sound.sampled.AudioFormat af =
                    new javax.sound.sampled.AudioFormat(sampleRate, 8, 1, true, false);

            javax.sound.sampled.SourceDataLine sdl =
                    javax.sound.sampled.AudioSystem.getSourceDataLine(af);

            sdl.open(af);
            sdl.start();

            for (int i = 0; i < durationMs * (sampleRate / 1000); i++) {
                double angle = i / (sampleRate / freq) * 2.0 * Math.PI;
                buf[0] = (byte) (Math.sin(angle) * 127f);
                sdl.write(buf, 0, 1);
            }

            sdl.drain();
            sdl.stop();
            sdl.close();

        } catch (Exception ignored) {}
    }
}
