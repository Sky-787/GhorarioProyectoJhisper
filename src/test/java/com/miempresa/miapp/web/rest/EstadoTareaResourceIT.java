package com.miempresa.miapp.web.rest;

import static com.miempresa.miapp.domain.EstadoTareaAsserts.*;
import static com.miempresa.miapp.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.miempresa.miapp.IntegrationTest;
import com.miempresa.miapp.domain.EstadoTarea;
import com.miempresa.miapp.repository.EstadoTareaRepository;
import com.miempresa.miapp.service.dto.EstadoTareaDTO;
import com.miempresa.miapp.service.mapper.EstadoTareaMapper;
import jakarta.persistence.EntityManager;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integration tests for the {@link EstadoTareaResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class EstadoTareaResourceIT {

    private static final String DEFAULT_NOMBRE = "AAAAAAAAAA";
    private static final String UPDATED_NOMBRE = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/estado-tareas";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private EstadoTareaRepository estadoTareaRepository;

    @Autowired
    private EstadoTareaMapper estadoTareaMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restEstadoTareaMockMvc;

    private EstadoTarea estadoTarea;

    private EstadoTarea insertedEstadoTarea;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static EstadoTarea createEntity() {
        return new EstadoTarea().nombre(DEFAULT_NOMBRE);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static EstadoTarea createUpdatedEntity() {
        return new EstadoTarea().nombre(UPDATED_NOMBRE);
    }

    @BeforeEach
    void initTest() {
        estadoTarea = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedEstadoTarea != null) {
            estadoTareaRepository.delete(insertedEstadoTarea);
            insertedEstadoTarea = null;
        }
    }

    @Test
    @Transactional
    void createEstadoTarea() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the EstadoTarea
        EstadoTareaDTO estadoTareaDTO = estadoTareaMapper.toDto(estadoTarea);
        var returnedEstadoTareaDTO = om.readValue(
            restEstadoTareaMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(estadoTareaDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            EstadoTareaDTO.class
        );

        // Validate the EstadoTarea in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedEstadoTarea = estadoTareaMapper.toEntity(returnedEstadoTareaDTO);
        assertEstadoTareaUpdatableFieldsEquals(returnedEstadoTarea, getPersistedEstadoTarea(returnedEstadoTarea));

        insertedEstadoTarea = returnedEstadoTarea;
    }

    @Test
    @Transactional
    void createEstadoTareaWithExistingId() throws Exception {
        // Create the EstadoTarea with an existing ID
        estadoTarea.setId(1L);
        EstadoTareaDTO estadoTareaDTO = estadoTareaMapper.toDto(estadoTarea);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restEstadoTareaMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(estadoTareaDTO)))
            .andExpect(status().isBadRequest());

        // Validate the EstadoTarea in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkNombreIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        estadoTarea.setNombre(null);

        // Create the EstadoTarea, which fails.
        EstadoTareaDTO estadoTareaDTO = estadoTareaMapper.toDto(estadoTarea);

        restEstadoTareaMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(estadoTareaDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllEstadoTareas() throws Exception {
        // Initialize the database
        insertedEstadoTarea = estadoTareaRepository.saveAndFlush(estadoTarea);

        // Get all the estadoTareaList
        restEstadoTareaMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(estadoTarea.getId().intValue())))
            .andExpect(jsonPath("$.[*].nombre").value(hasItem(DEFAULT_NOMBRE)));
    }

    @Test
    @Transactional
    void getEstadoTarea() throws Exception {
        // Initialize the database
        insertedEstadoTarea = estadoTareaRepository.saveAndFlush(estadoTarea);

        // Get the estadoTarea
        restEstadoTareaMockMvc
            .perform(get(ENTITY_API_URL_ID, estadoTarea.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(estadoTarea.getId().intValue()))
            .andExpect(jsonPath("$.nombre").value(DEFAULT_NOMBRE));
    }

    @Test
    @Transactional
    void getNonExistingEstadoTarea() throws Exception {
        // Get the estadoTarea
        restEstadoTareaMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingEstadoTarea() throws Exception {
        // Initialize the database
        insertedEstadoTarea = estadoTareaRepository.saveAndFlush(estadoTarea);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the estadoTarea
        EstadoTarea updatedEstadoTarea = estadoTareaRepository.findById(estadoTarea.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedEstadoTarea are not directly saved in db
        em.detach(updatedEstadoTarea);
        updatedEstadoTarea.nombre(UPDATED_NOMBRE);
        EstadoTareaDTO estadoTareaDTO = estadoTareaMapper.toDto(updatedEstadoTarea);

        restEstadoTareaMockMvc
            .perform(
                put(ENTITY_API_URL_ID, estadoTareaDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(estadoTareaDTO))
            )
            .andExpect(status().isOk());

        // Validate the EstadoTarea in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedEstadoTareaToMatchAllProperties(updatedEstadoTarea);
    }

    @Test
    @Transactional
    void putNonExistingEstadoTarea() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        estadoTarea.setId(longCount.incrementAndGet());

        // Create the EstadoTarea
        EstadoTareaDTO estadoTareaDTO = estadoTareaMapper.toDto(estadoTarea);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restEstadoTareaMockMvc
            .perform(
                put(ENTITY_API_URL_ID, estadoTareaDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(estadoTareaDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the EstadoTarea in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchEstadoTarea() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        estadoTarea.setId(longCount.incrementAndGet());

        // Create the EstadoTarea
        EstadoTareaDTO estadoTareaDTO = estadoTareaMapper.toDto(estadoTarea);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restEstadoTareaMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(estadoTareaDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the EstadoTarea in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamEstadoTarea() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        estadoTarea.setId(longCount.incrementAndGet());

        // Create the EstadoTarea
        EstadoTareaDTO estadoTareaDTO = estadoTareaMapper.toDto(estadoTarea);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restEstadoTareaMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(estadoTareaDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the EstadoTarea in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateEstadoTareaWithPatch() throws Exception {
        // Initialize the database
        insertedEstadoTarea = estadoTareaRepository.saveAndFlush(estadoTarea);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the estadoTarea using partial update
        EstadoTarea partialUpdatedEstadoTarea = new EstadoTarea();
        partialUpdatedEstadoTarea.setId(estadoTarea.getId());

        restEstadoTareaMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedEstadoTarea.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedEstadoTarea))
            )
            .andExpect(status().isOk());

        // Validate the EstadoTarea in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertEstadoTareaUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedEstadoTarea, estadoTarea),
            getPersistedEstadoTarea(estadoTarea)
        );
    }

    @Test
    @Transactional
    void fullUpdateEstadoTareaWithPatch() throws Exception {
        // Initialize the database
        insertedEstadoTarea = estadoTareaRepository.saveAndFlush(estadoTarea);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the estadoTarea using partial update
        EstadoTarea partialUpdatedEstadoTarea = new EstadoTarea();
        partialUpdatedEstadoTarea.setId(estadoTarea.getId());

        partialUpdatedEstadoTarea.nombre(UPDATED_NOMBRE);

        restEstadoTareaMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedEstadoTarea.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedEstadoTarea))
            )
            .andExpect(status().isOk());

        // Validate the EstadoTarea in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertEstadoTareaUpdatableFieldsEquals(partialUpdatedEstadoTarea, getPersistedEstadoTarea(partialUpdatedEstadoTarea));
    }

    @Test
    @Transactional
    void patchNonExistingEstadoTarea() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        estadoTarea.setId(longCount.incrementAndGet());

        // Create the EstadoTarea
        EstadoTareaDTO estadoTareaDTO = estadoTareaMapper.toDto(estadoTarea);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restEstadoTareaMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, estadoTareaDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(estadoTareaDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the EstadoTarea in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchEstadoTarea() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        estadoTarea.setId(longCount.incrementAndGet());

        // Create the EstadoTarea
        EstadoTareaDTO estadoTareaDTO = estadoTareaMapper.toDto(estadoTarea);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restEstadoTareaMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(estadoTareaDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the EstadoTarea in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamEstadoTarea() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        estadoTarea.setId(longCount.incrementAndGet());

        // Create the EstadoTarea
        EstadoTareaDTO estadoTareaDTO = estadoTareaMapper.toDto(estadoTarea);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restEstadoTareaMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(estadoTareaDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the EstadoTarea in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteEstadoTarea() throws Exception {
        // Initialize the database
        insertedEstadoTarea = estadoTareaRepository.saveAndFlush(estadoTarea);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the estadoTarea
        restEstadoTareaMockMvc
            .perform(delete(ENTITY_API_URL_ID, estadoTarea.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return estadoTareaRepository.count();
    }

    protected void assertIncrementedRepositoryCount(long countBefore) {
        assertThat(countBefore + 1).isEqualTo(getRepositoryCount());
    }

    protected void assertDecrementedRepositoryCount(long countBefore) {
        assertThat(countBefore - 1).isEqualTo(getRepositoryCount());
    }

    protected void assertSameRepositoryCount(long countBefore) {
        assertThat(countBefore).isEqualTo(getRepositoryCount());
    }

    protected EstadoTarea getPersistedEstadoTarea(EstadoTarea estadoTarea) {
        return estadoTareaRepository.findById(estadoTarea.getId()).orElseThrow();
    }

    protected void assertPersistedEstadoTareaToMatchAllProperties(EstadoTarea expectedEstadoTarea) {
        assertEstadoTareaAllPropertiesEquals(expectedEstadoTarea, getPersistedEstadoTarea(expectedEstadoTarea));
    }

    protected void assertPersistedEstadoTareaToMatchUpdatableProperties(EstadoTarea expectedEstadoTarea) {
        assertEstadoTareaAllUpdatablePropertiesEquals(expectedEstadoTarea, getPersistedEstadoTarea(expectedEstadoTarea));
    }
}
