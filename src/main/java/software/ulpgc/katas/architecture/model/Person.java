package software.ulpgc.katas.architecture.model;

import java.time.Instant;

public record Person(int id, String name, Instant birthday) {
}
