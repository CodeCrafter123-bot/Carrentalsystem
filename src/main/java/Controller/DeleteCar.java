package Controller;

import Model.Database;
import Model.User;

import java.sql.SQLException;
import java.util.Scanner;


public class DeleteCar implements Operation{
    @Override
    public void operation(Database database, Scanner s, User user) {

        System.out.println("enter id (int) -1 to show all cars ");
        int id  =s.nextInt();
        while(id==-1){
            new ViewCars().operation(database,s,user);
            System.out.println("enter id (int) -1 to show all cars ");
            id = s.nextInt();
        }
        try{
            String update = "UPDATE `cars` SET `Available` = '2' WHERE `ID` = '" + id + "';";
            database.getStatement().execute(update);
            System.out.println("car deleted succesfully");
        }catch(SQLException e){
            e.printStackTrace();
        }
    }
}
