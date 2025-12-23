package Model;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Database {


    public int loggedUserID = -1;

    private String user = "root";
    private String password = "";
    private String url = "jdbc:mysql://localhost:3306/carrentalsystem";

    private Connection connection;
    private Statement statement;

    public Database() {
        connect();
    }
//start connecting the database with catch to avoid crash
    public void connect() {
        try {
            connection = DriverManager.getConnection(url, user, password);
            statement = connection.createStatement();
            System.out.println(" Database connected successfully!");
        } catch (SQLException e) {
            System.out.println(" Database connection failed: " + e.getMessage());
        }
    }
//closing database
    public void disconnect() {
        try {
            if (statement != null) statement.close();
            if (connection != null) connection.close();
            System.out.println(" Database connection closed.");
        } catch (SQLException e) {
            System.out.println(" Error closing connection: " + e.getMessage());
        }
    }

    public Statement getStatement() {
        return statement;
    }

    public Connection getConnection()
    {
        return connection;
    }
}
