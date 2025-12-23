package Views;

import Model.Car;
import Model.Database;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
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

import java.io.File;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AdminViewCars {

    public static Scene getScene(Stage stage, Database database) {


        Button backBtn = new Button("⬅");
        backBtn.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        backBtn.setPrefSize(60, 60);
        backBtn.setStyle("-fx-background-radius: 50; -fx-background-color: #EEE;");

        backBtn.setOnAction(e -> stage.setScene(AdminView.getScene(stage, database)));

        Label title = new Label("Available Cars");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 30));
        title.setTextFill(Color.web("#202020"));


        TableView<Car> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        table.setStyle(
                "-fx-background-color: white;" +
                        "-fx-border-color: #d4d7db;" +
                        "-fx-border-radius: 8;" +
                        "-fx-background-radius: 8;"
        );
//photo column
        TableColumn<Car, ImageView> photoCol = new TableColumn<>("Photo");
        photoCol.setCellValueFactory(c -> {
            String fileName = c.getValue().getPhoto();
            File file = new File("carimages/" + fileName);

            ImageView img;
            if (file.exists()) {
                img = new ImageView(new Image(file.toURI().toString()));
            } else {
                img = new ImageView(new Image("https://via.placeholder.com/100"));
            }

            img.setFitWidth(150);
            img.setFitHeight(110);
            img.setPreserveRatio(true);

            return new javafx.beans.property.SimpleObjectProperty<>(img);
        });
        photoCol.setPrefWidth(140);
        TableColumn<Car, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(c ->
                new javafx.beans.property.SimpleIntegerProperty(c.getValue().getID()).asObject()
        );

        TableColumn<Car, String> brandCol = new TableColumn<>("Brand");
        brandCol.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(c.getValue().getBrand())
        );

        TableColumn<Car, String> modelCol = new TableColumn<>("Model");
        modelCol.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(c.getValue().getModel())
        );

        TableColumn<Car, String> colorCol = new TableColumn<>("Color");
        colorCol.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(c.getValue().getColor())
        );

        TableColumn<Car, Integer> yearCol = new TableColumn<>("Year");
        yearCol.setCellValueFactory(c ->
                new javafx.beans.property.SimpleIntegerProperty(c.getValue().getYear()).asObject()
        );

        TableColumn<Car, Double> priceCol = new TableColumn<>("Price / Day ($)");
        priceCol.setCellValueFactory(c ->
                new javafx.beans.property.SimpleDoubleProperty(c.getValue().getPrice()).asObject()
        );

        TableColumn<Car, String> availCol = new TableColumn<>("Availability");
        availCol.setCellValueFactory(c -> {
            String status = switch (c.getValue().isAvailable()) {
                case 0 -> "⛔ Rented";
                case 1 -> "✔ Available";
                default -> "🗑 Removed";
            };
            return new javafx.beans.property.SimpleStringProperty(status);
        });

        table.getColumns().addAll(photoCol, idCol, brandCol, modelCol, colorCol, yearCol, priceCol, availCol);


        ObservableList<Car> carList = FXCollections.observableArrayList();

        try {
            ResultSet rs = database.getStatement().executeQuery("SELECT * FROM cars WHERE available <> 2;");
            while (rs.next()) {

                Car car = new Car();
                car.setID(rs.getInt("ID"));
                car.setBrand(rs.getString("Brand"));
                car.setModel(rs.getString("Model"));
                car.setColor(rs.getString("Color"));
                car.setYear(rs.getInt("Year"));
                car.setPrice(rs.getDouble("Price"));
                car.setAvailable(rs.getInt("Available"));
                car.setPhoto(rs.getString("photo"));

                carList.add(car);
            }
            table.setItems(carList);

        } catch (SQLException e) {
            e.printStackTrace();
        }



        VBox card = new VBox(25, title, table);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(30, 40, 40, 40));

        card.setStyle(
                "-fx-background-color: rgba(255,255,255,0.85);" +
                        "-fx-background-radius: 18;" +
                        "-fx-border-radius: 18;" +
                        "-fx-border-color: #d4d7db;" +
                        "-fx-border-width: 1;"
        );

        card.setEffect(new DropShadow(20, Color.rgb(0,0,0,0.15)));

        BorderPane root = new BorderPane();


        root.setTop(backBtn);
        BorderPane.setAlignment(backBtn, Pos.TOP_LEFT);
        BorderPane.setMargin(backBtn, new Insets(20));


        root.setCenter(card);

        root.setPadding(new Insets(15));
        root.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, #eef3f7, #d6dde4);"
        );

        return new Scene(root, 1000, 750);
    }
}
