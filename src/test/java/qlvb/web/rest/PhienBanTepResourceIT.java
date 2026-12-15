package qlvb.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static qlvb.domain.PhienBanTepAsserts.*;
import static qlvb.web.rest.TestUtil.createUpdateProxyForBean;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import qlvb.IntegrationTest;
import qlvb.domain.PhienBanTep;
import qlvb.domain.TepVanBan;
import qlvb.repository.PhienBanTepRepository;
import qlvb.service.PhienBanTepService;
import qlvb.service.dto.PhienBanTepDTO;
import qlvb.service.mapper.PhienBanTepMapper;

/**
 * Integration tests for the {@link PhienBanTepResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class PhienBanTepResourceIT {

    private static final Integer DEFAULT_PHIEN_BAN = 1;
    private static final Integer UPDATED_PHIEN_BAN = 2;

    private static final String DEFAULT_DUONG_DAN = "AAAAAAAAAA";
    private static final String UPDATED_DUONG_DAN = "BBBBBBBBBB";

    private static final String DEFAULT_MA_BAM = "AAAAAAAAAA";
    private static final String UPDATED_MA_BAM = "BBBBBBBBBB";

    private static final Instant DEFAULT_TAO_LUC = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_TAO_LUC = Instant.ofEpochMilli(1703369096388L);

    private static final String ENTITY_API_URL = "/api/phien-ban-teps";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    @Autowired
    private ObjectMapper om;

    @Autowired
    private PhienBanTepRepository phienBanTepRepository;

    @Mock
    private PhienBanTepRepository phienBanTepRepositoryMock;

    @Autowired
    private PhienBanTepMapper phienBanTepMapper;

    @Mock
    private PhienBanTepService phienBanTepServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restPhienBanTepMockMvc;

    private PhienBanTep phienBanTep;

    private PhienBanTep insertedPhienBanTep;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static PhienBanTep createEntity(EntityManager em) {
        PhienBanTep phienBanTep = new PhienBanTep()
            .phienBan(DEFAULT_PHIEN_BAN)
            .duongDan(DEFAULT_DUONG_DAN)
            .maBam(DEFAULT_MA_BAM)
            .taoLuc(DEFAULT_TAO_LUC);
        // Add required entity
        TepVanBan tepVanBan;
        if (TestUtil.findAll(em, TepVanBan.class).isEmpty()) {
            tepVanBan = TepVanBanResourceIT.createEntity(em);
            em.persist(tepVanBan);
            em.flush();
        } else {
            tepVanBan = TestUtil.findAll(em, TepVanBan.class).get(0);
        }
        phienBanTep.setTepVanBan(tepVanBan);
        return phienBanTep;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static PhienBanTep createUpdatedEntity(EntityManager em) {
        PhienBanTep updatedPhienBanTep = new PhienBanTep()
            .phienBan(UPDATED_PHIEN_BAN)
            .duongDan(UPDATED_DUONG_DAN)
            .maBam(UPDATED_MA_BAM)
            .taoLuc(UPDATED_TAO_LUC);
        // Add required entity
        TepVanBan tepVanBan;
        if (TestUtil.findAll(em, TepVanBan.class).isEmpty()) {
            tepVanBan = TepVanBanResourceIT.createUpdatedEntity(em);
            em.persist(tepVanBan);
            em.flush();
        } else {
            tepVanBan = TestUtil.findAll(em, TepVanBan.class).get(0);
        }
        updatedPhienBanTep.setTepVanBan(tepVanBan);
        return updatedPhienBanTep;
    }

    @BeforeEach
    void initTest() {
        phienBanTep = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedPhienBanTep != null) {
            phienBanTepRepository.delete(insertedPhienBanTep);
            insertedPhienBanTep = null;
        }
    }

    @Test
    @Transactional
    void createPhienBanTep() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the PhienBanTep
        PhienBanTepDTO phienBanTepDTO = phienBanTepMapper.toDto(phienBanTep);
        var returnedPhienBanTepDTO = om.readValue(
            restPhienBanTepMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(phienBanTepDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            PhienBanTepDTO.class
        );

        // Validate the PhienBanTep in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedPhienBanTep = phienBanTepMapper.toEntity(returnedPhienBanTepDTO);
        assertPhienBanTepUpdatableFieldsEquals(returnedPhienBanTep, getPersistedPhienBanTep(returnedPhienBanTep));

        insertedPhienBanTep = returnedPhienBanTep;
    }

    @Test
    @Transactional
    void createPhienBanTepWithExistingId() throws Exception {
        // Create the PhienBanTep with an existing ID
        phienBanTep.setId(1L);
        PhienBanTepDTO phienBanTepDTO = phienBanTepMapper.toDto(phienBanTep);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restPhienBanTepMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(phienBanTepDTO)))
            .andExpect(status().isBadRequest());

        // Validate the PhienBanTep in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkPhienBanIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        phienBanTep.setPhienBan(null);

        // Create the PhienBanTep, which fails.
        PhienBanTepDTO phienBanTepDTO = phienBanTepMapper.toDto(phienBanTep);

        restPhienBanTepMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(phienBanTepDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkDuongDanIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        phienBanTep.setDuongDan(null);

        // Create the PhienBanTep, which fails.
        PhienBanTepDTO phienBanTepDTO = phienBanTepMapper.toDto(phienBanTep);

        restPhienBanTepMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(phienBanTepDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllPhienBanTeps() throws Exception {
        // Initialize the database
        insertedPhienBanTep = phienBanTepRepository.saveAndFlush(phienBanTep);

        // Get all the phienBanTepList
        restPhienBanTepMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(phienBanTep.getId().intValue())))
            .andExpect(jsonPath("$.[*].phienBan").value(hasItem(DEFAULT_PHIEN_BAN)))
            .andExpect(jsonPath("$.[*].duongDan").value(hasItem(DEFAULT_DUONG_DAN)))
            .andExpect(jsonPath("$.[*].maBam").value(hasItem(DEFAULT_MA_BAM)))
            .andExpect(jsonPath("$.[*].taoLuc").value(hasItem(DEFAULT_TAO_LUC.toString())));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllPhienBanTepsWithEagerRelationshipsIsEnabled() throws Exception {
        when(phienBanTepServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restPhienBanTepMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(phienBanTepServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllPhienBanTepsWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(phienBanTepServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restPhienBanTepMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(phienBanTepRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getPhienBanTep() throws Exception {
        // Initialize the database
        insertedPhienBanTep = phienBanTepRepository.saveAndFlush(phienBanTep);

        // Get the phienBanTep
        restPhienBanTepMockMvc
            .perform(get(ENTITY_API_URL_ID, phienBanTep.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(phienBanTep.getId().intValue()))
            .andExpect(jsonPath("$.phienBan").value(DEFAULT_PHIEN_BAN))
            .andExpect(jsonPath("$.duongDan").value(DEFAULT_DUONG_DAN))
            .andExpect(jsonPath("$.maBam").value(DEFAULT_MA_BAM))
            .andExpect(jsonPath("$.taoLuc").value(DEFAULT_TAO_LUC.toString()));
    }

    @Test
    @Transactional
    void getNonExistingPhienBanTep() throws Exception {
        // Get the phienBanTep
        restPhienBanTepMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingPhienBanTep() throws Exception {
        // Initialize the database
        insertedPhienBanTep = phienBanTepRepository.saveAndFlush(phienBanTep);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the phienBanTep
        PhienBanTep updatedPhienBanTep = phienBanTepRepository.findById(phienBanTep.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedPhienBanTep are not directly saved in db
        em.detach(updatedPhienBanTep);
        updatedPhienBanTep.phienBan(UPDATED_PHIEN_BAN).duongDan(UPDATED_DUONG_DAN).maBam(UPDATED_MA_BAM).taoLuc(UPDATED_TAO_LUC);
        PhienBanTepDTO phienBanTepDTO = phienBanTepMapper.toDto(updatedPhienBanTep);

        restPhienBanTepMockMvc
            .perform(
                put(ENTITY_API_URL_ID, phienBanTepDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(phienBanTepDTO))
            )
            .andExpect(status().isOk());

        // Validate the PhienBanTep in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedPhienBanTepToMatchAllProperties(updatedPhienBanTep);
    }

    @Test
    @Transactional
    void putNonExistingPhienBanTep() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        phienBanTep.setId(longCount.incrementAndGet());

        // Create the PhienBanTep
        PhienBanTepDTO phienBanTepDTO = phienBanTepMapper.toDto(phienBanTep);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restPhienBanTepMockMvc
            .perform(
                put(ENTITY_API_URL_ID, phienBanTepDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(phienBanTepDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the PhienBanTep in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchPhienBanTep() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        phienBanTep.setId(longCount.incrementAndGet());

        // Create the PhienBanTep
        PhienBanTepDTO phienBanTepDTO = phienBanTepMapper.toDto(phienBanTep);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPhienBanTepMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(phienBanTepDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the PhienBanTep in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamPhienBanTep() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        phienBanTep.setId(longCount.incrementAndGet());

        // Create the PhienBanTep
        PhienBanTepDTO phienBanTepDTO = phienBanTepMapper.toDto(phienBanTep);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPhienBanTepMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(phienBanTepDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the PhienBanTep in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdatePhienBanTepWithPatch() throws Exception {
        // Initialize the database
        insertedPhienBanTep = phienBanTepRepository.saveAndFlush(phienBanTep);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the phienBanTep using partial update
        PhienBanTep partialUpdatedPhienBanTep = new PhienBanTep();
        partialUpdatedPhienBanTep.setId(phienBanTep.getId());

        partialUpdatedPhienBanTep.duongDan(UPDATED_DUONG_DAN).taoLuc(UPDATED_TAO_LUC);

        restPhienBanTepMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedPhienBanTep.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedPhienBanTep))
            )
            .andExpect(status().isOk());

        // Validate the PhienBanTep in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPhienBanTepUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedPhienBanTep, phienBanTep),
            getPersistedPhienBanTep(phienBanTep)
        );
    }

    @Test
    @Transactional
    void fullUpdatePhienBanTepWithPatch() throws Exception {
        // Initialize the database
        insertedPhienBanTep = phienBanTepRepository.saveAndFlush(phienBanTep);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the phienBanTep using partial update
        PhienBanTep partialUpdatedPhienBanTep = new PhienBanTep();
        partialUpdatedPhienBanTep.setId(phienBanTep.getId());

        partialUpdatedPhienBanTep.phienBan(UPDATED_PHIEN_BAN).duongDan(UPDATED_DUONG_DAN).maBam(UPDATED_MA_BAM).taoLuc(UPDATED_TAO_LUC);

        restPhienBanTepMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedPhienBanTep.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedPhienBanTep))
            )
            .andExpect(status().isOk());

        // Validate the PhienBanTep in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPhienBanTepUpdatableFieldsEquals(partialUpdatedPhienBanTep, getPersistedPhienBanTep(partialUpdatedPhienBanTep));
    }

    @Test
    @Transactional
    void patchNonExistingPhienBanTep() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        phienBanTep.setId(longCount.incrementAndGet());

        // Create the PhienBanTep
        PhienBanTepDTO phienBanTepDTO = phienBanTepMapper.toDto(phienBanTep);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restPhienBanTepMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, phienBanTepDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(phienBanTepDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the PhienBanTep in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchPhienBanTep() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        phienBanTep.setId(longCount.incrementAndGet());

        // Create the PhienBanTep
        PhienBanTepDTO phienBanTepDTO = phienBanTepMapper.toDto(phienBanTep);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPhienBanTepMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(phienBanTepDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the PhienBanTep in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamPhienBanTep() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        phienBanTep.setId(longCount.incrementAndGet());

        // Create the PhienBanTep
        PhienBanTepDTO phienBanTepDTO = phienBanTepMapper.toDto(phienBanTep);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPhienBanTepMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(phienBanTepDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the PhienBanTep in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deletePhienBanTep() throws Exception {
        // Initialize the database
        insertedPhienBanTep = phienBanTepRepository.saveAndFlush(phienBanTep);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the phienBanTep
        restPhienBanTepMockMvc
            .perform(delete(ENTITY_API_URL_ID, phienBanTep.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return phienBanTepRepository.count();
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

    protected PhienBanTep getPersistedPhienBanTep(PhienBanTep phienBanTep) {
        return phienBanTepRepository.findById(phienBanTep.getId()).orElseThrow();
    }

    protected void assertPersistedPhienBanTepToMatchAllProperties(PhienBanTep expectedPhienBanTep) {
        assertPhienBanTepAllPropertiesEquals(expectedPhienBanTep, getPersistedPhienBanTep(expectedPhienBanTep));
    }

    protected void assertPersistedPhienBanTepToMatchUpdatableProperties(PhienBanTep expectedPhienBanTep) {
        assertPhienBanTepAllUpdatablePropertiesEquals(expectedPhienBanTep, getPersistedPhienBanTep(expectedPhienBanTep));
    }
}
