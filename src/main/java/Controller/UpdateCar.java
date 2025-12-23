package Controller;

import Model.Car;
import Model.Database;
import Model.User;

import java.awt.*;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Year;
import java.util.Scanner;

import static javax.swing.text.html.parser.DTDConstants.ID;

public class UpdateCar implements Operation {
    @Override
    public void operation(Database database, Scanner s, User user){
        System.out.println("Enter Car ID(INT) :(-1 to show all cars)");
        int ID = s.nextInt();
        while (ID==-1){
            new ViewCars().operation(database,s,user);
            System.out.println("enter car id(int): -1 to show all cars");
            ID=s.nextInt();
        }
        try {
            ResultSet rs1 = database.getStatement().executeQuery("SELECT * FROM `cars` WHERE `ID` = '" + ID + "';");

            if (!rs1.next()) {
                System.out.println(" No car found with ID: " + ID);
                return;
            }

            Car car = new Car();
            car.setID(rs1.getInt("ID"));
            car.setBrand(rs1.getString("brand"));
            car.setModel(rs1.getString("model"));
            car.setColor(rs1.getString("color"));
            car.setYear(rs1.getInt("year"));
            car.setPrice(rs1.getDouble("price"));
            car.setAvailable(rs1.getInt("available"));
            if(car.isAvailable()>1){
                System.out.println("car doesn't exist ");
                return ;

            }             System.out.println("Enter brand: (-1: "+car.getBrand()+")");
            String brand =s.next();
            if(brand.equals("-1"))
                brand = car.getBrand();
            System.out.println("Enter model :(-1: "+car.getModel()+")");
            String model = s.next();
            if(model.equals("-1"))
                model =car.getModel();
            System.out.println("Enter color :(-1: "+car.getColor()+")");
            String color= s.next();
            if(color.equals("-1"))
                color= car.getColor();
            System.out.println("enter car year:(-1: "+car.getYear()+")");
            int year= s.nextInt();
            if(year ==-1)
                year=  car.getYear();
            System.out.println("enter price (double):(-1:  "+car.getPrice()+")");
            double price =s.nextDouble();
            if(price ==-1)
                price=car.getPrice();
            String update =
                    "UPDATE `cars` \n" +
                            "SET \n" +
                            "  `Brand` = '" + brand + "', \n" +
                            "  `Model` = '" + model + "', \n" +
                            "  `Color` = '" + color + "', \n" +
                            "  `Year` = '" + year + "', \n" +
                            "  `Price` = '" + price + "' \n" +   // ← no comma here
                            "WHERE `ID` = '" + ID + "';";

            database.getStatement().execute(update);
            System.out.println("car updated");

        }catch(SQLException e ){
            e.printStackTrace();
        }
    }
}
