package com.miempresa.miapp.service.mapper;

import com.miempresa.miapp.domain.EstadoTarea;
import com.miempresa.miapp.service.dto.EstadoTareaDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link EstadoTarea} and its DTO {@link EstadoTareaDTO}.
 */
@Mapper(componentModel = "spring")
public interface EstadoTareaMapper extends EntityMapper<EstadoTareaDTO, EstadoTarea> {}
