package com.pragma.powerup.infrastructure.out.memory.adapter;

import com.pragma.powerup.domain.model.Person;
import com.pragma.powerup.domain.spi.IPersonPersistencePort;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public class PersonInMemoryAdapter implements IPersonPersistencePort {

    private final ConcurrentMap<String, Person> persons = new ConcurrentHashMap<>();

    @Override
    public boolean saveIfAbsent(Person person) {
        return persons.putIfAbsent(person.identificationNumber(), person) == null;
    }

    @Override
    public Optional<Person> findByIdentificationNumber(String identificationNumber) {
        return Optional.ofNullable(persons.get(identificationNumber));
    }
}
