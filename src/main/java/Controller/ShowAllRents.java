package Controller;

import Model.*;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Scanner;

public class ShowAllRents implements Operation {

    @Override
    public void operation(Database database, Scanner s, User user) {

        ArrayList<Rent> rents = new ArrayList<>();
        ArrayList<Integer> carIDs = new ArrayList<>();
        ArrayList<Integer> userIDs = new ArrayList<>();

        try {
            //  Get all rents
            String select = "SELECT * FROM `rents`;";
            ResultSet rs = database.getStatement().executeQuery(select);

            while (rs.next()) {
                Rent rent = new Rent();
                rent.setid(rs.getInt("ID"));
                rent.setDatetime(rs.getString("datetime"));
                rent.setHours(rs.getInt("hours"));
                rent.setTotal(rs.getDouble("total"));
                rent.setStatus(rs.getInt("status"));

                userIDs.add(rs.getInt("user"));
                carIDs.add(rs.getInt("car"));

                rents.add(rent);
            }

            // For each rent, get car + user info
            for (int j = 0; j < rents.size(); j++) {
                Rent r = rents.get(j);

                // ---- Get user info ----
                int userID = userIDs.get(j);
                String selectUser = "SELECT * FROM `user` WHERE `ID` = '" + userID + "';";
                ResultSet rs2 = database.getStatement().executeQuery(selectUser);

                User u = new Client();
                if (rs2.next()) { // check before reading
                    u.setID(rs2.getInt("ID"));
                    u.setEmail(rs2.getString("email"));
                    u.setFirstname(rs2.getString("firstname"));
                    u.setLastname(rs2.getString("lastname"));
                    u.setPhoneNumber(rs2.getString("phoneNumber"));
                    u.setPassword(rs2.getString("password"));
                } else {
                    System.out.println("⚠️ No user found for ID: " + userID);
                    continue;
                }
                r.setUser(u);

                //  Get car info
                int carID = carIDs.get(j);
                String selectCar = "SELECT * FROM `cars` WHERE `ID` = '" + carID + "';";
                ResultSet rs3 = database.getStatement().executeQuery(selectCar);
                Car car = new Car();
                if (rs3.next()) { // check before reading
                    car.setID(rs3.getInt("ID"));
                    car.setBrand(rs3.getString("Brand"));
                    car.setModel(rs3.getString("Model"));
                    car.setYear(rs3.getInt("Year"));
                    car.setPrice(rs3.getDouble("Price"));
                    car.setColor(rs3.getString("Color"));
                    car.setAvailable(rs3.getInt("Available"));
                } else {
                    System.out.println("⚠️ No car found for ID: " + carID);
                    continue;
                }
                r.setCar(car);

                //  Print rent details
                System.out.println("Rent ID:\t" + r.getid());
                System.out.println("Name:\t\t" + r.getUser().getFirstname() + " " + r.getUser().getLastname());
                System.out.println("Email:\t\t" + r.getUser().getEmail());
                System.out.println("Phone:\t\t" + r.getUser().getPhoneNumber());
                System.out.println("Car ID:\t\t" + r.getCar().getID());
                System.out.println("Car:\t\t" + r.getCar().getBrand() + " " + r.getCar().getModel() + " " + r.getCar().getColor());
                System.out.println("DateTime:\t" + r.getDateTime());
                System.out.println("Hours:\t\t" + r.getHours());
                System.out.println("Total:\t\t" + r.getTotal());
                System.out.println("Status:\t\t" + r.getstatustoString());
                System.out.println("------------------------------\n");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
