package software.ulpgc.katas;

import software.ulpgc.katas.architecture.model.Person;
import software.ulpgc.katas.architecture.ports.PersonStore;
import software.ulpgc.katas.infrastructure.adapters.SqlPersonStore;
import software.ulpgc.katas.infrastructure.dialects.SqliteDialect;

import java.io.IOException;
import java.sql.*;
import java.time.Instant;
import java.util.List;

public class Main {
    static void main() throws SQLException, IOException {
        try (Connection connection = DriverManager.getConnection("jdbc:sqlite:db/sqlite/people.db");
             PersonStore store = new SqlPersonStore(connection, new SqliteDialect())) {
                store.store(List.of(
                    new Person(1, "Carlos", Instant.now()),
                    new Person(2, "María", Instant.now())
                ));
                for (Person person : store.loadAll()) {
                    System.out.println(person);
                }
        }
    }
}
