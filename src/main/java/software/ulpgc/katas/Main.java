package software.ulpgc.katas;

import software.ulpgc.katas.architecture.model.Person;
import software.ulpgc.katas.architecture.ports.PersonStore;
import software.ulpgc.katas.infrastructure.adapters.SqlPersonStore;
import software.ulpgc.katas.infrastructure.dialects.MySqlDialect;
import software.ulpgc.katas.infrastructure.dialects.SqliteDialect;

import java.io.IOException;
import java.sql.*;
import java.time.Instant;
import java.util.List;

public class Main {
    static void main() throws SQLException, IOException {
        try (Connection source = DriverManager.getConnection("jdbc:sqlite:db/sqlite/people.db");
             Connection target = DriverManager.getConnection("jdbc:mysql://localhost:3306/people", "user", "1234");
             PersonStore sourceStore = new SqlPersonStore(source, new SqliteDialect());
             PersonStore targetStore = new SqlPersonStore(target, new MySqlDialect())) {
                targetStore.store(sourceStore.loadAll());
                List<Person> people = targetStore.loadAll();
                for (Person person : people) {
                    System.out.println(person);
                }
        }
    }
}
