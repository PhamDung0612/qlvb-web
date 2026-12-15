package qlvb.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static qlvb.domain.SoVanBanAsserts.*;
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
import qlvb.domain.SoVanBan;
import qlvb.domain.enumeration.HuongVanBan;
import qlvb.repository.SoVanBanRepository;
import qlvb.service.SoVanBanService;
import qlvb.service.dto.SoVanBanDTO;
import qlvb.service.mapper.SoVanBanMapper;

/**
 * Integration tests for the {@link SoVanBanResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class SoVanBanResourceIT {

    private static final String DEFAULT_TEN = "AAAAAAAAAA";
    private static final String UPDATED_TEN = "BBBBBBBBBB";

    private static final HuongVanBan DEFAULT_LOAI = HuongVanBan.DI;
    private static final HuongVanBan UPDATED_LOAI = HuongVanBan.DEN;

    private static final Integer DEFAULT_NAM = 1;
    private static final Integer UPDATED_NAM = 2;

    private static final Integer DEFAULT_SO_HIEN_TAI = 1;
    private static final Integer UPDATED_SO_HIEN_TAI = 2;

    private static final String ENTITY_API_URL = "/api/so-van-bans";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    @Autowired
    private ObjectMapper om;

    @Autowired
    private SoVanBanRepository soVanBanRepository;

    @Mock
    private SoVanBanRepository soVanBanRepositoryMock;

    @Autowired
    private SoVanBanMapper soVanBanMapper;

    @Mock
    private SoVanBanService soVanBanServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restSoVanBanMockMvc;

    private SoVanBan soVanBan;

    private SoVanBan insertedSoVanBan;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static SoVanBan createEntity(EntityManager em) {
        SoVanBan soVanBan = new SoVanBan().ten(DEFAULT_TEN).loai(DEFAULT_LOAI).nam(DEFAULT_NAM).soHienTai(DEFAULT_SO_HIEN_TAI);
        // Add required entity
        DonVi donVi;
        if (TestUtil.findAll(em, DonVi.class).isEmpty()) {
            donVi = DonViResourceIT.createEntity();
            em.persist(donVi);
            em.flush();
        } else {
            donVi = TestUtil.findAll(em, DonVi.class).get(0);
        }
        soVanBan.setDonVi(donVi);
        return soVanBan;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static SoVanBan createUpdatedEntity(EntityManager em) {
        SoVanBan updatedSoVanBan = new SoVanBan().ten(UPDATED_TEN).loai(UPDATED_LOAI).nam(UPDATED_NAM).soHienTai(UPDATED_SO_HIEN_TAI);
        // Add required entity
        DonVi donVi;
        if (TestUtil.findAll(em, DonVi.class).isEmpty()) {
            donVi = DonViResourceIT.createUpdatedEntity();
            em.persist(donVi);
            em.flush();
        } else {
            donVi = TestUtil.findAll(em, DonVi.class).get(0);
        }
        updatedSoVanBan.setDonVi(donVi);
        return updatedSoVanBan;
    }

    @BeforeEach
    void initTest() {
        soVanBan = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedSoVanBan != null) {
            soVanBanRepository.delete(insertedSoVanBan);
            insertedSoVanBan = null;
        }
    }

    @Test
    @Transactional
    void createSoVanBan() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the SoVanBan
        SoVanBanDTO soVanBanDTO = soVanBanMapper.toDto(soVanBan);
        var returnedSoVanBanDTO = om.readValue(
            restSoVanBanMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(soVanBanDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            SoVanBanDTO.class
        );

        // Validate the SoVanBan in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedSoVanBan = soVanBanMapper.toEntity(returnedSoVanBanDTO);
        assertSoVanBanUpdatableFieldsEquals(returnedSoVanBan, getPersistedSoVanBan(returnedSoVanBan));

        insertedSoVanBan = returnedSoVanBan;
    }

    @Test
    @Transactional
    void createSoVanBanWithExistingId() throws Exception {
        // Create the SoVanBan with an existing ID
        soVanBan.setId(1L);
        SoVanBanDTO soVanBanDTO = soVanBanMapper.toDto(soVanBan);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restSoVanBanMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(soVanBanDTO)))
            .andExpect(status().isBadRequest());

        // Validate the SoVanBan in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkTenIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        soVanBan.setTen(null);

        // Create the SoVanBan, which fails.
        SoVanBanDTO soVanBanDTO = soVanBanMapper.toDto(soVanBan);

        restSoVanBanMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(soVanBanDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkLoaiIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        soVanBan.setLoai(null);

        // Create the SoVanBan, which fails.
        SoVanBanDTO soVanBanDTO = soVanBanMapper.toDto(soVanBan);

        restSoVanBanMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(soVanBanDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkNamIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        soVanBan.setNam(null);

        // Create the SoVanBan, which fails.
        SoVanBanDTO soVanBanDTO = soVanBanMapper.toDto(soVanBan);

        restSoVanBanMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(soVanBanDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkSoHienTaiIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        soVanBan.setSoHienTai(null);

        // Create the SoVanBan, which fails.
        SoVanBanDTO soVanBanDTO = soVanBanMapper.toDto(soVanBan);

        restSoVanBanMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(soVanBanDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllSoVanBans() throws Exception {
        // Initialize the database
        insertedSoVanBan = soVanBanRepository.saveAndFlush(soVanBan);

        // Get all the soVanBanList
        restSoVanBanMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(soVanBan.getId().intValue())))
            .andExpect(jsonPath("$.[*].ten").value(hasItem(DEFAULT_TEN)))
            .andExpect(jsonPath("$.[*].loai").value(hasItem(DEFAULT_LOAI.toString())))
            .andExpect(jsonPath("$.[*].nam").value(hasItem(DEFAULT_NAM)))
            .andExpect(jsonPath("$.[*].soHienTai").value(hasItem(DEFAULT_SO_HIEN_TAI)));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllSoVanBansWithEagerRelationshipsIsEnabled() throws Exception {
        when(soVanBanServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restSoVanBanMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(soVanBanServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllSoVanBansWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(soVanBanServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restSoVanBanMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(soVanBanRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getSoVanBan() throws Exception {
        // Initialize the database
        insertedSoVanBan = soVanBanRepository.saveAndFlush(soVanBan);

        // Get the soVanBan
        restSoVanBanMockMvc
            .perform(get(ENTITY_API_URL_ID, soVanBan.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(soVanBan.getId().intValue()))
            .andExpect(jsonPath("$.ten").value(DEFAULT_TEN))
            .andExpect(jsonPath("$.loai").value(DEFAULT_LOAI.toString()))
            .andExpect(jsonPath("$.nam").value(DEFAULT_NAM))
            .andExpect(jsonPath("$.soHienTai").value(DEFAULT_SO_HIEN_TAI));
    }

    @Test
    @Transactional
    void getNonExistingSoVanBan() throws Exception {
        // Get the soVanBan
        restSoVanBanMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingSoVanBan() throws Exception {
        // Initialize the database
        insertedSoVanBan = soVanBanRepository.saveAndFlush(soVanBan);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the soVanBan
        SoVanBan updatedSoVanBan = soVanBanRepository.findById(soVanBan.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedSoVanBan are not directly saved in db
        em.detach(updatedSoVanBan);
        updatedSoVanBan.ten(UPDATED_TEN).loai(UPDATED_LOAI).nam(UPDATED_NAM).soHienTai(UPDATED_SO_HIEN_TAI);
        SoVanBanDTO soVanBanDTO = soVanBanMapper.toDto(updatedSoVanBan);

        restSoVanBanMockMvc
            .perform(
                put(ENTITY_API_URL_ID, soVanBanDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(soVanBanDTO))
            )
            .andExpect(status().isOk());

        // Validate the SoVanBan in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedSoVanBanToMatchAllProperties(updatedSoVanBan);
    }

    @Test
    @Transactional
    void putNonExistingSoVanBan() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        soVanBan.setId(longCount.incrementAndGet());

        // Create the SoVanBan
        SoVanBanDTO soVanBanDTO = soVanBanMapper.toDto(soVanBan);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restSoVanBanMockMvc
            .perform(
                put(ENTITY_API_URL_ID, soVanBanDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(soVanBanDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SoVanBan in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchSoVanBan() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        soVanBan.setId(longCount.incrementAndGet());

        // Create the SoVanBan
        SoVanBanDTO soVanBanDTO = soVanBanMapper.toDto(soVanBan);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSoVanBanMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(soVanBanDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SoVanBan in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamSoVanBan() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        soVanBan.setId(longCount.incrementAndGet());

        // Create the SoVanBan
        SoVanBanDTO soVanBanDTO = soVanBanMapper.toDto(soVanBan);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSoVanBanMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(soVanBanDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the SoVanBan in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateSoVanBanWithPatch() throws Exception {
        // Initialize the database
        insertedSoVanBan = soVanBanRepository.saveAndFlush(soVanBan);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the soVanBan using partial update
        SoVanBan partialUpdatedSoVanBan = new SoVanBan();
        partialUpdatedSoVanBan.setId(soVanBan.getId());

        partialUpdatedSoVanBan.loai(UPDATED_LOAI).soHienTai(UPDATED_SO_HIEN_TAI);

        restSoVanBanMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedSoVanBan.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedSoVanBan))
            )
            .andExpect(status().isOk());

        // Validate the SoVanBan in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertSoVanBanUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedSoVanBan, soVanBan), getPersistedSoVanBan(soVanBan));
    }

    @Test
    @Transactional
    void fullUpdateSoVanBanWithPatch() throws Exception {
        // Initialize the database
        insertedSoVanBan = soVanBanRepository.saveAndFlush(soVanBan);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the soVanBan using partial update
        SoVanBan partialUpdatedSoVanBan = new SoVanBan();
        partialUpdatedSoVanBan.setId(soVanBan.getId());

        partialUpdatedSoVanBan.ten(UPDATED_TEN).loai(UPDATED_LOAI).nam(UPDATED_NAM).soHienTai(UPDATED_SO_HIEN_TAI);

        restSoVanBanMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedSoVanBan.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedSoVanBan))
            )
            .andExpect(status().isOk());

        // Validate the SoVanBan in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertSoVanBanUpdatableFieldsEquals(partialUpdatedSoVanBan, getPersistedSoVanBan(partialUpdatedSoVanBan));
    }

    @Test
    @Transactional
    void patchNonExistingSoVanBan() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        soVanBan.setId(longCount.incrementAndGet());

        // Create the SoVanBan
        SoVanBanDTO soVanBanDTO = soVanBanMapper.toDto(soVanBan);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restSoVanBanMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, soVanBanDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(soVanBanDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SoVanBan in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchSoVanBan() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        soVanBan.setId(longCount.incrementAndGet());

        // Create the SoVanBan
        SoVanBanDTO soVanBanDTO = soVanBanMapper.toDto(soVanBan);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSoVanBanMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(soVanBanDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SoVanBan in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamSoVanBan() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        soVanBan.setId(longCount.incrementAndGet());

        // Create the SoVanBan
        SoVanBanDTO soVanBanDTO = soVanBanMapper.toDto(soVanBan);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSoVanBanMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(soVanBanDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the SoVanBan in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteSoVanBan() throws Exception {
        // Initialize the database
        insertedSoVanBan = soVanBanRepository.saveAndFlush(soVanBan);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the soVanBan
        restSoVanBanMockMvc
            .perform(delete(ENTITY_API_URL_ID, soVanBan.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return soVanBanRepository.count();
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

    protected SoVanBan getPersistedSoVanBan(SoVanBan soVanBan) {
        return soVanBanRepository.findById(soVanBan.getId()).orElseThrow();
    }

    protected void assertPersistedSoVanBanToMatchAllProperties(SoVanBan expectedSoVanBan) {
        assertSoVanBanAllPropertiesEquals(expectedSoVanBan, getPersistedSoVanBan(expectedSoVanBan));
    }

    protected void assertPersistedSoVanBanToMatchUpdatableProperties(SoVanBan expectedSoVanBan) {
        assertSoVanBanAllUpdatablePropertiesEquals(expectedSoVanBan, getPersistedSoVanBan(expectedSoVanBan));
    }
}
