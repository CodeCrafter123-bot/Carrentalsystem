package Model;

import Controller.*;

import java.util.Scanner;

public class Client extends User {
    private Operation[] operations = new Operation[]{
            new ViewCars()
            ,new RentCar(),
            new ReturnCar(),
            new ShowUserRents(-9999),
            new EditUserData(),
            new ChangePassword(),
            new AddFeedBack(),
            new Quit()
    };
    public Client(){
        super();
    }
    @Override
    public boolean showlist(Database database, Scanner s) {
        int choice = 0;

        while (choice != 8) {
            System.out.println("1 - View cars");
            System.out.println("2 - Rent car");
            System.out.println("3 - Return car");
            System.out.println("4 - Show my rents");
            System.out.println("5 - Edit my data");
            System.out.println("6 - Change password");
            System.out.println("7 - Add FeedBack");
            System.out.println("8 - Quit");
            System.out.print("Enter your choice: ");

            if (!s.hasNextInt()) {
                s.next();
                System.out.println("Invalid input. Please enter a number 1–7.");
                continue;
            }

            choice = s.nextInt();

            if (choice < 1 || choice > 8) {
                System.out.println("Invalid choice, please try again.");
                continue;
            }

            if (choice == 8) {
                System.out.println("Thanks for visiting us!");
                System.out.println("Goodbye 👋");
                return true;  //  exit program
            }

            operations[choice - 1].operation(database, s, this);
        }

        return false;
    }


}
