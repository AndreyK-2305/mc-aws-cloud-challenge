package com.pragma.powerup.domain.usecase;

import com.pragma.powerup.domain.api.IPersonServicePort;
import com.pragma.powerup.domain.exception.DuplicateIdentificationException;
import com.pragma.powerup.domain.exception.PersonNotFoundException;
import com.pragma.powerup.domain.model.Person;
import com.pragma.powerup.domain.spi.IPersonPersistencePort;

public class PersonUseCase implements IPersonServicePort {

    private final IPersonPersistencePort personPersistencePort;

    public PersonUseCase(IPersonPersistencePort personPersistencePort) {
        this.personPersistencePort = personPersistencePort;
    }

    @Override
    public void savePerson(Person person) {
        if (!personPersistencePort.saveIfAbsent(person)) {
            throw new DuplicateIdentificationException();
        }
    }

    @Override
    public Person getPerson(String identificationNumber) {
        return personPersistencePort.findByIdentificationNumber(identificationNumber)
                .orElseThrow(PersonNotFoundException::new);
    }
}
