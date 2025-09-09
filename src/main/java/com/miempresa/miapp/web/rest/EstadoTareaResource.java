package com.miempresa.miapp.web.rest;

import com.miempresa.miapp.repository.EstadoTareaRepository;
import com.miempresa.miapp.service.EstadoTareaService;
import com.miempresa.miapp.service.dto.EstadoTareaDTO;
import com.miempresa.miapp.web.rest.errors.BadRequestAlertException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.PaginationUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link com.miempresa.miapp.domain.EstadoTarea}.
 */
@RestController
@RequestMapping("/api/estado-tareas")
public class EstadoTareaResource {

    private static final Logger LOG = LoggerFactory.getLogger(EstadoTareaResource.class);

    private static final String ENTITY_NAME = "estadoTarea";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final EstadoTareaService estadoTareaService;

    private final EstadoTareaRepository estadoTareaRepository;

    public EstadoTareaResource(EstadoTareaService estadoTareaService, EstadoTareaRepository estadoTareaRepository) {
        this.estadoTareaService = estadoTareaService;
        this.estadoTareaRepository = estadoTareaRepository;
    }

    /**
     * {@code POST  /estado-tareas} : Create a new estadoTarea.
     *
     * @param estadoTareaDTO the estadoTareaDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new estadoTareaDTO, or with status {@code 400 (Bad Request)} if the estadoTarea has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<EstadoTareaDTO> createEstadoTarea(@Valid @RequestBody EstadoTareaDTO estadoTareaDTO) throws URISyntaxException {
        LOG.debug("REST request to save EstadoTarea : {}", estadoTareaDTO);
        if (estadoTareaDTO.getId() != null) {
            throw new BadRequestAlertException("A new estadoTarea cannot already have an ID", ENTITY_NAME, "idexists");
        }
        estadoTareaDTO = estadoTareaService.save(estadoTareaDTO);
        return ResponseEntity.created(new URI("/api/estado-tareas/" + estadoTareaDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, estadoTareaDTO.getId().toString()))
            .body(estadoTareaDTO);
    }

    /**
     * {@code PUT  /estado-tareas/:id} : Updates an existing estadoTarea.
     *
     * @param id the id of the estadoTareaDTO to save.
     * @param estadoTareaDTO the estadoTareaDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated estadoTareaDTO,
     * or with status {@code 400 (Bad Request)} if the estadoTareaDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the estadoTareaDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<EstadoTareaDTO> updateEstadoTarea(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody EstadoTareaDTO estadoTareaDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update EstadoTarea : {}, {}", id, estadoTareaDTO);
        if (estadoTareaDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, estadoTareaDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!estadoTareaRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        estadoTareaDTO = estadoTareaService.update(estadoTareaDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, estadoTareaDTO.getId().toString()))
            .body(estadoTareaDTO);
    }

    /**
     * {@code PATCH  /estado-tareas/:id} : Partial updates given fields of an existing estadoTarea, field will ignore if it is null
     *
     * @param id the id of the estadoTareaDTO to save.
     * @param estadoTareaDTO the estadoTareaDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated estadoTareaDTO,
     * or with status {@code 400 (Bad Request)} if the estadoTareaDTO is not valid,
     * or with status {@code 404 (Not Found)} if the estadoTareaDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the estadoTareaDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<EstadoTareaDTO> partialUpdateEstadoTarea(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody EstadoTareaDTO estadoTareaDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update EstadoTarea partially : {}, {}", id, estadoTareaDTO);
        if (estadoTareaDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, estadoTareaDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!estadoTareaRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<EstadoTareaDTO> result = estadoTareaService.partialUpdate(estadoTareaDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, estadoTareaDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /estado-tareas} : get all the estadoTareas.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of estadoTareas in body.
     */
    @GetMapping("")
    public ResponseEntity<List<EstadoTareaDTO>> getAllEstadoTareas(@org.springdoc.core.annotations.ParameterObject Pageable pageable) {
        LOG.debug("REST request to get a page of EstadoTareas");
        Page<EstadoTareaDTO> page = estadoTareaService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /estado-tareas/:id} : get the "id" estadoTarea.
     *
     * @param id the id of the estadoTareaDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the estadoTareaDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<EstadoTareaDTO> getEstadoTarea(@PathVariable("id") Long id) {
        LOG.debug("REST request to get EstadoTarea : {}", id);
        Optional<EstadoTareaDTO> estadoTareaDTO = estadoTareaService.findOne(id);
        return ResponseUtil.wrapOrNotFound(estadoTareaDTO);
    }

    /**
     * {@code DELETE  /estado-tareas/:id} : delete the "id" estadoTarea.
     *
     * @param id the id of the estadoTareaDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEstadoTarea(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete EstadoTarea : {}", id);
        estadoTareaService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
