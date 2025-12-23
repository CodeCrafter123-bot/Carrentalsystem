package Views;

import Model.Database;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class EditProfileView {

    public static Scene getScene(Stage stage, Database database) {

        int clientID = database.loggedUserID;
        Button backBtn = new Button("⬅ Back");
        backBtn.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        backBtn.setPrefWidth(90);
        backBtn.setStyle(
                "-fx-background-color: #ffffff;" +
                        "-fx-border-color: #b8c0c9;" +
                        "-fx-border-radius: 10;" +
                        "-fx-background-radius: 10;" +
                        "-fx-text-fill: #2b2b2b;" +
                        "-fx-padding: 6;"
        );

        backBtn.setOnAction(e -> {
            try {
                String sql = "SELECT Type FROM user WHERE ID = ?";
                PreparedStatement stmt = database.getConnection().prepareStatement(sql);
                stmt.setInt(1, clientID);
                ResultSet rs = stmt.executeQuery();

                if (rs.next()) {
                    int type = rs.getInt("Type");
                    if (type == 1) stage.setScene(new AdminView().getScene(stage, database));
                    else stage.setScene(ClientView.getScene(stage, database));
                }

            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });


        Label title = new Label("Edit Profile");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));

        Label subtitle = new Label("Update your personal information");
        subtitle.setFont(Font.font("Segoe UI", 15));
        subtitle.setTextFill(Color.web("#555555"));
        TextField firstName = new TextField();
        TextField lastName = new TextField();
        TextField email = new TextField();
        TextField phone = new TextField();
        PasswordField password = new PasswordField();

        styleInput(firstName);
        styleInput(lastName);
        styleInput(email);
        styleInput(phone);
        styleInput(password);

        firstName.setPromptText("First Name");
        lastName.setPromptText("Last Name");
        email.setPromptText("Email");
        phone.setPromptText("Phone");
        password.setPromptText("New Password (Optional)");

        // getting old info of the user from database through a function
        loadUserInfo(database, clientID, firstName, lastName, email, phone);

        //saving with logic
        Button saveBtn = new Button("Save Changes");
        saveBtn.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        saveBtn.setPrefWidth(220);
        saveBtn.setStyle("-fx-background-color: #3f51b5; -fx-text-fill: white; -fx-background-radius: 10;");

        Label msg = new Label();
        msg.setFont(Font.font("Segoe UI", 14));
        msg.setTextFill(Color.web("#d32f2f"));

        saveBtn.setOnAction(e -> {
            String fn = firstName.getText().trim();
            String ln = lastName.getText().trim();
            String em = email.getText().trim();
            String ph = phone.getText().trim();
            String pw = password.getText().trim();
//some validation
            if (fn.isEmpty() || ln.isEmpty() || em.isEmpty() || ph.isEmpty()) {
                msg.setText("⚠ All fields except password are required.");
                return;
            }

            try {
                PreparedStatement stmt;

                 //updating info without password since to be hashed
                if (pw.isEmpty()) {

                    String sql = "UPDATE user SET firstname=?, lastname=?, email=?, phoneNumber=? WHERE ID=?";
                    stmt = database.getConnection().prepareStatement(sql);

                    stmt.setString(1, fn);
                    stmt.setString(2, ln);
                    stmt.setString(3, em);
                    stmt.setString(4, ph);
                    stmt.setInt(5, clientID);

                } else {

                    // hashing pass
                    String hashed = BCrypt.hashpw(pw, BCrypt.gensalt(12));

                    String sql = "UPDATE user SET firstname=?, lastname=?, email=?, phoneNumber=?, password=? WHERE ID=?";
                    stmt = database.getConnection().prepareStatement(sql);

                    stmt.setString(1, fn);
                    stmt.setString(2, ln);
                    stmt.setString(3, em);
                    stmt.setString(4, ph);
                    stmt.setString(5, hashed); // hashed password
                    stmt.setInt(6, clientID);
                }

                stmt.executeUpdate();
                msg.setTextFill(Color.web("#2e7d32"));
                msg.setText("✔ Profile updated successfully!");

            } catch (SQLException ex) {
                ex.printStackTrace();
                msg.setText("❌ Error updating profile.");
            }
        });
        VBox card = new VBox(
                20,
                backBtn,
                title,
                subtitle,
                firstName,
                lastName,
                email,
                phone,
                password,
                saveBtn,
                msg
        );
        card.setPadding(new Insets(30));
        card.setAlignment(Pos.TOP_LEFT);
        card.setStyle(
                "-fx-background-color: rgba(255,255,255,0.9);" +
                        "-fx-background-radius: 18;" +
                        "-fx-border-radius: 18;" +
                        "-fx-border-color: #d4d7db;" +
                        "-fx-border-width: 1;"
        );
        card.setEffect(new DropShadow(20, Color.rgb(0,0,0,0.15)));

        // ===== ROOT =====
        StackPane root = new StackPane(card);
        root.setStyle("-fx-background-color: linear-gradient(to bottom right, #eef3f7, #d6dde4);");

        return new Scene(root, 1000, 750);
    }


    // helping functions
    private static void loadUserInfo(Database db, int userID,
                                     TextField firstName, TextField lastName,
                                     TextField email, TextField phone) {

        try {
            String sql = "SELECT * FROM user WHERE ID=?";
            PreparedStatement stmt = db.getConnection().prepareStatement(sql);
            stmt.setInt(1, userID);

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                firstName.setText(rs.getString("firstname"));
                lastName.setText(rs.getString("lastname"));
                email.setText(rs.getString("email"));
                phone.setText(rs.getString("phoneNumber"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // style
    private static void styleInput(TextField field) {
        field.setPrefWidth(300);
        field.setStyle(
                "-fx-background-radius: 12;" +
                        "-fx-border-radius: 12;" +
                        "-fx-padding: 10;" +
                        "-fx-background-color: #ffffff;" +
                        "-fx-border-color: #c9cfd6;" +
                        "-fx-font-size: 14px;"
        );
    }
}
