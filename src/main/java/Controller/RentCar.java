package Controller;

import Model.Car;
import Model.Database;
import Model.Rent;
import Model.User;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class RentCar implements Operation {
    @Override
    public void operation(Database database, Scanner s, User user) {
        try {
            //ask for car
            System.out.println("Enter car ID (int) -1 to show all cars:");
            int carID = s.nextInt();
            while (carID == -1) {
                new ViewCars().operation(database, s, user);
                System.out.println("Enter car ID (int) -1 to show all cars:");
                carID = s.nextInt();
            }

            //  duration
            System.out.println("Enter number of hours:");
            int hours = s.nextInt();
            if (hours <= 0) {
                System.out.println(" Hours must be greater than 0.");
                return;
            }

            //  Check if car is available
            ResultSet rs0 = database.getStatement().executeQuery(
                    "SELECT * FROM cars WHERE ID = " + carID + ";"
            );

            if (!rs0.next()) {
                System.out.println(" No car found with ID: " + carID);
                return;
            }

            int available = rs0.getInt("available");
            if (available != 0) {
                System.out.println(" Sorry, this car is currently rented or unavailable.");
                return;
            }

            // Double-check in rents table (extra safety)
            ResultSet rsCheckRent = database.getStatement().executeQuery(
                    "SELECT COUNT(*) AS count FROM rents WHERE car = " + carID + " AND status = 0;"
            );
            rsCheckRent.next();
            if (rsCheckRent.getInt("count") > 0) {
                System.out.println("⚠️ This car is already rented by another user.");
                return;
            }

            //  Get car details and calculate cost
            double pricePerHour = rs0.getDouble("price");
            String brand = rs0.getString("brand");
            String model = rs0.getString("model");
            String color = rs0.getString("color");
            double total = pricePerHour * hours;

            //  add rent  auto-increment ID
            String insert = "INSERT INTO rents (user, car, datetime, hours, total, status) VALUES (" +
                    user.getID() + ", " +
                    carID + ", NOW(), " +
                    hours + ", " +
                    total + ", 0);";
            database.getStatement().executeUpdate(insert);

            //  Mark car as rented
            String updateCar = "UPDATE cars SET available = 1 WHERE ID = " + carID + ";";
            database.getStatement().executeUpdate(updateCar);

            //  Confirm success
            System.out.println("\n✅ Car rented successfully!");
            System.out.println("Car: " + brand + " " + model + " (" + color + ")");
            System.out.println("Hours: " + hours);
            System.out.println("Total cost: $" + total);
            System.out.println("------------------------------\n");

        } catch (SQLException e) {
            System.out.println("❌ Database error while renting car:");
            e.printStackTrace();
        }
    }
}
