package Views;

import Model.Database;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.nio.file.attribute.UserPrincipalLookupService;

public class AdminView {

    public static Scene getScene(Stage stage, Database database) {

        // image logo
        ImageView logo = new ImageView(new Image("file:src/images/Logo.png"));
        logo.setFitWidth(180);          // Medium size (tall images stay balanced)
        logo.setPreserveRatio(true);
        logo.setSmooth(true);
        VBox logoBox = new VBox(logo);
        logoBox.setAlignment(Pos.CENTER_LEFT);
        logoBox.setPadding(new Insets(20, 30, 20, 30));
        Label title = new Label("Admin Dashboard");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 32));
        title.setTextFill(Color.web("#1f1f1f"));
        /*Label subtitle = new Label("Control panel for managing cars, users, branches and rentals");
        subtitle.setFont(Font.font("Segoe UI", 15));
        subtitle.setTextFill(Color.web("#5d5d5d"));
*/
        VBox headerBox = new VBox(5, title);
        headerBox.setAlignment(Pos.CENTER);

//buttons with their logic and actions taking us to a specific pages
        Button addCar = createButton("Add New Car");
        addCar.setOnAction(e -> stage.setScene(AddNewCarView.getScene(stage, database)));

        Button viewCars = createButton("View Cars");
        viewCars.setOnAction(e -> stage.setScene(AdminViewCars.getScene(stage, database)));

        Button updateCar = createButton("Update Car");
        updateCar.setOnAction(e -> stage.setScene(new searchforupdate().getScene(stage, database)));
        Button seeallimages = createButton("See all Images ");
        seeallimages.setOnAction(actionEvent -> stage.setScene(Views.seeallimages.getScene(stage, database)));

        Button addAdmin = createButton("Add New Admin");
        addAdmin.setOnAction(e -> stage.setScene(AddAdmin.getScene(stage, database)));

        Button addBranch = createButton("Add New Branch");
        addBranch.setOnAction(e -> stage.setScene(AddNewBranch.getScene(stage, database)));

        Button showRents = createButton("Show All Rentals");
        showRents.setOnAction(e -> stage.setScene(showrentsView.getscene(stage, database)));

        Button manageUsers = createButton("Manage Users");
        manageUsers.setOnAction(e -> stage.setScene(ManageUserView.getScene(stage, database)));

        Button showFeedback = createButton("View Feedbacks");
        showFeedback.setOnAction(e -> stage.setScene(ShowFeedBacks.getscene(stage, database)));

        Button showPayments = createButton("View Payments");
        showPayments.setOnAction(e -> stage.setScene(AdminPayments.getScene(stage, database)));

        Button editProfile = createButton("Edit My Profile");
        editProfile.setOnAction(e -> stage.setScene(EditProfileView.getScene(stage, database)));

        Button logoutbtn = createButton("Logout");
        logoutbtn.setOnAction(e -> stage.setScene(Login.getScene(stage, database)));

        VBox buttons = new VBox(
                12,
                addCar,
                viewCars,
                updateCar,
                addAdmin,
                addBranch,
                showRents,
                manageUsers,
                showFeedback,
                showPayments,
                editProfile,
                seeallimages,
                logoutbtn
        );
        buttons.setAlignment(Pos.CENTER);
        VBox rightCard = new VBox(20, headerBox, buttons);
        rightCard.setAlignment(Pos.TOP_CENTER);
        rightCard.setPadding(new Insets(40, 50, 40, 50));
        rightCard.setStyle(
                "-fx-background-color: rgba(255,255,255,0.88);" +
                        "-fx-background-radius: 18;" +
                        "-fx-border-radius: 18;" +
                        "-fx-border-color: #d4d7db;" +
                        "-fx-border-width: 1;"
        );
        rightCard.setEffect(new DropShadow(20, Color.rgb(0, 0, 0, 0.15)));

        HBox mainLayout = new HBox(20, logoBox, rightCard);
        mainLayout.setAlignment(Pos.CENTER);
        StackPane root = new StackPane(mainLayout);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));
        root.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, #eef3f7, #d6dde4);"
        );

        return new Scene(root, 1000, 750);
    }


    // helping functions
    private static Button createButton(String text) {
        Button btn = new Button(text);

        btn.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 14));
        btn.setPrefWidth(250);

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
