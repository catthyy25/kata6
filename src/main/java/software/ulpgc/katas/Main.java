package software.ulpgc.katas;

import java.sql.*;
import java.time.Instant;

public class Main {
    private static final String CREATE_PEOPLE_TABLE = """
            CREATE TABLE IF NOT EXISTS "people" (
                "id" INTEGER NOT NULL UNIQUE,
                "name" TEXT,
                "birthday" INTEGER,
                PRIMARY KEY("id")
            )
            """;

    private static final String ADD_PERSON = """
            INSERT INTO people (id, name, birthday)
            VALUES (?, ?, ?)
            ON CONFLICT(id) DO UPDATE SET
                name = excluded.name,
                birthday = excluded.birthday
            """;

    static void main() throws SQLException {
        try (Connection connection = DriverManager.getConnection("jdbc:sqlite:db/sqlite/people.db")) {
            Statement statement = connection.createStatement();
            statement.execute(CREATE_PEOPLE_TABLE);

            PreparedStatement insert = connection.prepareStatement(ADD_PERSON);
            insert.setInt(1, 1);
            insert.setString(2, "Carlos");
            insert.setLong(3, Instant.now().getEpochSecond());
            insert.execute();

            ResultSet resultSet = statement.executeQuery("SELECT * FROM people");
            while (resultSet.next()) {
                System.out.println(resultSet.getInt(1) + " " + resultSet.getString(2) + " " +
                        resultSet.getLong(3));
            }
        }
    }
}
