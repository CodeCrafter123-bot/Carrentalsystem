package Model;

import Controller.*;
import java.util.Scanner;

public class Admin extends User {

    private Operation[] operations = new Operation[]{
            new AddNewCar(),         // 1
            new ViewCars(),          // 2
            new UpdateCar(),         // 3
            new DeleteCar(),         // 4
            new AddNewAccount(1),    // 5 (Add New Admin)
            new AddNewBranch(),      // 6 (NEW)
            new ShowAllRents(),      // 7
            new ShowSpecUserRents(), // 8
            new EditUserData(),      // 9
            new ChangePassword(),    // 10
            new ShowAllFeedBacks(),  // 11
            new Quit()               // 12
    };

    public Admin() {
        super();
    }

    @Override
    public boolean showlist(Database database, Scanner s) {
        int choice = 0;

        while (choice != 12) {

            System.out.println("======== ADMIN MENU ========");
            System.out.println("01. Add New Car");
            System.out.println("02. View Cars");
            System.out.println("03. Update Car");
            System.out.println("04. Delete Car");
            System.out.println("05. Add New Admin");
            System.out.println("06. Add New Branch");   // NEW
            System.out.println("07. Show All Rents");
            System.out.println("08. Show User’s Rents");
            System.out.println("09. Edit My Data");
            System.out.println("10. Change Password");
            System.out.println("11. Show All Feedbacks");
            System.out.println("12. Quit");
            System.out.println("=============================");
            System.out.print("Enter your choice: ");

            if (!s.hasNextInt()) {
                s.next();
                System.out.println("Invalid input. Please enter a number.");
                continue;
            }

            choice = s.nextInt();

            if (choice < 1 || choice > 12) {
                System.out.println("Invalid choice, please try again.");
                continue;
            }

            if (choice == 12) {
                System.out.println("Thanks for visiting us!");
                System.out.println("Goodbye 👋");
                return true;
            }

            operations[choice - 1].operation(database, s, this);
        }

        return false;
    }
}
