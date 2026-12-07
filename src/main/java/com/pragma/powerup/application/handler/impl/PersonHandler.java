package com.pragma.powerup.application.handler.impl;

import com.pragma.powerup.application.dto.request.PersonRequestDto;
import com.pragma.powerup.application.dto.response.PersonResponseDto;
import com.pragma.powerup.application.handler.IPersonHandler;
import com.pragma.powerup.application.mapper.IPersonMapper;
import com.pragma.powerup.domain.api.IPersonServicePort;
import org.springframework.stereotype.Service;

@Service
public class PersonHandler implements IPersonHandler {

    private final IPersonServicePort personServicePort;
    private final IPersonMapper personMapper;

    public PersonHandler(IPersonServicePort personServicePort, IPersonMapper personMapper) {
        this.personServicePort = personServicePort;
        this.personMapper = personMapper;
    }

    @Override
    public void savePerson(PersonRequestDto request) {
        personServicePort.savePerson(personMapper.toPerson(request));
    }

    @Override
    public PersonResponseDto getPerson(String identificationNumber) {
        return personMapper.toResponse(personServicePort.getPerson(identificationNumber));
    }
}
