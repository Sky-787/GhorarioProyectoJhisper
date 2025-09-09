package com.miempresa.miapp.repository;

import com.miempresa.miapp.domain.EstadoTarea;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the EstadoTarea entity.
 */
@SuppressWarnings("unused")
@Repository
public interface EstadoTareaRepository extends JpaRepository<EstadoTarea, Long> {}
