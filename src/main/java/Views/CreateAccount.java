package Views;

import Model.Database;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class CreateAccount {

    public static Scene getScene(Stage stage, Database database) {

        ImageView logo = new ImageView(new Image("file:src/images/Logo.png"));
        logo.setFitWidth(180);
        logo.setPreserveRatio(true);

        Label title = new Label("Create Account");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        title.setTextFill(Color.web("#202020"));

        Label subtitle = new Label("Register as a new client");
        subtitle.setFont(Font.font("Segoe UI", 15));
        subtitle.setTextFill(Color.web("#555555"));

        TextField firstName = new TextField(); firstName.setPromptText("First name");
        TextField lastName  = new TextField(); lastName.setPromptText("Last name");
        TextField email     = new TextField(); email.setPromptText("Email");
        TextField phone     = new TextField(); phone.setPromptText("Phone number");

        PasswordField password = new PasswordField(); password.setPromptText("Password");
        PasswordField confirm  = new PasswordField(); confirm.setPromptText("Confirm password");

        styleInput(firstName);
        styleInput(lastName);
        styleInput(email);
        styleInput(phone);
        styleInput(password);
        styleInput(confirm);

        Button createBtn = new Button("Create Account");
        createBtn.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 14));
        createBtn.setPrefWidth(260);
        createBtn.setStyle(
                "-fx-background-color: #ffffff;" +
                        "-fx-border-color: #b8c0c9;" +
                        "-fx-border-radius: 12;" +
                        "-fx-background-radius: 12;" +
                        "-fx-padding: 10;" +
                        "-fx-text-fill: #2d2d2d;"
        );

        Label message = new Label();
        message.setFont(Font.font("Segoe UI", 13));
        message.setTextFill(Color.web("#333"));

        Label goLogin = new Label("Already have an account? Login");
        goLogin.setFont(Font.font("Segoe UI", 13));
        goLogin.setTextFill(Color.web("#1a73e8"));
        goLogin.setOnMouseClicked(e -> stage.setScene(new Login().getScene(stage, database)));

        VBox card = new VBox(15, logo, title, subtitle,
                firstName, lastName, email, phone,
                password, confirm,
                createBtn, message, goLogin);
        card.setPadding(new Insets(30, 50, 30, 50));
        card.setAlignment(Pos.CENTER);
        card.setStyle(
                "-fx-background-color: rgba(255,255,255,0.9);" +
                        "-fx-background-radius: 18;" +
                        "-fx-border-radius: 18;" +
                        "-fx-border-color: #d4d7db;" +
                        "-fx-border-width: 1;"
        );
        card.setEffect(new DropShadow(20, Color.rgb(0, 0, 0, 0.15)));

        StackPane root = new StackPane(card);
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: linear-gradient(to bottom right, #eef3f7, #d6dde4);");

        Scene scene = new Scene(root, 1000, 750);
//create logic
        createBtn.setOnAction(e -> {
            String f = firstName.getText().trim();
            String l = lastName.getText().trim();
            String em = email.getText().trim();
            String ph = phone.getText().trim();
            String pw = password.getText().trim();
            String cpw = confirm.getText().trim();
//nothing is empty
            if (f.isEmpty() || l.isEmpty() || em.isEmpty() || ph.isEmpty() || pw.isEmpty() || cpw.isEmpty()) {
                message.setText(" Please fill all fields.");
                return;
            }
            //password matches
            if (!pw.equals(cpw)) {
                message.setText(" Passwords do not match.");
                return;
            }

            try {
                // if email exists
                String checkQuery = "SELECT ID FROM user WHERE email = ?";
                PreparedStatement checkStmt = database.getConnection().prepareStatement(checkQuery);
                checkStmt.setString(1, em);
                ResultSet rsCheck = checkStmt.executeQuery();

                if (rsCheck.next()) {
                    message.setText(" Email already exists.");
                    return;
                }

                // hashing password s
                String hashedPassword = BCrypt.hashpw(pw, BCrypt.gensalt(12));

                // adding the new user witht type = 0 since client
                String insertQuery =
                        "INSERT INTO user (firstname, lastname, email, phoneNumber, password, type) " +
                                "VALUES (?, ?, ?, ?, ?, 0)";

                PreparedStatement insertStmt = database.getConnection().prepareStatement(insertQuery);
                insertStmt.setString(1, f);
                insertStmt.setString(2, l);
                insertStmt.setString(3, em);
                insertStmt.setString(4, ph);
                insertStmt.setString(5, hashedPassword);

                insertStmt.executeUpdate();

                // === Get new ID ===
                String selectQuery = "SELECT ID FROM user WHERE email = ?";
                PreparedStatement selectStmt = database.getConnection().prepareStatement(selectQuery);
                selectStmt.setString(1, em);
                ResultSet rs = selectStmt.executeQuery();

                if (rs.next()) {
                    int newID = rs.getInt("ID");
                    database.loggedUserID = newID;
                    System.out.println("New user created, ID = " + newID);

                    stage.setScene(ClientView.getScene(stage, database));

                } else {
                    message.setText(" Error retrieving new account.");
                }

            } catch (SQLException ex) {
                ex.printStackTrace();
                message.setText(" Database error.");
            }
        });

        return scene;
    }

    private static void styleInput(TextField field) {
        field.setPrefWidth(260);
        field.setStyle(
                "-fx-background-radius: 12;" +
                        "-fx-border-radius: 12;" +
                        "-fx-padding: 8;" +
                        "-fx-background-color: #ffffff;" +
                        "-fx-border-color: #c9cfd6;" +
                        "-fx-font-size: 13px;"
        );
    }
}
