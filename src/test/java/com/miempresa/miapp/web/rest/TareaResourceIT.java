package com.miempresa.miapp.web.rest;

import static com.miempresa.miapp.domain.TareaAsserts.*;
import static com.miempresa.miapp.web.rest.TestUtil.createUpdateProxyForBean;
import static com.miempresa.miapp.web.rest.TestUtil.sameInstant;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.miempresa.miapp.IntegrationTest;
import com.miempresa.miapp.domain.Tarea;
import com.miempresa.miapp.repository.TareaRepository;
import com.miempresa.miapp.service.dto.TareaDTO;
import com.miempresa.miapp.service.mapper.TareaMapper;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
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
 * Integration tests for the {@link TareaResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class TareaResourceIT {

    private static final String DEFAULT_TITULO = "AAAAAAAAAA";
    private static final String UPDATED_TITULO = "BBBBBBBBBB";

    private static final String DEFAULT_DESCRIPCION = "AAAAAAAAAA";
    private static final String UPDATED_DESCRIPCION = "BBBBBBBBBB";

    private static final Instant DEFAULT_FECHA_CREACION = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_FECHA_CREACION = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final ZonedDateTime DEFAULT_FECHA_LIMITE = ZonedDateTime.ofInstant(Instant.ofEpochMilli(0L), ZoneOffset.UTC);
    private static final ZonedDateTime UPDATED_FECHA_LIMITE = ZonedDateTime.now(ZoneId.systemDefault()).withNano(0);

    private static final String ENTITY_API_URL = "/api/tareas";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private TareaRepository tareaRepository;

    @Autowired
    private TareaMapper tareaMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restTareaMockMvc;

    private Tarea tarea;

    private Tarea insertedTarea;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Tarea createEntity() {
        return new Tarea()
            .titulo(DEFAULT_TITULO)
            .descripcion(DEFAULT_DESCRIPCION)
            .fechaCreacion(DEFAULT_FECHA_CREACION)
            .fechaLimite(DEFAULT_FECHA_LIMITE);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Tarea createUpdatedEntity() {
        return new Tarea()
            .titulo(UPDATED_TITULO)
            .descripcion(UPDATED_DESCRIPCION)
            .fechaCreacion(UPDATED_FECHA_CREACION)
            .fechaLimite(UPDATED_FECHA_LIMITE);
    }

    @BeforeEach
    void initTest() {
        tarea = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedTarea != null) {
            tareaRepository.delete(insertedTarea);
            insertedTarea = null;
        }
    }

    @Test
    @Transactional
    void createTarea() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Tarea
        TareaDTO tareaDTO = tareaMapper.toDto(tarea);
        var returnedTareaDTO = om.readValue(
            restTareaMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(tareaDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            TareaDTO.class
        );

        // Validate the Tarea in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedTarea = tareaMapper.toEntity(returnedTareaDTO);
        assertTareaUpdatableFieldsEquals(returnedTarea, getPersistedTarea(returnedTarea));

        insertedTarea = returnedTarea;
    }

    @Test
    @Transactional
    void createTareaWithExistingId() throws Exception {
        // Create the Tarea with an existing ID
        tarea.setId(1L);
        TareaDTO tareaDTO = tareaMapper.toDto(tarea);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restTareaMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(tareaDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Tarea in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkTituloIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        tarea.setTitulo(null);

        // Create the Tarea, which fails.
        TareaDTO tareaDTO = tareaMapper.toDto(tarea);

        restTareaMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(tareaDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllTareas() throws Exception {
        // Initialize the database
        insertedTarea = tareaRepository.saveAndFlush(tarea);

        // Get all the tareaList
        restTareaMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(tarea.getId().intValue())))
            .andExpect(jsonPath("$.[*].titulo").value(hasItem(DEFAULT_TITULO)))
            .andExpect(jsonPath("$.[*].descripcion").value(hasItem(DEFAULT_DESCRIPCION)))
            .andExpect(jsonPath("$.[*].fechaCreacion").value(hasItem(DEFAULT_FECHA_CREACION.toString())))
            .andExpect(jsonPath("$.[*].fechaLimite").value(hasItem(sameInstant(DEFAULT_FECHA_LIMITE))));
    }

    @Test
    @Transactional
    void getTarea() throws Exception {
        // Initialize the database
        insertedTarea = tareaRepository.saveAndFlush(tarea);

        // Get the tarea
        restTareaMockMvc
            .perform(get(ENTITY_API_URL_ID, tarea.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(tarea.getId().intValue()))
            .andExpect(jsonPath("$.titulo").value(DEFAULT_TITULO))
            .andExpect(jsonPath("$.descripcion").value(DEFAULT_DESCRIPCION))
            .andExpect(jsonPath("$.fechaCreacion").value(DEFAULT_FECHA_CREACION.toString()))
            .andExpect(jsonPath("$.fechaLimite").value(sameInstant(DEFAULT_FECHA_LIMITE)));
    }

    @Test
    @Transactional
    void getNonExistingTarea() throws Exception {
        // Get the tarea
        restTareaMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingTarea() throws Exception {
        // Initialize the database
        insertedTarea = tareaRepository.saveAndFlush(tarea);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the tarea
        Tarea updatedTarea = tareaRepository.findById(tarea.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedTarea are not directly saved in db
        em.detach(updatedTarea);
        updatedTarea
            .titulo(UPDATED_TITULO)
            .descripcion(UPDATED_DESCRIPCION)
            .fechaCreacion(UPDATED_FECHA_CREACION)
            .fechaLimite(UPDATED_FECHA_LIMITE);
        TareaDTO tareaDTO = tareaMapper.toDto(updatedTarea);

        restTareaMockMvc
            .perform(
                put(ENTITY_API_URL_ID, tareaDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(tareaDTO))
            )
            .andExpect(status().isOk());

        // Validate the Tarea in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedTareaToMatchAllProperties(updatedTarea);
    }

    @Test
    @Transactional
    void putNonExistingTarea() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        tarea.setId(longCount.incrementAndGet());

        // Create the Tarea
        TareaDTO tareaDTO = tareaMapper.toDto(tarea);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restTareaMockMvc
            .perform(
                put(ENTITY_API_URL_ID, tareaDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(tareaDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Tarea in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchTarea() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        tarea.setId(longCount.incrementAndGet());

        // Create the Tarea
        TareaDTO tareaDTO = tareaMapper.toDto(tarea);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTareaMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(tareaDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Tarea in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamTarea() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        tarea.setId(longCount.incrementAndGet());

        // Create the Tarea
        TareaDTO tareaDTO = tareaMapper.toDto(tarea);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTareaMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(tareaDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Tarea in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateTareaWithPatch() throws Exception {
        // Initialize the database
        insertedTarea = tareaRepository.saveAndFlush(tarea);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the tarea using partial update
        Tarea partialUpdatedTarea = new Tarea();
        partialUpdatedTarea.setId(tarea.getId());

        partialUpdatedTarea.descripcion(UPDATED_DESCRIPCION).fechaLimite(UPDATED_FECHA_LIMITE);

        restTareaMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedTarea.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedTarea))
            )
            .andExpect(status().isOk());

        // Validate the Tarea in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertTareaUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedTarea, tarea), getPersistedTarea(tarea));
    }

    @Test
    @Transactional
    void fullUpdateTareaWithPatch() throws Exception {
        // Initialize the database
        insertedTarea = tareaRepository.saveAndFlush(tarea);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the tarea using partial update
        Tarea partialUpdatedTarea = new Tarea();
        partialUpdatedTarea.setId(tarea.getId());

        partialUpdatedTarea
            .titulo(UPDATED_TITULO)
            .descripcion(UPDATED_DESCRIPCION)
            .fechaCreacion(UPDATED_FECHA_CREACION)
            .fechaLimite(UPDATED_FECHA_LIMITE);

        restTareaMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedTarea.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedTarea))
            )
            .andExpect(status().isOk());

        // Validate the Tarea in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertTareaUpdatableFieldsEquals(partialUpdatedTarea, getPersistedTarea(partialUpdatedTarea));
    }

    @Test
    @Transactional
    void patchNonExistingTarea() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        tarea.setId(longCount.incrementAndGet());

        // Create the Tarea
        TareaDTO tareaDTO = tareaMapper.toDto(tarea);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restTareaMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, tareaDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(tareaDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Tarea in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchTarea() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        tarea.setId(longCount.incrementAndGet());

        // Create the Tarea
        TareaDTO tareaDTO = tareaMapper.toDto(tarea);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTareaMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(tareaDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Tarea in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamTarea() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        tarea.setId(longCount.incrementAndGet());

        // Create the Tarea
        TareaDTO tareaDTO = tareaMapper.toDto(tarea);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTareaMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(tareaDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Tarea in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteTarea() throws Exception {
        // Initialize the database
        insertedTarea = tareaRepository.saveAndFlush(tarea);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the tarea
        restTareaMockMvc
            .perform(delete(ENTITY_API_URL_ID, tarea.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return tareaRepository.count();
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

    protected Tarea getPersistedTarea(Tarea tarea) {
        return tareaRepository.findById(tarea.getId()).orElseThrow();
    }

    protected void assertPersistedTareaToMatchAllProperties(Tarea expectedTarea) {
        assertTareaAllPropertiesEquals(expectedTarea, getPersistedTarea(expectedTarea));
    }

    protected void assertPersistedTareaToMatchUpdatableProperties(Tarea expectedTarea) {
        assertTareaAllUpdatablePropertiesEquals(expectedTarea, getPersistedTarea(expectedTarea));
    }
}
