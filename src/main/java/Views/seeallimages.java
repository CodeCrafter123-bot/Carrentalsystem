package Views;

import Model.Database;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.io.File;

public class seeallimages {

    public static Scene getScene(Stage stage, Database database ) {

        Label title = new Label("All Captured Photos");
        title.setStyle("-fx-font-size: 28px; -fx-font-weight: bold;");

        Button backBtn = new Button("⬅ Back");
        backBtn.setStyle("-fx-font-size: 14px;");
        backBtn.setOnAction(e -> stage.setScene(AdminView.getScene(stage, database)));

        HBox topBar = new HBox(15, backBtn, title);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(15, 20, 15, 20));

        VBox photosContainer = new VBox(35);
        photosContainer.setPadding(new Insets(15));
        loadImagesForCategory("Rent", photosContainer);
        loadImagesForCategory("Return", photosContainer);
        loadImagesForCategory("Payment", photosContainer);

        ScrollPane scrollPane = new ScrollPane(photosContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setPadding(new Insets(10));

        BorderPane root = new BorderPane();
        root.setTop(topBar);
        root.setCenter(scrollPane);

        return new Scene(root, 1000, 750);
    }

    private static void loadImagesForCategory(String category, VBox parent) {

        // Directory path inside project
        String folderPath = System.getProperty("user.dir") + "/ImagesTaken/" + category + "/";
        File folder = new File(folderPath);

        Label sectionTitle = new Label(category + " Photos");
        sectionTitle.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        VBox sectionBox = new VBox(15, sectionTitle);
        sectionBox.setPadding(new Insets(10));

        if (!folder.exists() || folder.listFiles() == null) {
            Label empty = new Label("No photos found.");
            empty.setStyle("-fx-text-fill: gray;");
            sectionBox.getChildren().add(empty);
            parent.getChildren().add(sectionBox);
            return;
        }

        TilePane tilePane = new TilePane();
        tilePane.setHgap(20);
        tilePane.setVgap(20);
        tilePane.setPrefColumns(3);
        tilePane.setTileAlignment(Pos.TOP_CENTER);

        for (File imgFile : folder.listFiles()) {
            if (!imgFile.getName().endsWith(".png")) continue;

            tilePane.getChildren().add(createImageCard(imgFile, category));
        }

        sectionBox.getChildren().add(tilePane);
        parent.getChildren().add(sectionBox);
    }


    private static VBox createImageCard(File file, String category) {

        ImageView img = new ImageView(new Image(file.toURI().toString()));
        img.setFitWidth(220);
        img.setFitHeight(150);
        img.setPreserveRatio(true);
        img.setSmooth(true);


        String name = file.getName();
        String[] parts = name.replace(".png", "").split("_");

        String reason = parts[0];     // Rent | Return | Payment
        String userID = parts[1].replace("User", "User ID: ");
        String datetime = parts[2] + " " + parts[3]; // date + time

        Label nameLbl = new Label("📁 " + file.getName());
        nameLbl.setStyle("-fx-font-size: 12px; -fx-text-fill: #555;");

        Label reasonLbl = new Label("Reason: " + reason);
        Label userLbl = new Label(userID);
        Label dateLbl = new Label("Taken: " + datetime);

        VBox card = new VBox(6, img, nameLbl, reasonLbl, userLbl, dateLbl);
        card.setPadding(new Insets(10));
        card.setStyle(
                "-fx-background-color: #ffffff;" +
                        "-fx-border-color: #cccccc;" +
                        "-fx-border-radius: 10;" +
                        "-fx-background-radius: 10;"
        );
        card.setPrefWidth(240);

        return card;
    }
}
