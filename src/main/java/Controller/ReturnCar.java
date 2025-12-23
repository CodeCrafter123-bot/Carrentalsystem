package Controller;

import Model.Database;
import Model.Rent;
import Model.User;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class ReturnCar implements Operation {
    @Override
    public void operation(Database database, Scanner s, User user) {
        System.out.println("Enter rent ID (int) -1 to show all rents");
        int ID = s.nextInt();

        while (ID == -1) {
            new ShowUserRents(-9999).operation(database, s, user);
            System.out.println("Enter rent ID (int) -1 to show all rents");
            ID = s.nextInt();
        }

        try {
            String select = "SELECT * FROM rents WHERE ID = " + ID + ";";
            ResultSet rs = database.getStatement().executeQuery(select);

            if (!rs.next()) {
                System.out.println("❌ No rent found with that ID.");
                return;
            }

            //  Check if this rent belongs to the logged-in user
            int rentUserId = rs.getInt("user");
            int carID = rs.getInt("car");

            if (rentUserId != user.getID()) {
                System.out.println("⚠️ You cannot return this car — it was rented by another user.");
                return;
            }

            //  Check if already returned
            int status = rs.getInt("status");
            if (status == 1) {
                System.out.println("⚠️ This car has already been returned.");
                return;
            }

            //  Mark as returned
            String updateRent = "UPDATE rents SET status = 1 WHERE ID = " + ID + ";";
            database.getStatement().executeUpdate(updateRent);

            //  Make car available again
            String updateCar = "UPDATE cars SET available = 0 WHERE ID = " + carID + ";";
            database.getStatement().executeUpdate(updateCar);

            System.out.println("✅ Car returned successfully!");

        } catch (SQLException e) {
            System.out.println("❌ Database error while returning car:");
            e.printStackTrace();
        }
    }
}
