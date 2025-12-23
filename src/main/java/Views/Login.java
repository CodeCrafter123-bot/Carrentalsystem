package Views;

import Model.Database;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Login {

    public static Scene getScene(Stage stage, Database database) {
//image at top of login
        ImageView logo = new ImageView(new Image("file:src/images/Logo.png"));
        logo.setFitWidth(180);
        logo.setPreserveRatio(true);
//labels  and buttons and textfields

        Label title = new Label("Car Rental System");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 30));
        title.setTextFill(Color.web("#202020"));

        Label subtitle = new Label("Login to your account");
        subtitle.setFont(Font.font("Segoe UI", 15));
        subtitle.setTextFill(Color.web("#555555"));

        TextField emailtxt = new TextField();
        emailtxt.setPromptText("Email");
        styleInput(emailtxt);

        StackPane emailStack = new StackPane(emailtxt);
        emailStack.setPrefWidth(260);
        emailStack.setMinWidth(260);
        emailStack.setMaxWidth(260);
        StackPane.setAlignment(emailtxt, Pos.CENTER_LEFT);
//password with the eye hide features
        PasswordField passwordHidden = new PasswordField();
        passwordHidden.setPromptText("Password");
        styleInput(passwordHidden);

        TextField passwordVisible = new TextField();
        passwordVisible.setPromptText("Password");
        styleInput(passwordVisible);
        passwordVisible.setVisible(false);
        passwordVisible.setManaged(false);
        passwordVisible.textProperty().bindBidirectional(passwordHidden.textProperty());
        Button eyeBtn = new Button("👁");
        eyeBtn.setFocusTraversable(false);
        eyeBtn.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-font-size: 14px;" +
                        "-fx-padding: 0 10 0 0;" +
                        "-fx-cursor: hand;"
        );
        //eye logic

        eyeBtn.setOnAction(e -> {
            boolean showing = passwordVisible.isVisible();
            passwordVisible.setVisible(!showing);
            passwordVisible.setManaged(!showing);
            passwordHidden.setVisible(showing);
            passwordHidden.setManaged(showing);
            eyeBtn.setText(showing ? "👁" : "👁‍🗨");
        });

        StackPane passStack = new StackPane(passwordHidden, passwordVisible, eyeBtn);
        passStack.setPrefWidth(260);
        passStack.setMinWidth(260);
        passStack.setMaxWidth(260);
        StackPane.setAlignment(eyeBtn, Pos.CENTER_RIGHT);
        StackPane.setMargin(eyeBtn, new Insets(0, 12, 0, 0));
        //login button with logic

        Button loginbtn = new Button("Login");
        loginbtn.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 14));
        loginbtn.setPrefWidth(260);
        loginbtn.setStyle(
                "-fx-background-color: #ffffff;" +
                        "-fx-border-color: #b8c0c9;" +
                        "-fx-border-radius: 12;" +
                        "-fx-background-radius: 12;" +
                        "-fx-padding: 10;" +
                        "-fx-text-fill: #2d2d2d;"
        );
        loginbtn.setDefaultButton(true);


        Label message = new Label();
        message.setFont(Font.font("Segoe UI", 13));
        message.setTextFill(Color.web("#333"));

        Label createAcc = new Label("Don't have an account? Create one");
        createAcc.setFont(Font.font("Segoe UI", 13));
        createAcc.setTextFill(Color.web("#1a73e8"));
        createAcc.setOnMouseClicked(e -> stage.setScene(CreateAccount.getScene(stage, database)));

        VBox card = new VBox(18, logo, title, subtitle, emailStack, passStack,
                loginbtn, message, createAcc);
        card.setPadding(new Insets(40, 50, 40, 50));
        card.setAlignment(Pos.CENTER);
        card.setStyle(
                "-fx-background-color: rgba(255,255,255,0.85);" +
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


        loginbtn.setOnAction(e -> {

            String email = emailtxt.getText().trim();
            String pw = passwordHidden.isVisible()
                    ? passwordHidden.getText().trim()
                    : passwordVisible.getText().trim();
//filling all fields
            if (email.isEmpty() || pw.isEmpty()) {
                message.setText("⚠ Please fill all fields.");
                return;
            }
//checking exist of the mail
            try {
                String sql = "SELECT * FROM user WHERE email = ?";
                PreparedStatement stmt = database.getConnection().prepareStatement(sql);
                stmt.setString(1, email);

                ResultSet rs = stmt.executeQuery();

                if (!rs.next()) {
                    message.setText(" Invalid email or password.");
                    return;
                }

                String storedPassword = rs.getString("password");
                //checking if hashed so no need for the method
                if (storedPassword.startsWith("$2a$") ||
                        storedPassword.startsWith("$2b$") ||
                        storedPassword.startsWith("$2y$")) {
//making sure using Bcrypt
                    if (!BCrypt.checkpw(pw, storedPassword)) {
                        message.setText(" Invalid email or password.");
                        return;
                    }

                } else {

                    if (!pw.equals(storedPassword)) {
                        message.setText(" Invalid email or password.");
                        return;
                    }

                    String newHash = BCrypt.hashpw(pw, BCrypt.gensalt(12));
//update the  password
                    PreparedStatement update = database.getConnection().prepareStatement(
                            "UPDATE user SET password = ? WHERE ID = ?"
                    );
                    update.setString(1, newHash);
                    update.setInt(2, rs.getInt("ID"));
                    update.executeUpdate();
                }

                // freeze checking
                if (rs.getInt("isFrozen") == 1) {
                    message.setText(" Your account is frozen. Contact admin.");
                    return;
                }

                // Login success
                database.loggedUserID = rs.getInt("ID");
                int type = rs.getInt("type");

                if (type == 1) {
                    stage.setScene(new AdminView().getScene(stage, database));
                } else {
                    stage.setScene(ClientView.getScene(stage, database));
                }

            } catch (SQLException ex) {
                ex.printStackTrace();
                message.setText(" Database error.");
            }
        });

        return scene;
    }

    // helping
    private static void styleInput(TextField field) {
        field.setPrefWidth(260);
        field.setMinWidth(260);
        field.setStyle(
                "-fx-background-radius: 12;" +
                        "-fx-border-radius: 12;" +
                        "-fx-padding: 10;" +
                        "-fx-background-color: #ffffff;" +
                        "-fx-border-color: #c9cfd6;" +
                        "-fx-font-size: 13px;"
        );
    }
}
