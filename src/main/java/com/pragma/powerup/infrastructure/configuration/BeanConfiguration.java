package com.pragma.powerup.infrastructure.configuration;

import com.pragma.powerup.domain.api.IPersonServicePort;
import com.pragma.powerup.domain.spi.IPersonPersistencePort;
import com.pragma.powerup.domain.usecase.PersonUseCase;
import com.pragma.powerup.infrastructure.out.memory.adapter.PersonInMemoryAdapter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class BeanConfiguration {

    @Bean
    public IPersonPersistencePort personPersistencePort() {
        return new PersonInMemoryAdapter();
    }

    @Bean
    public IPersonServicePort personServicePort(IPersonPersistencePort persistencePort) {
        return new PersonUseCase(persistencePort);
    }
}
