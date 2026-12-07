package com.pragma.powerup.domain.spi;

import com.pragma.powerup.domain.model.Person;

import java.util.Optional;

public interface IPersonPersistencePort {
    /**
     * Atomically saves the person. Returns false if the identification number already exists.
     */
    boolean saveIfAbsent(Person person);

    Optional<Person> findByIdentificationNumber(String identificationNumber);
}
