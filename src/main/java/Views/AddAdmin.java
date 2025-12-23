package Views;

import Model.Database;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.PreparedStatement;

public class AddAdmin {

    public static Scene getScene(Stage stage, Database database) {
        // labels and textfields and buttons
        Label title = new Label("Add New Admin");
        title.setStyle("-fx-font-size: 28px; -fx-font-weight: bold;");
        TextField firstName = createInput("First Name");
        TextField lastName  = createInput("Last Name");
        TextField email     = createInput("Email");
        TextField phone     = createInput("Phone Number");
        PasswordField password = new PasswordField();
        password.setPromptText("Password");
        styleInput(password);
        PasswordField confirmPassword = new PasswordField();
        confirmPassword.setPromptText("Confirm Password");
        styleInput(confirmPassword);
        Label message = new Label("");
        Button addBtn = new Button("Add Admin");
        addBtn.setPrefWidth(260);
        styleButton(addBtn);

        // on actions
        addBtn.setOnAction(e -> {
            try {
               //make sure there is no empty field
                if (firstName.getText().isEmpty() ||
                        lastName.getText().isEmpty() ||
                        email.getText().isEmpty() ||
                        phone.getText().isEmpty() ||
                        password.getText().isEmpty() ||
                        confirmPassword.getText().isEmpty()) {
                    message.setTextFill(Color.RED);
                    message.setText("All fields are required!");
                    return;
                }

                //make sure format of the mail is correct
                if (!email.getText().contains("@") || !email.getText().contains(".")) {
                    message.setTextFill(Color.RED);
                    message.setText("Invalid email format!");
                    return;
                }

                // matching passwords
                if (!password.getText().equals(confirmPassword.getText())) {
                    message.setTextFill(Color.RED);
                    message.setText("Passwords do not match!");
                    return;
                }

                //length of the password is min of 6 characters
                if (password.getText().length() < 6) {
                    message.setTextFill(Color.RED);
                    message.setText("Password must be at least 6 characters!");
                    return;
                }

                //starting with the hashing method BCrypt
                String hashedPassword = BCrypt.hashpw(password.getText(), BCrypt.gensalt(12));

                //adding it to the database hashed
                String sql =
                        "INSERT INTO user (firstname, lastname, email, phoneNumber, password, Type) " +
                                "VALUES (?, ?, ?, ?, ?, 1)";

                PreparedStatement ps = database.getConnection().prepareStatement(sql);
                ps.setString(1, firstName.getText());
                ps.setString(2, lastName.getText());
                ps.setString(3, email.getText());
                ps.setString(4, phone.getText());
                ps.setString(5, hashedPassword); // hashed
                ps.executeUpdate();
                message.setTextFill(Color.GREEN);
                message.setText("✔ Admin added successfully!");
//clearing inputs to get new admin if wanted
                firstName.clear();
                lastName.clear();
                email.clear();
                phone.clear();
                password.clear();
                confirmPassword.clear();

            } catch (Exception ex) {
                ex.printStackTrace();
                message.setTextFill(Color.RED);
                message.setText(" Error adding admin(Email already exist)!");
            }
        });

       //back btn with some design
        Button back = new Button("⬅");
        back.setStyle("-fx-background-radius: 50; -fx-background-color: #EEE;");
        back.setPrefSize(45, 45);
        back.setOnAction(e -> stage.setScene(new AdminView().getScene(stage, database)));

        VBox form = new VBox(15,
                title, firstName, lastName, email, phone,
                password, confirmPassword, addBtn, message
        );
        form.setAlignment(Pos.CENTER);
        form.setPadding(new Insets(40));
        BorderPane root = new BorderPane();
        root.setTop(back);
        BorderPane.setAlignment(back, Pos.TOP_LEFT);
        BorderPane.setMargin(back, new Insets(20, 0, 0, 20));
        // centering form
        root.setCenter(form);
        return new Scene(root, 1000, 750);
    }

    // helping functions
    // create textfield apply style and return it
    private static TextField createInput(String placeholder) {
        TextField t = new TextField();
        t.setPromptText(placeholder);
        styleInput(t);
        return t;
    }
//style function can be used anywhere
    private static void styleInput(Control c) {
        c.setStyle("-fx-padding: 10; -fx-background-radius: 12; -fx-border-radius: 12;");
        c.setPrefWidth(260);
    }
//style function
    private static void styleButton(Button btn) {
        btn.setStyle(
                "-fx-background-color: #ffffff;" +
                        "-fx-border-color: #b8c0c9;" +
                        "-fx-border-radius: 12;" +
                        "-fx-background-radius: 12;" +
                        "-fx-padding: 10;" +
                        "-fx-text-fill: #2d2d2d;"
        );
    }
}
