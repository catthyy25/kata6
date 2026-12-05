package software.ulpgc.katas.architecture.ports;

import software.ulpgc.katas.architecture.model.Person;

import java.io.Closeable;
import java.util.List;

public interface PersonStore extends Closeable {
    List<Person> loadAll();
    Person load(int id);
    void store(Person person);
    void store(List<Person> people);
}

