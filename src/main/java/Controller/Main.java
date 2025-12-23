package Controller;

import Model.Admin;
import Model.Client;
import Model.Database;
import Model.User;
import Views.Login;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Scanner;

import javafx.application.Application;
import javafx.stage.Stage;

import static javafx.application.Application.launch;

public class Main extends Application {



    public void start(Stage stage) {
        Database database = new Database();
        Login login = new Login();

        stage.setTitle("Car Rental Login");
        stage.setScene(login.getScene(stage,database));
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
