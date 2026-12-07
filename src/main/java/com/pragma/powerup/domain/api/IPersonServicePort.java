package com.pragma.powerup.domain.api;

import com.pragma.powerup.domain.model.Person;

public interface IPersonServicePort {
    void savePerson(Person person);

    Person getPerson(String identificationNumber);
}
