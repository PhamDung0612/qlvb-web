package qlvb.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static qlvb.domain.ChucVuAsserts.*;
import static qlvb.web.rest.TestUtil.createUpdateProxyForBean;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import qlvb.IntegrationTest;
import qlvb.domain.ChucVu;
import qlvb.repository.ChucVuRepository;
import qlvb.service.dto.ChucVuDTO;
import qlvb.service.mapper.ChucVuMapper;

/**
 * Integration tests for the {@link ChucVuResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class ChucVuResourceIT {

    private static final String DEFAULT_MA = "AAAAAAAAAA";
    private static final String UPDATED_MA = "BBBBBBBBBB";

    private static final String DEFAULT_TEN = "AAAAAAAAAA";
    private static final String UPDATED_TEN = "BBBBBBBBBB";

    private static final Integer DEFAULT_CAP_BAC = 1;
    private static final Integer UPDATED_CAP_BAC = 2;

    private static final String ENTITY_API_URL = "/api/chuc-vus";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    @Autowired
    private ObjectMapper om;

    @Autowired
    private ChucVuRepository chucVuRepository;

    @Autowired
    private ChucVuMapper chucVuMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restChucVuMockMvc;

    private ChucVu chucVu;

    private ChucVu insertedChucVu;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ChucVu createEntity() {
        return new ChucVu().ma(DEFAULT_MA).ten(DEFAULT_TEN).capBac(DEFAULT_CAP_BAC);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ChucVu createUpdatedEntity() {
        return new ChucVu().ma(UPDATED_MA).ten(UPDATED_TEN).capBac(UPDATED_CAP_BAC);
    }

    @BeforeEach
    void initTest() {
        chucVu = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedChucVu != null) {
            chucVuRepository.delete(insertedChucVu);
            insertedChucVu = null;
        }
    }

    @Test
    @Transactional
    void createChucVu() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the ChucVu
        ChucVuDTO chucVuDTO = chucVuMapper.toDto(chucVu);
        var returnedChucVuDTO = om.readValue(
            restChucVuMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(chucVuDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            ChucVuDTO.class
        );

        // Validate the ChucVu in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedChucVu = chucVuMapper.toEntity(returnedChucVuDTO);
        assertChucVuUpdatableFieldsEquals(returnedChucVu, getPersistedChucVu(returnedChucVu));

        insertedChucVu = returnedChucVu;
    }

    @Test
    @Transactional
    void createChucVuWithExistingId() throws Exception {
        // Create the ChucVu with an existing ID
        chucVu.setId(1L);
        ChucVuDTO chucVuDTO = chucVuMapper.toDto(chucVu);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restChucVuMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(chucVuDTO)))
            .andExpect(status().isBadRequest());

        // Validate the ChucVu in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkMaIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        chucVu.setMa(null);

        // Create the ChucVu, which fails.
        ChucVuDTO chucVuDTO = chucVuMapper.toDto(chucVu);

        restChucVuMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(chucVuDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkTenIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        chucVu.setTen(null);

        // Create the ChucVu, which fails.
        ChucVuDTO chucVuDTO = chucVuMapper.toDto(chucVu);

        restChucVuMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(chucVuDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkCapBacIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        chucVu.setCapBac(null);

        // Create the ChucVu, which fails.
        ChucVuDTO chucVuDTO = chucVuMapper.toDto(chucVu);

        restChucVuMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(chucVuDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllChucVus() throws Exception {
        // Initialize the database
        insertedChucVu = chucVuRepository.saveAndFlush(chucVu);

        // Get all the chucVuList
        restChucVuMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(chucVu.getId().intValue())))
            .andExpect(jsonPath("$.[*].ma").value(hasItem(DEFAULT_MA)))
            .andExpect(jsonPath("$.[*].ten").value(hasItem(DEFAULT_TEN)))
            .andExpect(jsonPath("$.[*].capBac").value(hasItem(DEFAULT_CAP_BAC)));
    }

    @Test
    @Transactional
    void getChucVu() throws Exception {
        // Initialize the database
        insertedChucVu = chucVuRepository.saveAndFlush(chucVu);

        // Get the chucVu
        restChucVuMockMvc
            .perform(get(ENTITY_API_URL_ID, chucVu.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(chucVu.getId().intValue()))
            .andExpect(jsonPath("$.ma").value(DEFAULT_MA))
            .andExpect(jsonPath("$.ten").value(DEFAULT_TEN))
            .andExpect(jsonPath("$.capBac").value(DEFAULT_CAP_BAC));
    }

    @Test
    @Transactional
    void getNonExistingChucVu() throws Exception {
        // Get the chucVu
        restChucVuMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingChucVu() throws Exception {
        // Initialize the database
        insertedChucVu = chucVuRepository.saveAndFlush(chucVu);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the chucVu
        ChucVu updatedChucVu = chucVuRepository.findById(chucVu.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedChucVu are not directly saved in db
        em.detach(updatedChucVu);
        updatedChucVu.ma(UPDATED_MA).ten(UPDATED_TEN).capBac(UPDATED_CAP_BAC);
        ChucVuDTO chucVuDTO = chucVuMapper.toDto(updatedChucVu);

        restChucVuMockMvc
            .perform(
                put(ENTITY_API_URL_ID, chucVuDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(chucVuDTO))
            )
            .andExpect(status().isOk());

        // Validate the ChucVu in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedChucVuToMatchAllProperties(updatedChucVu);
    }

    @Test
    @Transactional
    void putNonExistingChucVu() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        chucVu.setId(longCount.incrementAndGet());

        // Create the ChucVu
        ChucVuDTO chucVuDTO = chucVuMapper.toDto(chucVu);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restChucVuMockMvc
            .perform(
                put(ENTITY_API_URL_ID, chucVuDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(chucVuDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ChucVu in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchChucVu() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        chucVu.setId(longCount.incrementAndGet());

        // Create the ChucVu
        ChucVuDTO chucVuDTO = chucVuMapper.toDto(chucVu);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restChucVuMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(chucVuDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ChucVu in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamChucVu() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        chucVu.setId(longCount.incrementAndGet());

        // Create the ChucVu
        ChucVuDTO chucVuDTO = chucVuMapper.toDto(chucVu);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restChucVuMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(chucVuDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the ChucVu in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateChucVuWithPatch() throws Exception {
        // Initialize the database
        insertedChucVu = chucVuRepository.saveAndFlush(chucVu);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the chucVu using partial update
        ChucVu partialUpdatedChucVu = new ChucVu();
        partialUpdatedChucVu.setId(chucVu.getId());

        partialUpdatedChucVu.ten(UPDATED_TEN).capBac(UPDATED_CAP_BAC);

        restChucVuMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedChucVu.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedChucVu))
            )
            .andExpect(status().isOk());

        // Validate the ChucVu in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertChucVuUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedChucVu, chucVu), getPersistedChucVu(chucVu));
    }

    @Test
    @Transactional
    void fullUpdateChucVuWithPatch() throws Exception {
        // Initialize the database
        insertedChucVu = chucVuRepository.saveAndFlush(chucVu);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the chucVu using partial update
        ChucVu partialUpdatedChucVu = new ChucVu();
        partialUpdatedChucVu.setId(chucVu.getId());

        partialUpdatedChucVu.ma(UPDATED_MA).ten(UPDATED_TEN).capBac(UPDATED_CAP_BAC);

        restChucVuMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedChucVu.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedChucVu))
            )
            .andExpect(status().isOk());

        // Validate the ChucVu in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertChucVuUpdatableFieldsEquals(partialUpdatedChucVu, getPersistedChucVu(partialUpdatedChucVu));
    }

    @Test
    @Transactional
    void patchNonExistingChucVu() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        chucVu.setId(longCount.incrementAndGet());

        // Create the ChucVu
        ChucVuDTO chucVuDTO = chucVuMapper.toDto(chucVu);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restChucVuMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, chucVuDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(chucVuDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ChucVu in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchChucVu() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        chucVu.setId(longCount.incrementAndGet());

        // Create the ChucVu
        ChucVuDTO chucVuDTO = chucVuMapper.toDto(chucVu);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restChucVuMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(chucVuDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ChucVu in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamChucVu() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        chucVu.setId(longCount.incrementAndGet());

        // Create the ChucVu
        ChucVuDTO chucVuDTO = chucVuMapper.toDto(chucVu);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restChucVuMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(chucVuDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the ChucVu in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteChucVu() throws Exception {
        // Initialize the database
        insertedChucVu = chucVuRepository.saveAndFlush(chucVu);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the chucVu
        restChucVuMockMvc
            .perform(delete(ENTITY_API_URL_ID, chucVu.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return chucVuRepository.count();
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

    protected ChucVu getPersistedChucVu(ChucVu chucVu) {
        return chucVuRepository.findById(chucVu.getId()).orElseThrow();
    }

    protected void assertPersistedChucVuToMatchAllProperties(ChucVu expectedChucVu) {
        assertChucVuAllPropertiesEquals(expectedChucVu, getPersistedChucVu(expectedChucVu));
    }

    protected void assertPersistedChucVuToMatchUpdatableProperties(ChucVu expectedChucVu) {
        assertChucVuAllUpdatablePropertiesEquals(expectedChucVu, getPersistedChucVu(expectedChucVu));
    }
}
