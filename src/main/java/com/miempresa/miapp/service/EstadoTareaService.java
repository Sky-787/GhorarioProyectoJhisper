package com.miempresa.miapp.service;

import com.miempresa.miapp.domain.EstadoTarea;
import com.miempresa.miapp.repository.EstadoTareaRepository;
import com.miempresa.miapp.service.dto.EstadoTareaDTO;
import com.miempresa.miapp.service.mapper.EstadoTareaMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.miempresa.miapp.domain.EstadoTarea}.
 */
@Service
@Transactional
public class EstadoTareaService {

    private static final Logger LOG = LoggerFactory.getLogger(EstadoTareaService.class);

    private final EstadoTareaRepository estadoTareaRepository;

    private final EstadoTareaMapper estadoTareaMapper;

    public EstadoTareaService(EstadoTareaRepository estadoTareaRepository, EstadoTareaMapper estadoTareaMapper) {
        this.estadoTareaRepository = estadoTareaRepository;
        this.estadoTareaMapper = estadoTareaMapper;
    }

    /**
     * Save a estadoTarea.
     *
     * @param estadoTareaDTO the entity to save.
     * @return the persisted entity.
     */
    public EstadoTareaDTO save(EstadoTareaDTO estadoTareaDTO) {
        LOG.debug("Request to save EstadoTarea : {}", estadoTareaDTO);
        EstadoTarea estadoTarea = estadoTareaMapper.toEntity(estadoTareaDTO);
        estadoTarea = estadoTareaRepository.save(estadoTarea);
        return estadoTareaMapper.toDto(estadoTarea);
    }

    /**
     * Update a estadoTarea.
     *
     * @param estadoTareaDTO the entity to save.
     * @return the persisted entity.
     */
    public EstadoTareaDTO update(EstadoTareaDTO estadoTareaDTO) {
        LOG.debug("Request to update EstadoTarea : {}", estadoTareaDTO);
        EstadoTarea estadoTarea = estadoTareaMapper.toEntity(estadoTareaDTO);
        estadoTarea = estadoTareaRepository.save(estadoTarea);
        return estadoTareaMapper.toDto(estadoTarea);
    }

    /**
     * Partially update a estadoTarea.
     *
     * @param estadoTareaDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<EstadoTareaDTO> partialUpdate(EstadoTareaDTO estadoTareaDTO) {
        LOG.debug("Request to partially update EstadoTarea : {}", estadoTareaDTO);

        return estadoTareaRepository
            .findById(estadoTareaDTO.getId())
            .map(existingEstadoTarea -> {
                estadoTareaMapper.partialUpdate(existingEstadoTarea, estadoTareaDTO);

                return existingEstadoTarea;
            })
            .map(estadoTareaRepository::save)
            .map(estadoTareaMapper::toDto);
    }

    /**
     * Get all the estadoTareas.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<EstadoTareaDTO> findAll(Pageable pageable) {
        LOG.debug("Request to get all EstadoTareas");
        return estadoTareaRepository.findAll(pageable).map(estadoTareaMapper::toDto);
    }

    /**
     * Get one estadoTarea by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<EstadoTareaDTO> findOne(Long id) {
        LOG.debug("Request to get EstadoTarea : {}", id);
        return estadoTareaRepository.findById(id).map(estadoTareaMapper::toDto);
    }

    /**
     * Delete the estadoTarea by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete EstadoTarea : {}", id);
        estadoTareaRepository.deleteById(id);
    }
}
