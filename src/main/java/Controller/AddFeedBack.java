package Controller;

import Model.*;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class AddFeedBack implements Operation {

    @Override
    public void operation(Database database, Scanner s, User user) {
        try {
            System.out.println("Enter car ID you want to leave feedback for:");
            int carId = s.nextInt();
            s.nextLine();
            //check if the user rented a cas
            String checkQuery = "SELECT * FROM rents WHERE user = " + user.getID() + " AND car = " + carId + ";";
            ResultSet rs = database.getStatement().executeQuery(checkQuery);
            if (!rs.next()) {
                System.out.println("❌ You cannot leave feedback. You haven’t rented this car yet.");
                return;
            }
            //rating + comment
            System.out.println("Enter your rating (1–5):");
            int rating = s.nextInt();
            s.nextLine();
            System.out.println("Enter your comment:");
            String comment = s.nextLine();
           //saving feedback to the database
            String insert = "INSERT INTO feedback (user, car, rating, comment, date) VALUES (" +
                    user.getID() + ", " + carId + ", " + rating + ", '" + comment + "', NOW());";
            database.getStatement().executeUpdate(insert);
            System.out.println(" Thank you for your feedback! It has been submitted successfully.");
//catching the error
        } catch (SQLException e) {
            System.out.println("Database error while submitting feedback:");
            e.printStackTrace();
        }
    }
}
