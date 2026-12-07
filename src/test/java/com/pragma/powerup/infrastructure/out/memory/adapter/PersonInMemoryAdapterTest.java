package com.pragma.powerup.infrastructure.out.memory.adapter;

import com.pragma.powerup.domain.model.Person;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

class PersonInMemoryAdapterTest {

    private static final String IDENTIFICATION = "0007";
    private static final Person ORIGINAL = new Person(IDENTIFICATION, "Ana Perez", "ana@example.com");
    private static final Person DUPLICATE = new Person(IDENTIFICATION, "Luis Perez", "luis@example.com");
    private static final long TIMEOUT_SECONDS = 5;

    private final PersonInMemoryAdapter adapter = new PersonInMemoryAdapter();

    @Test
    void storesAndFindsPersonUsingExactKey() {
        Person anotherPerson = new Person("7", "Maria Perez", "maria@example.com");

        boolean storedOriginal = adapter.saveIfAbsent(ORIGINAL);
        boolean storedAnother = adapter.saveIfAbsent(anotherPerson);

        assertThat(storedOriginal).isTrue();
        assertThat(storedAnother).isTrue();
        assertThat(adapter.findByIdentificationNumber(IDENTIFICATION)).contains(ORIGINAL);
        assertThat(adapter.findByIdentificationNumber("7")).contains(anotherPerson);
    }

    @Test
    void returnsEmptyForUnknownIdentification() {
        Optional<Person> result = adapter.findByIdentificationNumber(IDENTIFICATION);

        assertThat(result).isEmpty();
    }

    @Test
    void keepsOriginalWhenIdentificationAlreadyExists() {
        adapter.saveIfAbsent(ORIGINAL);

        boolean stored = adapter.saveIfAbsent(DUPLICATE);

        assertThat(stored).isFalse();
        assertThat(adapter.findByIdentificationNumber(IDENTIFICATION)).contains(ORIGINAL);
    }

    @Test
    void onlyOneConcurrentInsertSucceedsForTheSameIdentification() throws Exception {
        CyclicBarrier start = new CyclicBarrier(2);

        boolean storedOriginal;
        boolean storedDuplicate;
        try (var executor = Executors.newFixedThreadPool(2)) {
            Future<Boolean> originalAttempt = executor.submit(() -> {
                start.await(TIMEOUT_SECONDS, TimeUnit.SECONDS);
                return adapter.saveIfAbsent(ORIGINAL);
            });
            Future<Boolean> duplicateAttempt = executor.submit(() -> {
                start.await(TIMEOUT_SECONDS, TimeUnit.SECONDS);
                return adapter.saveIfAbsent(DUPLICATE);
            });
            storedOriginal = originalAttempt.get(TIMEOUT_SECONDS, TimeUnit.SECONDS);
            storedDuplicate = duplicateAttempt.get(TIMEOUT_SECONDS, TimeUnit.SECONDS);
        }

        assertThat(storedOriginal).isNotEqualTo(storedDuplicate);
        assertThat(adapter.findByIdentificationNumber(IDENTIFICATION))
                .contains(storedOriginal ? ORIGINAL : DUPLICATE);
    }
}
