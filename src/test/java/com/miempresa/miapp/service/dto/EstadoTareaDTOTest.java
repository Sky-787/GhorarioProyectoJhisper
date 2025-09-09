package com.miempresa.miapp.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.miempresa.miapp.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class EstadoTareaDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(EstadoTareaDTO.class);
        EstadoTareaDTO estadoTareaDTO1 = new EstadoTareaDTO();
        estadoTareaDTO1.setId(1L);
        EstadoTareaDTO estadoTareaDTO2 = new EstadoTareaDTO();
        assertThat(estadoTareaDTO1).isNotEqualTo(estadoTareaDTO2);
        estadoTareaDTO2.setId(estadoTareaDTO1.getId());
        assertThat(estadoTareaDTO1).isEqualTo(estadoTareaDTO2);
        estadoTareaDTO2.setId(2L);
        assertThat(estadoTareaDTO1).isNotEqualTo(estadoTareaDTO2);
        estadoTareaDTO1.setId(null);
        assertThat(estadoTareaDTO1).isNotEqualTo(estadoTareaDTO2);
    }
}
