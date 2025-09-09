package com.miempresa.miapp.domain;

import static com.miempresa.miapp.domain.EstadoTareaTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.miempresa.miapp.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class EstadoTareaTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(EstadoTarea.class);
        EstadoTarea estadoTarea1 = getEstadoTareaSample1();
        EstadoTarea estadoTarea2 = new EstadoTarea();
        assertThat(estadoTarea1).isNotEqualTo(estadoTarea2);

        estadoTarea2.setId(estadoTarea1.getId());
        assertThat(estadoTarea1).isEqualTo(estadoTarea2);

        estadoTarea2 = getEstadoTareaSample2();
        assertThat(estadoTarea1).isNotEqualTo(estadoTarea2);
    }
}
