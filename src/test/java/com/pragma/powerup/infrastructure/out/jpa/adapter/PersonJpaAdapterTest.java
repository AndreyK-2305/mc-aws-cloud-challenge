package com.pragma.powerup.infrastructure.out.jpa.adapter;

import com.pragma.powerup.domain.model.Person;
import com.pragma.powerup.infrastructure.out.jpa.entity.PersonEntity;
import com.pragma.powerup.infrastructure.out.jpa.mapper.IPersonEntityMapper;
import com.pragma.powerup.infrastructure.out.jpa.repository.IPersonRepository;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.PermissionDeniedDataAccessException;

import java.sql.SQLIntegrityConstraintViolationException;
import java.util.Optional;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PersonJpaAdapterTest {

    private static final String IDENTIFICATION = "001234";
    private static final String NAME = "Ana Perez";
    private static final String EMAIL = "ana@example.com";
    private static final Person PERSON = new Person(IDENTIFICATION, NAME, EMAIL);
    private static final PersonEntity ENTITY = new PersonEntity(IDENTIFICATION, NAME, EMAIL);

    @Mock
    private IPersonRepository repository;

    @Mock
    private IPersonEntityMapper mapper;

    @InjectMocks
    private PersonJpaAdapter adapter;

    @AfterEach
    void verifyNoUnexpectedInteractions() {
        verifyNoMoreInteractions(repository, mapper);
    }

    @Test
    void insertsMappedPerson() {
        when(mapper.toEntity(PERSON)).thenReturn(ENTITY);

        boolean inserted = adapter.saveIfAbsent(PERSON);

        assertThat(inserted).isTrue();
        verifyInsert();
    }

    @ParameterizedTest
    @ValueSource(strings = {"persons.PRIMARY", "PRIMARY"})
    void returnsFalseForDuplicateIdentification(String key) {
        when(mapper.toEntity(PERSON)).thenReturn(ENTITY);
        doThrow(integrityViolation(1062, "Duplicate entry '001234' for key '" + key + "'"))
                .when(repository).insert(IDENTIFICATION, NAME, EMAIL);

        boolean inserted = adapter.saveIfAbsent(PERSON);

        assertThat(inserted).isFalse();
        verifyInsert();
    }

    @ParameterizedTest
    @MethodSource("otherInsertFailures")
    void propagatesOtherPersistenceFailures(DataAccessException failure) {
        when(mapper.toEntity(PERSON)).thenReturn(ENTITY);
        doThrow(failure).when(repository).insert(IDENTIFICATION, NAME, EMAIL);

        assertThatThrownBy(() -> adapter.saveIfAbsent(PERSON)).isSameAs(failure);

        verifyInsert();
    }

    private static Stream<DataAccessException> otherInsertFailures() {
        return Stream.of(
                integrityViolation(1048, "Column 'name' cannot be null"),
                integrityViolation(1062, "Duplicate entry 'ana@example.com' for key 'persons.email_unique'"),
                integrityViolation(1062, "Duplicate entry '001234' for key 'other_table.PRIMARY'"),
                integrityViolation(1062, "Duplicate entry with no key information"),
                new DataAccessResourceFailureException("Connection lost"),
                new PermissionDeniedDataAccessException("INSERT denied", null));
    }

    @Test
    void findsAndMapsPersonByExactIdentification() {
        when(repository.findById(IDENTIFICATION)).thenReturn(Optional.of(ENTITY));
        when(mapper.toPerson(ENTITY)).thenReturn(PERSON);

        Optional<Person> result = adapter.findByIdentificationNumber(IDENTIFICATION);

        assertThat(result).contains(PERSON);
        verify(repository).findById(IDENTIFICATION);
        verify(mapper).toPerson(ENTITY);
    }

    @Test
    void returnsEmptyWithoutMappingWhenPersonDoesNotExist() {
        when(repository.findById(IDENTIFICATION)).thenReturn(Optional.empty());

        Optional<Person> result = adapter.findByIdentificationNumber(IDENTIFICATION);

        assertThat(result).isEmpty();
        verify(repository).findById(IDENTIFICATION);
    }

    private void verifyInsert() {
        verify(mapper).toEntity(PERSON);
        verify(repository).insert(IDENTIFICATION, NAME, EMAIL);
    }

    private static DataIntegrityViolationException integrityViolation(int errorCode, String message) {
        var cause = new SQLIntegrityConstraintViolationException(message, "23000", errorCode);
        var hibernateException = new ConstraintViolationException("Insert failed", cause, null);
        return new DataIntegrityViolationException("Insert failed", hibernateException);
    }
}
