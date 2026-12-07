package com.pragma.powerup.infrastructure.input.rest;

import com.pragma.powerup.application.dto.request.PersonRequestDto;
import com.pragma.powerup.application.dto.response.PersonResponseDto;
import com.pragma.powerup.application.handler.IPersonHandler;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/persons")
public class PersonRestController {

    private final IPersonHandler personHandler;

    public PersonRestController(IPersonHandler personHandler) {
        this.personHandler = personHandler;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void savePerson(@Valid @RequestBody PersonRequestDto request) {
        personHandler.savePerson(request);
    }

    @GetMapping("/{identificationNumber}")
    public PersonResponseDto getPerson(
            @PathVariable("identificationNumber") @NotBlank String identificationNumber) {
        return personHandler.getPerson(identificationNumber);
    }
}
