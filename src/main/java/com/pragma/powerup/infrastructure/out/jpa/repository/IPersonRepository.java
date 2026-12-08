package com.pragma.powerup.infrastructure.out.jpa.repository;

import com.pragma.powerup.infrastructure.out.jpa.entity.PersonEntity;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

public interface IPersonRepository extends Repository<PersonEntity, String> {

    Optional<PersonEntity> findById(String identificationNumber);

    @Modifying
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @Query(value = """
            INSERT INTO persons (identification_number, name, email)
            VALUES (:identificationNumber, :name, :email)
            """, nativeQuery = true)
    void insert(@Param("identificationNumber") String identificationNumber,
                @Param("name") String name,
                @Param("email") String email);
}
