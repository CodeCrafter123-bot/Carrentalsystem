package Controller;

import Model.Database;
import Model.User;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class AddNewCar implements Operation {

    @Override
    public void operation(Database database, Scanner s, User user) {
        System.out.print("Enter Brand: ");
        String brand = s.next();
        System.out.print("Enter Model: ");
        String model = s.next();
        System.out.print("Enter Color: ");
        String color = s.next();
        System.out.print("Enter Year (int): ");
        int year = s.nextInt();
        System.out.print("Enter Price per hour (double): ");
        double price = s.nextDouble();
        System.out.println("\nAvailable Branches:");
        System.out.println("\nAvailable Branches:");
        try {
            ResultSet br = database.getStatement().executeQuery("SELECT ID, Name FROM Branch");
            while (br.next()) {
                System.out.println(br.getInt("ID") + " - " + br.getString("Name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        System.out.print("Enter Branch ID: ");
        int branchID = s.nextInt();

        int available = 0;

        try {
            // adding the car to the database without ID since auto increment
            String insert = "INSERT INTO cars (brand, model, color, year, price, available, BranchID) VALUES (" +
                    "'" + brand + "', '" + model + "', '" + color + "', " + year + ", " + price + ", " + available + ", " + branchID + ")";
            database.getStatement().execute(insert);
            System.out.println("\n=========================");
            System.out.println("Car Added Successfully!");
            System.out.println("=========================");

        } catch (SQLException e) {
            System.out.println(" Error inserting car!");
            e.printStackTrace();
        }
    }
}
