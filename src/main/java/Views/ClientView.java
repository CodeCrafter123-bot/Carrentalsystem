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

import java.sql.ResultSet;
import java.sql.SQLException;

public class ClientView {

    public static Scene getScene(Stage stage, Database database) {

        int clientID = database.loggedUserID;

     //getting user data and showing them
        String firstName = "Client";
        int loyaltyPoints = 0;

        try {
            String sql = "SELECT firstname, loyaltyPoints FROM user WHERE ID = " + clientID;
            ResultSet rs = database.getStatement().executeQuery(sql);
            if (rs.next()) {
                firstName = rs.getString("firstname");
                loyaltyPoints = rs.getInt("loyaltyPoints");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

 //logic of loyalty points
        String tier;
        int nextTier;

        if (loyaltyPoints < 50) {
            tier = "Bronze";
            nextTier = 50;
        } else if (loyaltyPoints < 150) {
            tier = "Silver";
            nextTier = 150;
        } else if (loyaltyPoints < 300) {
            tier = "Gold";
            nextTier = 300;
        } else {
            tier = "Platinum";
            nextTier = loyaltyPoints;
        }

        int remaining = Math.max(0, nextTier - loyaltyPoints);
        double progress = nextTier == 0 ? 1 : (double) loyaltyPoints / nextTier;
        ImageView logo = new ImageView(new Image("file:src/images/Logo.png"));
        logo.setFitHeight(250);          // Adjust height (tall logos look better)
        logo.setPreserveRatio(true);
        logo.setSmooth(true);
        VBox logoBox = new VBox(logo);
        logoBox.setAlignment(Pos.CENTER_LEFT);
        logoBox.setPadding(new Insets(0, 40, 0, 40));
        Label welcome = new Label("Welcome, " + firstName);
        welcome.setFont(Font.font("Segoe UI", FontWeight.BOLD, 30));
        welcome.setTextFill(Color.web("#202020"));

      /*  Label subtitle = new Label("Your Dashboard");
        subtitle.setFont(Font.font("Segoe UI", 15));
        subtitle.setTextFill(Color.web("#555555"));
*/
        VBox headerBox = new VBox(4, welcome);
        headerBox.setAlignment(Pos.CENTER);
        Label loyaltyTitle = new Label("Loyalty Program");
        loyaltyTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        loyaltyTitle.setTextFill(Color.WHITE);

        Label tierLabel = new Label("Tier: " + tier);
        tierLabel.setFont(Font.font("Segoe UI", 14));
        tierLabel.setTextFill(Color.WHITE);

        Label ptsLabel = new Label("Points: " + loyaltyPoints);
        ptsLabel.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 14));
        ptsLabel.setTextFill(Color.WHITE);

        String nextText = tier.equals("Platinum")
                ? "You reached the highest tier 🎉"
                : remaining + " points to reach next tier";

        Label nextLabel = new Label(nextText);
        nextLabel.setFont(Font.font("Segoe UI", 13));
        nextLabel.setTextFill(Color.WHITE);

        ProgressBar bar = new ProgressBar(progress);
        bar.setPrefWidth(260);

        // Color based on the points
        String tierColor = switch (tier) {
            case "Bronze" -> "-fx-background-color: linear-gradient(to right, #cd7f32, #d9a066);";
            case "Silver" -> "-fx-background-color: linear-gradient(to right, #c0c0c0, #e0e0e0);";
            case "Gold" -> "-fx-background-color: linear-gradient(to right, #ffb347, #ffcc33);";
            case "Platinum" -> "-fx-background-color: linear-gradient(to right, #4facfe, #00f2fe);";
            default -> "-fx-background-color: #dddddd;";
        };

        VBox loyaltyCard = new VBox(6, loyaltyTitle, tierLabel, ptsLabel, nextLabel, bar);
        loyaltyCard.setAlignment(Pos.CENTER_LEFT);
        loyaltyCard.setPadding(new Insets(15));
        loyaltyCard.setStyle(
                tierColor +
                        "-fx-background-radius: 16;" +
                        "-fx-border-radius: 16;"
        );
        //button with their actions to take us to  the corresponding pages

        Button viewCars = createButton("View Cars");
        viewCars.setOnAction(e -> stage.setScene(ViewCarsView.getScene(stage, database)));

        Button rentCar = createButton("Rent a Car");
        rentCar.setOnAction(e -> stage.setScene(rentcarView.getScene(stage, database)));

        Button returnCarBtn = createButton("Return a Car");
        returnCarBtn.setOnAction(e -> stage.setScene(returnCar.getScene(stage, database)));

        Button myRentals = createButton("My Rentals");
        myRentals.setOnAction(e -> stage.setScene(showmyrentals.getScene(stage, database)));

        Button editProfile = createButton("Edit My Profile");
        editProfile.setOnAction(e -> stage.setScene(EditProfileView.getScene(stage, database)));

        Button addFeedback = createButton("Add Feedback");
        addFeedback.setOnAction(e -> stage.setScene(AddFeedback.getScene(stage, database)));

        Button logout = createButton("Logout");
        logout.setOnAction(e -> stage.setScene(Login.getScene(stage, database)));

        VBox actions = new VBox(10,
                viewCars,
                rentCar,
                returnCarBtn,
                myRentals,
                editProfile,
                addFeedback,
                logout
        );

        actions.setAlignment(Pos.CENTER);
        VBox card = new VBox(20, headerBox, loyaltyCard, actions);
        card.setAlignment(Pos.TOP_CENTER);
        card.setPadding(new Insets(40, 50, 40, 50));
        card.setStyle(
                "-fx-background-color: rgba(255,255,255,0.88);" +
                        "-fx-background-radius: 18;" +
                        "-fx-border-radius: 18;" +
                        "-fx-border-color: #d4d7db;" +
                        "-fx-border-width: 1;"
        );
        card.setEffect(new DropShadow(18, Color.rgb(0, 0, 0, 0.15)));
        HBox layout = new HBox(30, logoBox, card);
        layout.setAlignment(Pos.CENTER);
        StackPane root = new StackPane(layout);
        root.setPadding(new Insets(25));
        root.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, #eef3f7, #d6dde4);"
        );

        return new Scene(root, 1000, 750);
    }

//helping
    private static Button createButton(String text) {
        Button btn = new Button(text);

        btn.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 14));
        btn.setPrefWidth(260);

        btn.setStyle(
                "-fx-background-color: #ffffff;" +
                        "-fx-border-color: #b8c0c9;" +
                        "-fx-border-radius: 10;" +
                        "-fx-background-radius: 10;" +
                        "-fx-padding: 10;" +
                        "-fx-text-fill: #2d2d2d;"
        );

        btn.setOnMouseEntered(e -> btn.setStyle(
                "-fx-background-color: #f2f4f7;" +
                        "-fx-border-color: #9aa4ae;" +
                        "-fx-border-radius: 10;" +
                        "-fx-background-radius: 10;" +
                        "-fx-padding: 10;" +
                        "-fx-text-fill: #202020;"
        ));

        btn.setOnMouseExited(e -> btn.setStyle(
                "-fx-background-color: #ffffff;" +
                        "-fx-border-color: #b8c0c9;" +
                        "-fx-border-radius: 10;" +
                        "-fx-background-radius: 10;" +
                        "-fx-padding: 10;" +
                        "-fx-text-fill: #2d2d2d;"
        ));

        return btn;
    }
}
