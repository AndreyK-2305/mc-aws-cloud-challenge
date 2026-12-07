package com.pragma.powerup.domain.usecase;

import com.pragma.powerup.domain.exception.DuplicateIdentificationException;
import com.pragma.powerup.domain.exception.PersonNotFoundException;
import com.pragma.powerup.domain.model.Person;
import com.pragma.powerup.domain.spi.IPersonPersistencePort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PersonUseCaseTest {

    private static final String IDENTIFICATION = "001234";
    private static final Person PERSON = new Person(IDENTIFICATION, "Juan Perez", "juan@example.com");

    @Mock
    private IPersonPersistencePort persistencePort;

    @InjectMocks
    private PersonUseCase useCase;

    @Test
    void savesPersonUsingAtomicPersistenceOperation() {
        when(persistencePort.saveIfAbsent(PERSON)).thenReturn(true);

        assertThatCode(() -> useCase.savePerson(PERSON)).doesNotThrowAnyException();

        verify(persistencePort).saveIfAbsent(PERSON);
        verifyNoMoreInteractions(persistencePort);
    }

    @Test
    void rejectsDuplicateIdentification() {
        when(persistencePort.saveIfAbsent(PERSON)).thenReturn(false);

        assertThatThrownBy(() -> useCase.savePerson(PERSON))
                .isInstanceOf(DuplicateIdentificationException.class);

        verify(persistencePort).saveIfAbsent(PERSON);
        verifyNoMoreInteractions(persistencePort);
    }

    @Test
    void findsPersonByExactIdentification() {
        when(persistencePort.findByIdentificationNumber(IDENTIFICATION)).thenReturn(Optional.of(PERSON));

        Person result = useCase.getPerson(IDENTIFICATION);

        assertThat(result).isEqualTo(PERSON);
        verify(persistencePort).findByIdentificationNumber(IDENTIFICATION);
        verifyNoMoreInteractions(persistencePort);
    }

    @Test
    void rejectsMissingPerson() {
        when(persistencePort.findByIdentificationNumber(IDENTIFICATION)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.getPerson(IDENTIFICATION))
                .isInstanceOf(PersonNotFoundException.class);

        verify(persistencePort).findByIdentificationNumber(IDENTIFICATION);
        verifyNoMoreInteractions(persistencePort);
    }
}
