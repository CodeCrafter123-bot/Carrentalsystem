package Controller;

import Model.Admin;
import Model.Client;
import Model.Database;
import Model.User;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Scanner;

import static javax.swing.text.html.parser.DTDConstants.ID;

public class AddNewAccount implements Operation {
    public  int accType; // 0 = client, 1 = admin

    public AddNewAccount(int accType) {
        this.accType = accType;
    }

    @Override
    public void operation(Database database, Scanner s, User user) {
        System.out.print("Enter firstname: ");
        String firstname = s.next();
        System.out.print("Enter lastname: ");
        String lastname = s.next();
        System.out.print("Enter email: ");
        String email = s.next();
        System.out.print("Enter phone: ");
        String phoneNumber = s.next();
        System.out.print("Enter password: ");
        String password = s.next();
        System.out.print("Confirm password: ");
        String confirmPass = s.next();
        //confirming and making sure they match each others
        while (!password.equals(confirmPass)) {
            System.out.println("❌ Passwords do not match. Try again.");
            System.out.print("Enter password: ");
            password = s.next();
            System.out.print("Confirm password: ");
            confirmPass = s.next();
        }

        try {
            ArrayList<String> emails  = new ArrayList<>();
            // checking if there is the same email
            String check = "SELECT * FROM user WHERE email = '" + email + "'";
            ResultSet rs = database.getStatement().executeQuery(check);
            while (rs.next()){
                emails.add(rs.getString("email"));
            }
            //saying that the email exist
            if (emails.contains(email)) {
                System.out.println("⚠️ Email already exists. Try another one.");
                return ;
            }
            // adding the user to the database without the ID since auto increment
            String insert = "INSERT INTO user (firstname, lastname, email, phoneNumber, password, Type) " +
                    "VALUES ('" + firstname + "', '" + lastname + "', '" + email + "', '" + phoneNumber + "', '" +
                    password + "', " + accType + ")";

            database.getStatement().execute(insert);
            System.out.println(" Account created successfully!");
            if(accType==0){
                user =new Client();
                user.setID(ID);
                user.setFirstname(firstname);
                user.setLastname(lastname);
                user.setEmail(email);
                user.setPhoneNumber(phoneNumber);
                user.setPassword(password);
                user.showlist(database,s);
            }


        } catch (SQLException e) {
            System.out.println("️ Database error while creating account: " + e.getMessage());
        }
    }
}
