package qlvb.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static qlvb.domain.TepVanBanAsserts.*;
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
import qlvb.domain.TepVanBan;
import qlvb.domain.VanBan;
import qlvb.domain.enumeration.TrangThaiKyTep;
import qlvb.repository.TepVanBanRepository;
import qlvb.service.TepVanBanService;
import qlvb.service.dto.TepVanBanDTO;
import qlvb.service.mapper.TepVanBanMapper;

/**
 * Integration tests for the {@link TepVanBanResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class TepVanBanResourceIT {

    private static final String DEFAULT_TEN_TEP = "AAAAAAAAAA";
    private static final String UPDATED_TEN_TEP = "BBBBBBBBBB";

    private static final String DEFAULT_DUONG_DAN = "AAAAAAAAAA";
    private static final String UPDATED_DUONG_DAN = "BBBBBBBBBB";

    private static final Long DEFAULT_KICH_THUOC = 1L;
    private static final Long UPDATED_KICH_THUOC = 2L;

    private static final String DEFAULT_MA_BAM = "AAAAAAAAAA";
    private static final String UPDATED_MA_BAM = "BBBBBBBBBB";

    private static final TrangThaiKyTep DEFAULT_TRANG_THAI_KY = TrangThaiKyTep.CHUA_KY;
    private static final TrangThaiKyTep UPDATED_TRANG_THAI_KY = TrangThaiKyTep.DANG_KY;

    private static final String ENTITY_API_URL = "/api/tep-van-bans";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    @Autowired
    private ObjectMapper om;

    @Autowired
    private TepVanBanRepository tepVanBanRepository;

    @Mock
    private TepVanBanRepository tepVanBanRepositoryMock;

    @Autowired
    private TepVanBanMapper tepVanBanMapper;

    @Mock
    private TepVanBanService tepVanBanServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restTepVanBanMockMvc;

    private TepVanBan tepVanBan;

    private TepVanBan insertedTepVanBan;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static TepVanBan createEntity(EntityManager em) {
        TepVanBan tepVanBan = new TepVanBan()
            .tenTep(DEFAULT_TEN_TEP)
            .duongDan(DEFAULT_DUONG_DAN)
            .kichThuoc(DEFAULT_KICH_THUOC)
            .maBam(DEFAULT_MA_BAM)
            .trangThaiKy(DEFAULT_TRANG_THAI_KY);
        // Add required entity
        VanBan vanBan;
        if (TestUtil.findAll(em, VanBan.class).isEmpty()) {
            vanBan = VanBanResourceIT.createEntity(em);
            em.persist(vanBan);
            em.flush();
        } else {
            vanBan = TestUtil.findAll(em, VanBan.class).get(0);
        }
        tepVanBan.setVanBan(vanBan);
        return tepVanBan;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static TepVanBan createUpdatedEntity(EntityManager em) {
        TepVanBan updatedTepVanBan = new TepVanBan()
            .tenTep(UPDATED_TEN_TEP)
            .duongDan(UPDATED_DUONG_DAN)
            .kichThuoc(UPDATED_KICH_THUOC)
            .maBam(UPDATED_MA_BAM)
            .trangThaiKy(UPDATED_TRANG_THAI_KY);
        // Add required entity
        VanBan vanBan;
        if (TestUtil.findAll(em, VanBan.class).isEmpty()) {
            vanBan = VanBanResourceIT.createUpdatedEntity(em);
            em.persist(vanBan);
            em.flush();
        } else {
            vanBan = TestUtil.findAll(em, VanBan.class).get(0);
        }
        updatedTepVanBan.setVanBan(vanBan);
        return updatedTepVanBan;
    }

    @BeforeEach
    void initTest() {
        tepVanBan = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedTepVanBan != null) {
            tepVanBanRepository.delete(insertedTepVanBan);
            insertedTepVanBan = null;
        }
    }

    @Test
    @Transactional
    void createTepVanBan() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the TepVanBan
        TepVanBanDTO tepVanBanDTO = tepVanBanMapper.toDto(tepVanBan);
        var returnedTepVanBanDTO = om.readValue(
            restTepVanBanMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(tepVanBanDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            TepVanBanDTO.class
        );

        // Validate the TepVanBan in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedTepVanBan = tepVanBanMapper.toEntity(returnedTepVanBanDTO);
        assertTepVanBanUpdatableFieldsEquals(returnedTepVanBan, getPersistedTepVanBan(returnedTepVanBan));

        insertedTepVanBan = returnedTepVanBan;
    }

    @Test
    @Transactional
    void createTepVanBanWithExistingId() throws Exception {
        // Create the TepVanBan with an existing ID
        tepVanBan.setId(1L);
        TepVanBanDTO tepVanBanDTO = tepVanBanMapper.toDto(tepVanBan);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restTepVanBanMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(tepVanBanDTO)))
            .andExpect(status().isBadRequest());

        // Validate the TepVanBan in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkTenTepIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        tepVanBan.setTenTep(null);

        // Create the TepVanBan, which fails.
        TepVanBanDTO tepVanBanDTO = tepVanBanMapper.toDto(tepVanBan);

        restTepVanBanMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(tepVanBanDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkDuongDanIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        tepVanBan.setDuongDan(null);

        // Create the TepVanBan, which fails.
        TepVanBanDTO tepVanBanDTO = tepVanBanMapper.toDto(tepVanBan);

        restTepVanBanMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(tepVanBanDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkTrangThaiKyIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        tepVanBan.setTrangThaiKy(null);

        // Create the TepVanBan, which fails.
        TepVanBanDTO tepVanBanDTO = tepVanBanMapper.toDto(tepVanBan);

        restTepVanBanMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(tepVanBanDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllTepVanBans() throws Exception {
        // Initialize the database
        insertedTepVanBan = tepVanBanRepository.saveAndFlush(tepVanBan);

        // Get all the tepVanBanList
        restTepVanBanMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(tepVanBan.getId().intValue())))
            .andExpect(jsonPath("$.[*].tenTep").value(hasItem(DEFAULT_TEN_TEP)))
            .andExpect(jsonPath("$.[*].duongDan").value(hasItem(DEFAULT_DUONG_DAN)))
            .andExpect(jsonPath("$.[*].kichThuoc").value(hasItem(DEFAULT_KICH_THUOC.intValue())))
            .andExpect(jsonPath("$.[*].maBam").value(hasItem(DEFAULT_MA_BAM)))
            .andExpect(jsonPath("$.[*].trangThaiKy").value(hasItem(DEFAULT_TRANG_THAI_KY.toString())));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllTepVanBansWithEagerRelationshipsIsEnabled() throws Exception {
        when(tepVanBanServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restTepVanBanMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(tepVanBanServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllTepVanBansWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(tepVanBanServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restTepVanBanMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(tepVanBanRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getTepVanBan() throws Exception {
        // Initialize the database
        insertedTepVanBan = tepVanBanRepository.saveAndFlush(tepVanBan);

        // Get the tepVanBan
        restTepVanBanMockMvc
            .perform(get(ENTITY_API_URL_ID, tepVanBan.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(tepVanBan.getId().intValue()))
            .andExpect(jsonPath("$.tenTep").value(DEFAULT_TEN_TEP))
            .andExpect(jsonPath("$.duongDan").value(DEFAULT_DUONG_DAN))
            .andExpect(jsonPath("$.kichThuoc").value(DEFAULT_KICH_THUOC.intValue()))
            .andExpect(jsonPath("$.maBam").value(DEFAULT_MA_BAM))
            .andExpect(jsonPath("$.trangThaiKy").value(DEFAULT_TRANG_THAI_KY.toString()));
    }

    @Test
    @Transactional
    void getNonExistingTepVanBan() throws Exception {
        // Get the tepVanBan
        restTepVanBanMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingTepVanBan() throws Exception {
        // Initialize the database
        insertedTepVanBan = tepVanBanRepository.saveAndFlush(tepVanBan);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the tepVanBan
        TepVanBan updatedTepVanBan = tepVanBanRepository.findById(tepVanBan.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedTepVanBan are not directly saved in db
        em.detach(updatedTepVanBan);
        updatedTepVanBan
            .tenTep(UPDATED_TEN_TEP)
            .duongDan(UPDATED_DUONG_DAN)
            .kichThuoc(UPDATED_KICH_THUOC)
            .maBam(UPDATED_MA_BAM)
            .trangThaiKy(UPDATED_TRANG_THAI_KY);
        TepVanBanDTO tepVanBanDTO = tepVanBanMapper.toDto(updatedTepVanBan);

        restTepVanBanMockMvc
            .perform(
                put(ENTITY_API_URL_ID, tepVanBanDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(tepVanBanDTO))
            )
            .andExpect(status().isOk());

        // Validate the TepVanBan in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedTepVanBanToMatchAllProperties(updatedTepVanBan);
    }

    @Test
    @Transactional
    void putNonExistingTepVanBan() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        tepVanBan.setId(longCount.incrementAndGet());

        // Create the TepVanBan
        TepVanBanDTO tepVanBanDTO = tepVanBanMapper.toDto(tepVanBan);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restTepVanBanMockMvc
            .perform(
                put(ENTITY_API_URL_ID, tepVanBanDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(tepVanBanDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the TepVanBan in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchTepVanBan() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        tepVanBan.setId(longCount.incrementAndGet());

        // Create the TepVanBan
        TepVanBanDTO tepVanBanDTO = tepVanBanMapper.toDto(tepVanBan);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTepVanBanMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(tepVanBanDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the TepVanBan in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamTepVanBan() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        tepVanBan.setId(longCount.incrementAndGet());

        // Create the TepVanBan
        TepVanBanDTO tepVanBanDTO = tepVanBanMapper.toDto(tepVanBan);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTepVanBanMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(tepVanBanDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the TepVanBan in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateTepVanBanWithPatch() throws Exception {
        // Initialize the database
        insertedTepVanBan = tepVanBanRepository.saveAndFlush(tepVanBan);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the tepVanBan using partial update
        TepVanBan partialUpdatedTepVanBan = new TepVanBan();
        partialUpdatedTepVanBan.setId(tepVanBan.getId());

        partialUpdatedTepVanBan.tenTep(UPDATED_TEN_TEP).duongDan(UPDATED_DUONG_DAN);

        restTepVanBanMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedTepVanBan.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedTepVanBan))
            )
            .andExpect(status().isOk());

        // Validate the TepVanBan in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertTepVanBanUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedTepVanBan, tepVanBan),
            getPersistedTepVanBan(tepVanBan)
        );
    }

    @Test
    @Transactional
    void fullUpdateTepVanBanWithPatch() throws Exception {
        // Initialize the database
        insertedTepVanBan = tepVanBanRepository.saveAndFlush(tepVanBan);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the tepVanBan using partial update
        TepVanBan partialUpdatedTepVanBan = new TepVanBan();
        partialUpdatedTepVanBan.setId(tepVanBan.getId());

        partialUpdatedTepVanBan
            .tenTep(UPDATED_TEN_TEP)
            .duongDan(UPDATED_DUONG_DAN)
            .kichThuoc(UPDATED_KICH_THUOC)
            .maBam(UPDATED_MA_BAM)
            .trangThaiKy(UPDATED_TRANG_THAI_KY);

        restTepVanBanMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedTepVanBan.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedTepVanBan))
            )
            .andExpect(status().isOk());

        // Validate the TepVanBan in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertTepVanBanUpdatableFieldsEquals(partialUpdatedTepVanBan, getPersistedTepVanBan(partialUpdatedTepVanBan));
    }

    @Test
    @Transactional
    void patchNonExistingTepVanBan() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        tepVanBan.setId(longCount.incrementAndGet());

        // Create the TepVanBan
        TepVanBanDTO tepVanBanDTO = tepVanBanMapper.toDto(tepVanBan);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restTepVanBanMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, tepVanBanDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(tepVanBanDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the TepVanBan in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchTepVanBan() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        tepVanBan.setId(longCount.incrementAndGet());

        // Create the TepVanBan
        TepVanBanDTO tepVanBanDTO = tepVanBanMapper.toDto(tepVanBan);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTepVanBanMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(tepVanBanDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the TepVanBan in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamTepVanBan() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        tepVanBan.setId(longCount.incrementAndGet());

        // Create the TepVanBan
        TepVanBanDTO tepVanBanDTO = tepVanBanMapper.toDto(tepVanBan);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTepVanBanMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(tepVanBanDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the TepVanBan in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteTepVanBan() throws Exception {
        // Initialize the database
        insertedTepVanBan = tepVanBanRepository.saveAndFlush(tepVanBan);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the tepVanBan
        restTepVanBanMockMvc
            .perform(delete(ENTITY_API_URL_ID, tepVanBan.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return tepVanBanRepository.count();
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

    protected TepVanBan getPersistedTepVanBan(TepVanBan tepVanBan) {
        return tepVanBanRepository.findById(tepVanBan.getId()).orElseThrow();
    }

    protected void assertPersistedTepVanBanToMatchAllProperties(TepVanBan expectedTepVanBan) {
        assertTepVanBanAllPropertiesEquals(expectedTepVanBan, getPersistedTepVanBan(expectedTepVanBan));
    }

    protected void assertPersistedTepVanBanToMatchUpdatableProperties(TepVanBan expectedTepVanBan) {
        assertTepVanBanAllUpdatablePropertiesEquals(expectedTepVanBan, getPersistedTepVanBan(expectedTepVanBan));
    }
}
