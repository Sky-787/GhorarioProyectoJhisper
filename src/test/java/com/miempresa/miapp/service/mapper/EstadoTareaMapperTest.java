package com.miempresa.miapp.service.mapper;

import static com.miempresa.miapp.domain.EstadoTareaAsserts.*;
import static com.miempresa.miapp.domain.EstadoTareaTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class EstadoTareaMapperTest {

    private EstadoTareaMapper estadoTareaMapper;

    @BeforeEach
    void setUp() {
        estadoTareaMapper = new EstadoTareaMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getEstadoTareaSample1();
        var actual = estadoTareaMapper.toEntity(estadoTareaMapper.toDto(expected));
        assertEstadoTareaAllPropertiesEquals(expected, actual);
    }
}
