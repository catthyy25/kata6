package software.ulpgc.katas;

import java.sql.*;

public class Main {
    static void main() throws SQLException {
        try (Connection connection = DriverManager.getConnection("jdbc:sqlite:db/sqlite/people.db")) {
        }
    }
}
