package software.ulpgc.katas.infrastructure.adapters;

import software.ulpgc.katas.architecture.model.Person;
import software.ulpgc.katas.architecture.ports.PersonStore;

import java.sql.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class SqlPersonStore implements PersonStore {
    private final Connection connection;
    private final SqlDialect dialect;
    private final Statement statement;
    private final PreparedStatement addPersonStatement;

    public SqlPersonStore(Connection connection, SqlDialect dialect) throws SQLException {
        this.connection = connection;
        this.connection.setAutoCommit(false);
        this.dialect = dialect;
        this.statement = connection.createStatement();
        this.addPersonStatement = connection.prepareStatement(dialect.addPerson());
        this.statement.execute(dialect.createPersonTable());
    }

    public interface SqlDialect {
        String createPersonTable();
        String addPerson();
        String loadAll();
        String load(int id);
    }

    @Override
    public List<Person> loadAll() {
        try {
            return load(statement.executeQuery(dialect.loadAll()));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private List<Person> load(ResultSet resultSet) throws SQLException {
        List<Person> result = new ArrayList<>();
        while (resultSet.next())
            result.add(readPerson(resultSet));
        return result;
    }

    private Person readPerson(ResultSet resultSet) throws SQLException {
        return new Person(
                resultSet.getInt(1),
                resultSet.getString(2),
                Instant.ofEpochSecond(resultSet.getLong(3)));
    }

    @Override
    public Person load(int id) {
        try {
            return load(statement.executeQuery(dialect.load(id))).getFirst();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private void save(Person person) throws SQLException {
        addPersonStatement.setInt(1, person.id());
        addPersonStatement.setString(2, person.name());
        addPersonStatement.setLong(3, person.birthday().getEpochSecond());
        addPersonStatement.execute();
    }

    @Override
    public void store(Person person) {
        try {
            save(person);
            connection.commit();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void store(List<Person> people) {
        try {
            for (Person person : people) save(person);
            connection.commit();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void close() {
        try {
            statement.close();
            addPersonStatement.close();
            connection.close();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
