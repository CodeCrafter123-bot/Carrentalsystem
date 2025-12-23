package Controller;

import Model.Database;
import Model.User;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class ShowSpecUserRents implements Operation{
    @Override
    public void operation(Database database, Scanner s, User user) {
        System.out.println("Enter user ID(int) : -1 to show all users ");
        int ID = s.nextInt();
        while (ID == -1) {
            printusers(database);
            System.out.println("Enter user id (int) -1 to show all rents ");
            ID = s.nextInt();

        }
        new ShowUserRents(ID).operation(database, s, user);
    }
    private void printusers(Database database){
        try {
            ResultSet rs = database.getStatement().executeQuery("SELECT * FROM `user`;");
            while (rs.next()){
                int accType  = rs.getInt("Type");if (accType == 0) { // only clients
                    System.out.println("User ID:\t" + rs.getInt("ID"));
                    System.out.println("First Name:\t" + rs.getString("firstname"));
                    System.out.println("Last Name:\t" + rs.getString("lastname"));
                    System.out.println("Email:\t\t" + rs.getString("email"));
                    System.out.println("Phone:\t\t" + rs.getString("phoneNumber"));
                    System.out.println("-----------------------------");
                }

            }
        }catch (SQLException e ){
            e.printStackTrace();
        }
    }
}
