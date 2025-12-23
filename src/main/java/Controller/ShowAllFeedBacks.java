package Controller;

import Model.*;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class ShowAllFeedBacks implements Operation {

    @Override
    public void operation(Database database, Scanner s, User user) {

        try {
            String query = """
                SELECT f.feedbackId, f.rating, f.comment, f.date,
                       u.firstname, u.lastname, u.email,
                       c.brand, c.model, c.color
                FROM feedback f
                JOIN user u ON f.user = u.ID
                JOIN cars c ON f.car = c.ID
                ORDER BY f.date DESC;
            """;

            ResultSet rs = database.getStatement().executeQuery(query);

            if (!rs.isBeforeFirst()) {  // no rows
                System.out.println("⚠️ No feedback has been submitted yet.");
                return;
            }

            System.out.println("\n================= 📝 All Feedback =================\n");

            while (rs.next()) {
                System.out.println("Feedback ID:   " + rs.getInt("feedbackId"));
                System.out.println("User:          " + rs.getString("firstname") + " " + rs.getString("lastname"));
                System.out.println("Email:         " + rs.getString("email"));
                System.out.println("Car:           " + rs.getString("brand") + " " + rs.getString("model") + " (" + rs.getString("color") + ")");
                System.out.println("Rating:        " + rs.getInt("rating") + "/5");
                System.out.println("Comment:       " + rs.getString("comment"));
                System.out.println("Date:          " + rs.getString("date"));
                System.out.println("--------------------------------------------------\n");
            }

        } catch (SQLException e) {
            System.out.println("❌ Database error while fetching feedback:");
            e.printStackTrace();
        }
    }
}
