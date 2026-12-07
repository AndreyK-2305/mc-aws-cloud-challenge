package com.pragma.powerup.application.handler;

import com.pragma.powerup.application.dto.request.PersonRequestDto;
import com.pragma.powerup.application.dto.response.PersonResponseDto;

public interface IPersonHandler {
    void savePerson(PersonRequestDto request);

    PersonResponseDto getPerson(String identificationNumber);
}
