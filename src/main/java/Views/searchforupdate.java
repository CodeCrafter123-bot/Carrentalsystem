package Views;

import Model.Database;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.sql.ResultSet;
import java.sql.SQLException;

public class searchforupdate {

    public static Scene getScene(Stage stage, Database database) {

        Label title = new Label("Search Car to Update");
        title.setStyle("-fx-font-size: 26px; -fx-font-weight: bold;");

        TextField searchTxt = new TextField();
        searchTxt.setPromptText("Search by brand, model or color");
        searchTxt.setPrefWidth(300);

        Button searchBtn = new Button("Search");
        searchBtn.setPrefWidth(100);

        HBox searchBox = new HBox(10, searchTxt, searchBtn);
        searchBox.setAlignment(Pos.CENTER);

        TableView<CarRow> table = new TableView<>();

        TableColumn<CarRow, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(c -> c.getValue().idProperty().asObject());

        TableColumn<CarRow, String> brandCol = new TableColumn<>("Brand");
        brandCol.setCellValueFactory(c -> c.getValue().brandProperty());

        TableColumn<CarRow, String> modelCol = new TableColumn<>("Model");
        modelCol.setCellValueFactory(c -> c.getValue().modelProperty());

        TableColumn<CarRow, String> colorCol = new TableColumn<>("Color");
        colorCol.setCellValueFactory(c -> c.getValue().colorProperty());

        TableColumn<CarRow, Integer> yearCol = new TableColumn<>("Year");
        yearCol.setCellValueFactory(c -> c.getValue().yearProperty().asObject());

        TableColumn<CarRow, Double> priceCol = new TableColumn<>("Price");
        priceCol.setCellValueFactory(c -> c.getValue().priceProperty().asObject());

        TableColumn<CarRow, Button> updateCol = new TableColumn<>("Update");
        updateCol.setCellValueFactory(c -> c.getValue().updateButtonProperty());

        table.getColumns().addAll(idCol, brandCol, modelCol, colorCol, yearCol, priceCol, updateCol);
        table.setPrefHeight(350);

   //search action same the previous page
        searchBtn.setOnAction(e -> {
            String keyword = searchTxt.getText().trim();

            if (keyword.isEmpty()) return;

            table.getItems().clear();

            try {
                String query =
                        "SELECT * FROM cars WHERE " +
                                "brand LIKE '%" + keyword + "%' OR " +
                                "model LIKE '%" + keyword + "%' OR " +
                                "color LIKE '%" + keyword + "%'";

                ResultSet rs = database.getStatement().executeQuery(query);

                while (rs.next()) {
                    int carID = rs.getInt("ID");

                    Button updateBtn = new Button("Update");
                    updateBtn.setOnAction(ev ->
                            stage.setScene(UpdateCar.getScene(stage, database, carID, 1))
                    );

                    table.getItems().add(
                            new CarRow(
                                    carID,
                                    rs.getString("brand"),
                                    rs.getString("model"),
                                    rs.getString("color"),
                                    rs.getInt("year"),
                                    rs.getDouble("price"),
                                    updateBtn
                            )
                    );
                }

            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        });

        Button backBtn = new Button("⬅ Back");
        backBtn.setOnAction(e -> stage.setScene(new AdminView().getScene(stage, database)));

        VBox layout = new VBox(20, title, searchBox, table, backBtn);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(20));

        return new Scene(layout, 1000, 750);
    }
}
