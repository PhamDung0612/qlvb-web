package qlvb.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static qlvb.domain.DonViAsserts.*;
import static qlvb.web.rest.TestUtil.createUpdateProxyForBean;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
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
import qlvb.domain.DonVi;
import qlvb.repository.DonViRepository;
import qlvb.service.DonViService;
import qlvb.service.dto.DonViDTO;
import qlvb.service.mapper.DonViMapper;

/**
 * Integration tests for the {@link DonViResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class DonViResourceIT {

    private static final String DEFAULT_MA = "AAAAAAAAAA";
    private static final String UPDATED_MA = "BBBBBBBBBB";

    private static final String DEFAULT_TEN = "AAAAAAAAAA";
    private static final String UPDATED_TEN = "BBBBBBBBBB";

    private static final Integer DEFAULT_THU_TU = 1;
    private static final Integer UPDATED_THU_TU = 2;

    private static final String ENTITY_API_URL = "/api/don-vis";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    @Autowired
    private ObjectMapper om;

    @Autowired
    private DonViRepository donViRepository;

    @Mock
    private DonViRepository donViRepositoryMock;

    @Autowired
    private DonViMapper donViMapper;

    @Mock
    private DonViService donViServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restDonViMockMvc;

    private DonVi donVi;

    private DonVi insertedDonVi;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static DonVi createEntity() {
        return new DonVi().ma(DEFAULT_MA).ten(DEFAULT_TEN).thuTu(DEFAULT_THU_TU);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static DonVi createUpdatedEntity() {
        return new DonVi().ma(UPDATED_MA).ten(UPDATED_TEN).thuTu(UPDATED_THU_TU);
    }

    @BeforeEach
    void initTest() {
        donVi = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedDonVi != null) {
            donViRepository.delete(insertedDonVi);
            insertedDonVi = null;
        }
    }

    @Test
    @Transactional
    void createDonVi() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the DonVi
        DonViDTO donViDTO = donViMapper.toDto(donVi);
        var returnedDonViDTO = om.readValue(
            restDonViMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(donViDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            DonViDTO.class
        );

        // Validate the DonVi in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedDonVi = donViMapper.toEntity(returnedDonViDTO);
        assertDonViUpdatableFieldsEquals(returnedDonVi, getPersistedDonVi(returnedDonVi));

        insertedDonVi = returnedDonVi;
    }

    @Test
    @Transactional
    void createDonViWithExistingId() throws Exception {
        // Create the DonVi with an existing ID
        donVi.setId(1L);
        DonViDTO donViDTO = donViMapper.toDto(donVi);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restDonViMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(donViDTO)))
            .andExpect(status().isBadRequest());

        // Validate the DonVi in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkMaIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        donVi.setMa(null);

        // Create the DonVi, which fails.
        DonViDTO donViDTO = donViMapper.toDto(donVi);

        restDonViMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(donViDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkTenIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        donVi.setTen(null);

        // Create the DonVi, which fails.
        DonViDTO donViDTO = donViMapper.toDto(donVi);

        restDonViMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(donViDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllDonVis() throws Exception {
        // Initialize the database
        insertedDonVi = donViRepository.saveAndFlush(donVi);

        // Get all the donViList
        restDonViMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(donVi.getId().intValue())))
            .andExpect(jsonPath("$.[*].ma").value(hasItem(DEFAULT_MA)))
            .andExpect(jsonPath("$.[*].ten").value(hasItem(DEFAULT_TEN)))
            .andExpect(jsonPath("$.[*].thuTu").value(hasItem(DEFAULT_THU_TU)));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllDonVisWithEagerRelationshipsIsEnabled() throws Exception {
        when(donViServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restDonViMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(donViServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllDonVisWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(donViServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restDonViMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(donViRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getDonVi() throws Exception {
        // Initialize the database
        insertedDonVi = donViRepository.saveAndFlush(donVi);

        // Get the donVi
        restDonViMockMvc
            .perform(get(ENTITY_API_URL_ID, donVi.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(donVi.getId().intValue()))
            .andExpect(jsonPath("$.ma").value(DEFAULT_MA))
            .andExpect(jsonPath("$.ten").value(DEFAULT_TEN))
            .andExpect(jsonPath("$.thuTu").value(DEFAULT_THU_TU));
    }

    @Test
    @Transactional
    void getNonExistingDonVi() throws Exception {
        // Get the donVi
        restDonViMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingDonVi() throws Exception {
        // Initialize the database
        insertedDonVi = donViRepository.saveAndFlush(donVi);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the donVi
        DonVi updatedDonVi = donViRepository.findById(donVi.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedDonVi are not directly saved in db
        em.detach(updatedDonVi);
        updatedDonVi.ma(UPDATED_MA).ten(UPDATED_TEN).thuTu(UPDATED_THU_TU);
        DonViDTO donViDTO = donViMapper.toDto(updatedDonVi);

        restDonViMockMvc
            .perform(
                put(ENTITY_API_URL_ID, donViDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(donViDTO))
            )
            .andExpect(status().isOk());

        // Validate the DonVi in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedDonViToMatchAllProperties(updatedDonVi);
    }

    @Test
    @Transactional
    void putNonExistingDonVi() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        donVi.setId(longCount.incrementAndGet());

        // Create the DonVi
        DonViDTO donViDTO = donViMapper.toDto(donVi);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restDonViMockMvc
            .perform(
                put(ENTITY_API_URL_ID, donViDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(donViDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the DonVi in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchDonVi() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        donVi.setId(longCount.incrementAndGet());

        // Create the DonVi
        DonViDTO donViDTO = donViMapper.toDto(donVi);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restDonViMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(donViDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the DonVi in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamDonVi() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        donVi.setId(longCount.incrementAndGet());

        // Create the DonVi
        DonViDTO donViDTO = donViMapper.toDto(donVi);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restDonViMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(donViDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the DonVi in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateDonViWithPatch() throws Exception {
        // Initialize the database
        insertedDonVi = donViRepository.saveAndFlush(donVi);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the donVi using partial update
        DonVi partialUpdatedDonVi = new DonVi();
        partialUpdatedDonVi.setId(donVi.getId());

        partialUpdatedDonVi.thuTu(UPDATED_THU_TU);

        restDonViMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedDonVi.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedDonVi))
            )
            .andExpect(status().isOk());

        // Validate the DonVi in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertDonViUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedDonVi, donVi), getPersistedDonVi(donVi));
    }

    @Test
    @Transactional
    void fullUpdateDonViWithPatch() throws Exception {
        // Initialize the database
        insertedDonVi = donViRepository.saveAndFlush(donVi);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the donVi using partial update
        DonVi partialUpdatedDonVi = new DonVi();
        partialUpdatedDonVi.setId(donVi.getId());

        partialUpdatedDonVi.ma(UPDATED_MA).ten(UPDATED_TEN).thuTu(UPDATED_THU_TU);

        restDonViMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedDonVi.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedDonVi))
            )
            .andExpect(status().isOk());

        // Validate the DonVi in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertDonViUpdatableFieldsEquals(partialUpdatedDonVi, getPersistedDonVi(partialUpdatedDonVi));
    }

    @Test
    @Transactional
    void patchNonExistingDonVi() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        donVi.setId(longCount.incrementAndGet());

        // Create the DonVi
        DonViDTO donViDTO = donViMapper.toDto(donVi);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restDonViMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, donViDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(donViDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the DonVi in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchDonVi() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        donVi.setId(longCount.incrementAndGet());

        // Create the DonVi
        DonViDTO donViDTO = donViMapper.toDto(donVi);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restDonViMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(donViDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the DonVi in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamDonVi() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        donVi.setId(longCount.incrementAndGet());

        // Create the DonVi
        DonViDTO donViDTO = donViMapper.toDto(donVi);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restDonViMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(donViDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the DonVi in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteDonVi() throws Exception {
        // Initialize the database
        insertedDonVi = donViRepository.saveAndFlush(donVi);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the donVi
        restDonViMockMvc
            .perform(delete(ENTITY_API_URL_ID, donVi.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return donViRepository.count();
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

    protected DonVi getPersistedDonVi(DonVi donVi) {
        return donViRepository.findById(donVi.getId()).orElseThrow();
    }

    protected void assertPersistedDonViToMatchAllProperties(DonVi expectedDonVi) {
        assertDonViAllPropertiesEquals(expectedDonVi, getPersistedDonVi(expectedDonVi));
    }

    protected void assertPersistedDonViToMatchUpdatableProperties(DonVi expectedDonVi) {
        assertDonViAllUpdatablePropertiesEquals(expectedDonVi, getPersistedDonVi(expectedDonVi));
    }
}
