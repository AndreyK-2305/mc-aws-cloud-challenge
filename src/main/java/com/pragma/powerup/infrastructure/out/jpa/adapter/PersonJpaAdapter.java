package com.pragma.powerup.infrastructure.out.jpa.adapter;

import com.pragma.powerup.domain.model.Person;
import com.pragma.powerup.domain.spi.IPersonPersistencePort;
import com.pragma.powerup.infrastructure.out.jpa.entity.PersonEntity;
import com.pragma.powerup.infrastructure.out.jpa.mapper.IPersonEntityMapper;
import com.pragma.powerup.infrastructure.out.jpa.repository.IPersonRepository;
import org.springframework.dao.DataIntegrityViolationException;

import java.sql.SQLException;
import java.util.Optional;

public class PersonJpaAdapter implements IPersonPersistencePort {

    private static final int MYSQL_DUPLICATE_ENTRY = 1062;

    private final IPersonRepository personRepository;
    private final IPersonEntityMapper personEntityMapper;

    public PersonJpaAdapter(IPersonRepository personRepository, IPersonEntityMapper personEntityMapper) {
        this.personRepository = personRepository;
        this.personEntityMapper = personEntityMapper;
    }

    @Override
    public boolean saveIfAbsent(Person person) {
        PersonEntity entity = personEntityMapper.toEntity(person);
        try {
            // The repository proxy completes its transaction before propagating the exception.
            personRepository.insert(entity.getIdentificationNumber(), entity.getName(), entity.getEmail());
            return true;
        } catch (DataIntegrityViolationException exception) {
            if (isDuplicateIdentification(exception)) {
                return false;
            }
            throw exception;
        }
    }

    @Override
    public Optional<Person> findByIdentificationNumber(String identificationNumber) {
        return personRepository.findById(identificationNumber).map(personEntityMapper::toPerson);
    }

    private static boolean isDuplicateIdentification(DataIntegrityViolationException exception) {
        for (Throwable cause = exception.getCause(); cause != null; cause = cause.getCause()) {
            if (cause instanceof SQLException sqlException
                    && sqlException.getErrorCode() == MYSQL_DUPLICATE_ENTRY) {
                String message = sqlException.getMessage();
                return message != null && (message.endsWith(" for key 'persons.PRIMARY'")
                        || message.endsWith(" for key 'PRIMARY'"));
            }
        }
        return false;
    }
}
