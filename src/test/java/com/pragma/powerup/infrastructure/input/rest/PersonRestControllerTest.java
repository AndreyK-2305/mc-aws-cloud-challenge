package com.pragma.powerup.infrastructure.input.rest;

import com.fasterxml.jackson.databind.JsonNode;
import com.pragma.powerup.application.dto.request.PersonRequestDto;
import com.pragma.powerup.application.dto.response.PersonResponseDto;
import com.pragma.powerup.domain.spi.IPersonPersistencePort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "server.address=127.0.0.1")
@ExtendWith(OutputCaptureExtension.class)
class PersonRestControllerTest {

    private static final String PERSONS = "/persons";
    private static final String PERSON_BY_ID = PERSONS + "/{identificationNumber}";
    private static final String NAME = "Juan Perez";
    private static final String EMAIL = "juan@example.com";
    private static final String INVALID_REQUEST = "Invalid request data";

    @Autowired
    private TestRestTemplate http;

    @MockitoSpyBean
    private IPersonPersistencePort persistencePort;

    @Test
    void createsAndFindsPersonWithLeadingZeros() {
        String identification = "001234";
        PersonRequestDto person = new PersonRequestDto(identification, NAME, EMAIL);

        ResponseEntity<Void> created = http.postForEntity(PERSONS, person, Void.class);
        ResponseEntity<PersonResponseDto> found =
                http.getForEntity(PERSON_BY_ID, PersonResponseDto.class, identification);

        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(created.hasBody()).isFalse();
        assertThat(found.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(found.getBody()).isEqualTo(new PersonResponseDto(identification, NAME, EMAIL));
    }

    @Test
    void rejectsDuplicateAndKeepsOriginalPerson() {
        String identification = "002345";
        PersonRequestDto original = new PersonRequestDto(identification, NAME, EMAIL);
        PersonRequestDto duplicate = new PersonRequestDto(identification, "Ana Perez", "ana@example.com");
        ResponseEntity<Void> created = http.postForEntity(PERSONS, original, Void.class);
        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        ResponseEntity<JsonNode> conflict = http.postForEntity(PERSONS, duplicate, JsonNode.class);
        ResponseEntity<PersonResponseDto> found =
                http.getForEntity(PERSON_BY_ID, PersonResponseDto.class, identification);

        assertError(conflict, HttpStatus.CONFLICT, "Identification number already exists");
        assertThat(found.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(found.getBody()).isEqualTo(new PersonResponseDto(identification, NAME, EMAIL));
    }

    @Test
    void returnsNotFoundForUnknownPerson() {
        String identification = "009999";

        ResponseEntity<JsonNode> response = http.getForEntity(PERSON_BY_ID, JsonNode.class, identification);

        assertError(response, HttpStatus.NOT_FOUND, "Person not found");
    }

    @ParameterizedTest
    @MethodSource("incompletePersons")
    void rejectsNullOrBlankRequiredFields(PersonRequestDto request) {
        ResponseEntity<JsonNode> response = http.postForEntity(PERSONS, request, JsonNode.class);

        assertError(response, HttpStatus.BAD_REQUEST, INVALID_REQUEST);
    }

    private static Stream<PersonRequestDto> incompletePersons() {
        String identification = "003456";
        return Stream.of(
                new PersonRequestDto(null, NAME, EMAIL),
                new PersonRequestDto(" ", NAME, EMAIL),
                new PersonRequestDto(identification, null, EMAIL),
                new PersonRequestDto(identification, " ", EMAIL),
                new PersonRequestDto(identification, NAME, null),
                new PersonRequestDto(identification, NAME, " "));
    }

    @Test
    void rejectsInvalidEmail() {
        PersonRequestDto request = new PersonRequestDto("004567", NAME, "invalid-email");

        ResponseEntity<JsonNode> response = http.postForEntity(PERSONS, request, JsonNode.class);

        assertError(response, HttpStatus.BAD_REQUEST, INVALID_REQUEST);
    }

    @ParameterizedTest
    @ValueSource(strings = {"{}", "{"})
    void rejectsMissingFieldsAndMalformedJson(String payload) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> request = new HttpEntity<>(payload, headers);

        ResponseEntity<JsonNode> response = http.postForEntity(PERSONS, request, JsonNode.class);

        assertError(response, HttpStatus.BAD_REQUEST, INVALID_REQUEST);
    }

    @Test
    void rejectsBlankIdentificationInThePath() {
        ResponseEntity<JsonNode> response = http.getForEntity(PERSON_BY_ID, JsonNode.class, " ");

        assertError(response, HttpStatus.BAD_REQUEST, INVALID_REQUEST);
    }

    @Test
    void hidesUnexpectedFailureDetailsFromResponseAndLogs(CapturedOutput output) {
        String identification = "005678";
        String sensitiveDetail = "private@example.com";
        doThrow(new IllegalStateException(sensitiveDetail))
                .when(persistencePort).findByIdentificationNumber(identification);

        ResponseEntity<JsonNode> response = http.getForEntity(PERSON_BY_ID, JsonNode.class, identification);

        assertError(response, HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected server error");
        assertThat(output.getAll()).doesNotContain(sensitiveDetail, identification);
        verify(persistencePort).findByIdentificationNumber(identification);
    }

    private static void assertError(ResponseEntity<JsonNode> response, HttpStatus status, String message) {
        assertThat(response.getStatusCode()).isEqualTo(status);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().size()).isEqualTo(1);
        assertThat(response.getBody().path("message").asText()).isEqualTo(message);
    }
}
