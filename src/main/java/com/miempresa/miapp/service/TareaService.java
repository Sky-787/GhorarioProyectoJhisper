package com.miempresa.miapp.service;

import com.miempresa.miapp.domain.Tarea;
import com.miempresa.miapp.repository.TareaRepository;
import com.miempresa.miapp.service.dto.TareaDTO;
import com.miempresa.miapp.service.mapper.TareaMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.miempresa.miapp.domain.Tarea}.
 */
@Service
@Transactional
public class TareaService {

    private static final Logger LOG = LoggerFactory.getLogger(TareaService.class);

    private final TareaRepository tareaRepository;

    private final TareaMapper tareaMapper;

    public TareaService(TareaRepository tareaRepository, TareaMapper tareaMapper) {
        this.tareaRepository = tareaRepository;
        this.tareaMapper = tareaMapper;
    }

    /**
     * Save a tarea.
     *
     * @param tareaDTO the entity to save.
     * @return the persisted entity.
     */
    public TareaDTO save(TareaDTO tareaDTO) {
        LOG.debug("Request to save Tarea : {}", tareaDTO);
        Tarea tarea = tareaMapper.toEntity(tareaDTO);
        tarea = tareaRepository.save(tarea);
        return tareaMapper.toDto(tarea);
    }

    /**
     * Update a tarea.
     *
     * @param tareaDTO the entity to save.
     * @return the persisted entity.
     */
    public TareaDTO update(TareaDTO tareaDTO) {
        LOG.debug("Request to update Tarea : {}", tareaDTO);
        Tarea tarea = tareaMapper.toEntity(tareaDTO);
        tarea = tareaRepository.save(tarea);
        return tareaMapper.toDto(tarea);
    }

    /**
     * Partially update a tarea.
     *
     * @param tareaDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<TareaDTO> partialUpdate(TareaDTO tareaDTO) {
        LOG.debug("Request to partially update Tarea : {}", tareaDTO);

        return tareaRepository
            .findById(tareaDTO.getId())
            .map(existingTarea -> {
                tareaMapper.partialUpdate(existingTarea, tareaDTO);

                return existingTarea;
            })
            .map(tareaRepository::save)
            .map(tareaMapper::toDto);
    }

    /**
     * Get all the tareas.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<TareaDTO> findAll(Pageable pageable) {
        LOG.debug("Request to get all Tareas");
        return tareaRepository.findAll(pageable).map(tareaMapper::toDto);
    }

    /**
     * Get one tarea by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<TareaDTO> findOne(Long id) {
        LOG.debug("Request to get Tarea : {}", id);
        return tareaRepository.findById(id).map(tareaMapper::toDto);
    }

    /**
     * Delete the tarea by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete Tarea : {}", id);
        tareaRepository.deleteById(id);
    }
}
