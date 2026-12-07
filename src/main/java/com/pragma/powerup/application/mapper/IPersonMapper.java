package com.pragma.powerup.application.mapper;

import com.pragma.powerup.application.dto.request.PersonRequestDto;
import com.pragma.powerup.application.dto.response.PersonResponseDto;
import com.pragma.powerup.domain.model.Person;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface IPersonMapper {
    Person toPerson(PersonRequestDto request);

    PersonResponseDto toResponse(Person person);
}
