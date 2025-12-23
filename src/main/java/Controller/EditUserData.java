package Controller;

import Model.Database;
import Model.User;

import java.sql.SQLException;
import java.util.Scanner;

public class EditUserData implements Operation{
    @Override
    public void operation(Database database, Scanner s, User user) {
        System.out.println("Enter firstname (-1 to keep "+user.getFirstname()+")");
        String firstname= s.next();
        if(firstname.equals("-1"))firstname = user.getFirstname();
        System.out.println("Enter last name (-1 to keep "+user.getLastname()+")");
        String lastname =s.next();
        if(lastname.equals("-1")) lastname  = user.getLastname();
        System.out.println("Enter email :(-1 to keep "+user.getEmail()+")");
        String email=s.next();
        if(email.equals("-1")) email=user.getEmail();
        System.out.println("Enter phone number :(-1 to keep "+user.getPhoneNumber()+")");
        String phonenumber= s.next();
        if(phonenumber.equals("-1"))phonenumber = user.getPhoneNumber();
        String update = "UPDATE `user` SET "
                + "`firstname` = '" + firstname + "', "
                + "`lastname` = '" + lastname + "', "
                + "`email` = '" + email + "', "
                + "`phoneNumber` = '" + phonenumber + "' "
                + "WHERE `ID` = '" + user.getID() + "';";

        try{
            database.getStatement().execute(update);
            System.out.println("Data updated succcessfully");
            user.setFirstname(firstname);
            user.setLastname(lastname);
            user.setEmail(email);
            user.setPhoneNumber(phonenumber);

        }catch (SQLException e ){
            e.printStackTrace();
        }
    }
}
