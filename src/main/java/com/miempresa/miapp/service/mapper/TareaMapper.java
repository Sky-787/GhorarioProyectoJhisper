package com.miempresa.miapp.service.mapper;

import com.miempresa.miapp.domain.Tarea;
import com.miempresa.miapp.service.dto.TareaDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Tarea} and its DTO {@link TareaDTO}.
 */
@Mapper(componentModel = "spring")
public interface TareaMapper extends EntityMapper<TareaDTO, Tarea> {}
