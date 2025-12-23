package Controller;

import Model.*;

import java.awt.*;
import java.sql.SQLException;
import java.util.Scanner;

public class ChangePassword implements Operation {

    @Override
    public void operation(Database database, Scanner s, User user) {
        System.out.println("Enter old password");
        String oldpassword = s.next();
        if(!oldpassword.equals(user.getPassword())){
            System.out.println("password doesnt match ");
            return ;
        }
        System.out.println("enter new password");
        String newpassword = s.next();
        System.out.println("confirm password");
        String confirmpassword = s.next();
        while(!newpassword.equals(confirmpassword)){
            System.out.println("password doesnt match ");
            System.out.println("enter new password");
            newpassword = s.next();
            System.out.println("confirm password");
            confirmpassword = s.next();
        }
        try{
            String update = "UPDATE `user` SET `password` = '" + newpassword + "' WHERE `ID` = '" + user.getID() + "';";
            database.getStatement().execute(update);
            System.out.println("password changed successfully");
            user.setPassword(newpassword);

        }catch (SQLException e){
            e.printStackTrace();
        }

    }

}
