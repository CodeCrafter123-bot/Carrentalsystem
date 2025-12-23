package Controller;

import Model.*;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Scanner;

public class ShowUserRents implements Operation {

    private int userID;

    public ShowUserRents(int userID) {
        this.userID = userID;
    }

    @Override
    public void operation(Database database, Scanner s, User user) {
        if (userID == -9999) userID = user.getID();

        ArrayList<Rent> rents = new ArrayList<>();
        ArrayList<Integer> carIDs = new ArrayList<>();

        try {
            //  Get all rents for this user
            String select = "SELECT * FROM `rents` WHERE `user` = " + userID + ";";
            ResultSet rs = database.getStatement().executeQuery(select);
            while (rs.next()) {
                Rent rent = new Rent();
                rent.setid(rs.getInt("ID"));
                rent.setDatetime(rs.getString("datetime"));
                rent.setHours(rs.getInt("hours"));
                rent.setTotal(rs.getDouble("total"));
                rent.setStatus(rs.getInt("status"));
                carIDs.add(rs.getInt("car"));
                rents.add(rent);
            }
            if (rents.isEmpty()) {
                System.out.println("⚠️ No rents found for user with ID: " + userID);
                System.out.println("------------------------------\n");
                return;
            }
            //  Get user details (from table `user`)
            String selectUser = "SELECT * FROM `user` WHERE `ID` = " + userID + ";";
            ResultSet rs2 = database.getStatement().executeQuery(selectUser);

            if (!rs2.next()) {
                System.out.println("⚠️ User not found with ID: " + userID);
                System.out.println("------------------------------\n");
                return;
            }
            User u = new Client();
            u.setID(rs2.getInt("ID"));
            u.setEmail(rs2.getString("email"));
            u.setFirstname(rs2.getString("firstname"));
            u.setLastname(rs2.getString("lastname"));
            u.setPhoneNumber(rs2.getString("phoneNumber"));
            u.setPassword(rs2.getString("password"));
            System.out.println("\n=====================================");
            System.out.println("📋 Rents for " + u.getFirstname() + " " + u.getLastname());
            System.out.println("Email: " + u.getEmail());
            System.out.println("Phone: " + u.getPhoneNumber());
            System.out.println("=====================================\n");

            //  Display rent + car info
            for (int j = 0; j < rents.size(); j++) {
                Rent r = rents.get(j);
                r.setUser(u);

                String carQuery = "SELECT * FROM `cars` WHERE `ID` = " + carIDs.get(j) + ";";
                ResultSet rs3 = database.getStatement().executeQuery(carQuery);

                if (rs3.next()) {
                    Car car = new Car();
                    car.setID(rs3.getInt("ID"));
                    car.setBrand(rs3.getString("brand"));
                    car.setModel(rs3.getString("model"));
                    car.setYear(rs3.getInt("year"));
                    car.setPrice(rs3.getDouble("price"));
                    car.setColor(rs3.getString("color"));
                    car.setAvailable(rs3.getInt("available"));
                    r.setCar(car);

                    System.out.println("Rent ID:\t" + r.getid());
                    System.out.println("Car ID:\t\t" + r.getCar().getID());
                    System.out.println("Car:\t\t" + r.getCar().getBrand() + " " + r.getCar().getModel() + " " + r.getCar().getColor());
                    System.out.println("DateTime:\t" + r.getDateTime());
                    System.out.println("Hours:\t\t" + r.getHours());
                    System.out.println("Total:\t\t" + r.getTotal() + " $");
                    System.out.println("Status:\t\t" + r.getstatustoString());
                    System.out.println("------------------------------\n");
                } else {
                    System.out.println(" Car not found for Rent ID " + r.getid());
                }
            }

        } catch (SQLException e) {
            System.out.println(" Database error while fetching rents:");
            e.printStackTrace();
        }
    }
}
