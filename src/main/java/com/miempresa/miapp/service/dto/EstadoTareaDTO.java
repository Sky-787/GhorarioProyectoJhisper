package com.miempresa.miapp.service.dto;

import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.Objects;

/**
 * A DTO for the {@link com.miempresa.miapp.domain.EstadoTarea} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class EstadoTareaDTO implements Serializable {

    private Long id;

    @NotNull
    private String nombre;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof EstadoTareaDTO)) {
            return false;
        }

        EstadoTareaDTO estadoTareaDTO = (EstadoTareaDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, estadoTareaDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "EstadoTareaDTO{" +
            "id=" + getId() +
            ", nombre='" + getNombre() + "'" +
            "}";
    }
}
