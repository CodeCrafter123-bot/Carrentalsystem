package Controller;

import Model.Database;
import Model.User;

import java.sql.SQLException;
import java.util.Scanner;

public class AddNewBranch implements Operation {
    @Override
    public void operation(Database database, Scanner s, User user) {

        System.out.print("Enter Branch Name: ");
        String name = s.next();
        System.out.print("Enter Branch Location: ");
        String location = s.next();
        System.out.print("Enter Branch Phone: ");
        String phone = s.next();
        try {
            String insert = "INSERT INTO Branch (Name, Location, Phone) VALUES ('" +
                    name + "', '" + location + "', '" + phone + "')";
            database.getStatement().execute(insert);

            System.out.println("Branch added successfully!");

        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Error adding branch!");
        }
    }
}
