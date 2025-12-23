package Views;

import Model.Database;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public class showmyrentals {

    public static Scene getScene(Stage stage, Database database) {

        int clientID = database.loggedUserID;

        Label title = new Label("My Rentals");
        title.setStyle("-fx-font-size: 30px; -fx-font-weight: bold;");

        Button backBtn = new Button("⬅ Back");
        backBtn.setOnAction(e -> stage.setScene(ClientView.getScene(stage, database)));

        HBox top = new HBox(backBtn);
        top.setAlignment(Pos.CENTER_LEFT);
        top.setPadding(new Insets(10));

        TableView<RentRow> table = new TableView<>();

        TableColumn<RentRow, String> carCol = new TableColumn<>("Car");
        carCol.setCellValueFactory(new PropertyValueFactory<>("car"));

        TableColumn<RentRow, String> startCol = new TableColumn<>("Start Date");
        startCol.setCellValueFactory(new PropertyValueFactory<>("startDate"));

        TableColumn<RentRow, String> endCol = new TableColumn<>("End Date");
        endCol.setCellValueFactory(new PropertyValueFactory<>("endDate"));

        TableColumn<RentRow, String> leftCol = new TableColumn<>("Days Left");
        leftCol.setCellValueFactory(new PropertyValueFactory<>("daysLeft"));

        table.getColumns().addAll(carCol, startCol, endCol, leftCol);

        loadRentals(database, clientID, table);

        VBox body = new VBox(20, title, table);
        body.setPadding(new Insets(20));

        BorderPane root = new BorderPane();
        root.setTop(top);
        root.setCenter(body);

        return new Scene(root, 1000, 750);
    }

    private static void loadRentals(Database db, int clientID, TableView<RentRow> table) {
        try {
            String sql = """
                SELECT r.ID, r.car, r.datetime, r.days,
                       c.brand, c.model
                FROM rents r
                JOIN cars c ON r.car = c.ID
                WHERE r.user = %d AND r.status = 0;
            """.formatted(clientID);

            ResultSet rs = db.getStatement().executeQuery(sql);

            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

            while (rs.next()) {

                String carName = rs.getString("brand") + " " + rs.getString("model");

                LocalDate start = LocalDateTime.parse(rs.getString("datetime"), fmt).toLocalDate();
                int days = rs.getInt("days");

                LocalDate end = start.plusDays(days);
                LocalDate today = LocalDate.now();

                long left = ChronoUnit.DAYS.between(today, end);
                if (left < 0) left = 0;

                table.getItems().add(new RentRow(
                        carName,
                        start.toString(),
                        end.toString(),
                        String.valueOf(left)
                ));
            }

        } catch(Exception ex){
            ex.printStackTrace();
        }
    }

    public static class RentRow {
        private String car;
        private String startDate;
        private String endDate;
        private String daysLeft;

        public RentRow(String car, String startDate, String endDate, String daysLeft) {
            this.car = car;
            this.startDate = startDate;
            this.endDate = endDate;
            this.daysLeft = daysLeft;
        }

        public String getCar() { return car; }
        public String getStartDate() {
            return startDate;
        }
        public String getEndDate() {
            return endDate;
        }
        public String getDaysLeft() {
            return daysLeft;
        }
    }
}
