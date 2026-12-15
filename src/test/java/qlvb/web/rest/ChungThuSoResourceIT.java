package qlvb.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static qlvb.domain.ChungThuSoAsserts.*;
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
import qlvb.domain.ChungThuSo;
import qlvb.domain.NguoiDung;
import qlvb.domain.enumeration.TrangThaiChungThu;
import qlvb.repository.ChungThuSoRepository;
import qlvb.service.ChungThuSoService;
import qlvb.service.dto.ChungThuSoDTO;
import qlvb.service.mapper.ChungThuSoMapper;

/**
 * Integration tests for the {@link ChungThuSoResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class ChungThuSoResourceIT {

    private static final String DEFAULT_SO_SERIAL = "AAAAAAAAAA";
    private static final String UPDATED_SO_SERIAL = "BBBBBBBBBB";

    private static final String DEFAULT_CHU_THE = "AAAAAAAAAA";
    private static final String UPDATED_CHU_THE = "BBBBBBBBBB";

    private static final String DEFAULT_TO_CHUC_CAP = "AAAAAAAAAA";
    private static final String UPDATED_TO_CHUC_CAP = "BBBBBBBBBB";

    private static final Instant DEFAULT_HIEU_LUC_TU = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_HIEU_LUC_TU = Instant.ofEpochMilli(1703369096388L);

    private static final Instant DEFAULT_HIEU_LUC_DEN = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_HIEU_LUC_DEN = Instant.ofEpochMilli(1703369096388L);

    private static final String DEFAULT_DUONG_DAN_TEP = "AAAAAAAAAA";
    private static final String UPDATED_DUONG_DAN_TEP = "BBBBBBBBBB";

    private static final String DEFAULT_MAT_KHAU_TEP = "AAAAAAAAAA";
    private static final String UPDATED_MAT_KHAU_TEP = "BBBBBBBBBB";

    private static final TrangThaiChungThu DEFAULT_TRANG_THAI = TrangThaiChungThu.HOAT_DONG;
    private static final TrangThaiChungThu UPDATED_TRANG_THAI = TrangThaiChungThu.THU_HOI;

    private static final String ENTITY_API_URL = "/api/chung-thu-sos";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    @Autowired
    private ObjectMapper om;

    @Autowired
    private ChungThuSoRepository chungThuSoRepository;

    @Mock
    private ChungThuSoRepository chungThuSoRepositoryMock;

    @Autowired
    private ChungThuSoMapper chungThuSoMapper;

    @Mock
    private ChungThuSoService chungThuSoServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restChungThuSoMockMvc;

    private ChungThuSo chungThuSo;

    private ChungThuSo insertedChungThuSo;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ChungThuSo createEntity(EntityManager em) {
        ChungThuSo chungThuSo = new ChungThuSo()
            .soSerial(DEFAULT_SO_SERIAL)
            .chuThe(DEFAULT_CHU_THE)
            .toChucCap(DEFAULT_TO_CHUC_CAP)
            .hieuLucTu(DEFAULT_HIEU_LUC_TU)
            .hieuLucDen(DEFAULT_HIEU_LUC_DEN)
            .duongDanTep(DEFAULT_DUONG_DAN_TEP)
            .matKhauTep(DEFAULT_MAT_KHAU_TEP)
            .trangThai(DEFAULT_TRANG_THAI);
        // Add required entity
        NguoiDung nguoiDung;
        if (TestUtil.findAll(em, NguoiDung.class).isEmpty()) {
            nguoiDung = NguoiDungResourceIT.createEntity();
            em.persist(nguoiDung);
            em.flush();
        } else {
            nguoiDung = TestUtil.findAll(em, NguoiDung.class).get(0);
        }
        chungThuSo.setNguoiDung(nguoiDung);
        return chungThuSo;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ChungThuSo createUpdatedEntity(EntityManager em) {
        ChungThuSo updatedChungThuSo = new ChungThuSo()
            .soSerial(UPDATED_SO_SERIAL)
            .chuThe(UPDATED_CHU_THE)
            .toChucCap(UPDATED_TO_CHUC_CAP)
            .hieuLucTu(UPDATED_HIEU_LUC_TU)
            .hieuLucDen(UPDATED_HIEU_LUC_DEN)
            .duongDanTep(UPDATED_DUONG_DAN_TEP)
            .matKhauTep(UPDATED_MAT_KHAU_TEP)
            .trangThai(UPDATED_TRANG_THAI);
        // Add required entity
        NguoiDung nguoiDung;
        if (TestUtil.findAll(em, NguoiDung.class).isEmpty()) {
            nguoiDung = NguoiDungResourceIT.createUpdatedEntity();
            em.persist(nguoiDung);
            em.flush();
        } else {
            nguoiDung = TestUtil.findAll(em, NguoiDung.class).get(0);
        }
        updatedChungThuSo.setNguoiDung(nguoiDung);
        return updatedChungThuSo;
    }

    @BeforeEach
    void initTest() {
        chungThuSo = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedChungThuSo != null) {
            chungThuSoRepository.delete(insertedChungThuSo);
            insertedChungThuSo = null;
        }
    }

    @Test
    @Transactional
    void createChungThuSo() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the ChungThuSo
        ChungThuSoDTO chungThuSoDTO = chungThuSoMapper.toDto(chungThuSo);
        var returnedChungThuSoDTO = om.readValue(
            restChungThuSoMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(chungThuSoDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            ChungThuSoDTO.class
        );

        // Validate the ChungThuSo in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedChungThuSo = chungThuSoMapper.toEntity(returnedChungThuSoDTO);
        assertChungThuSoUpdatableFieldsEquals(returnedChungThuSo, getPersistedChungThuSo(returnedChungThuSo));

        insertedChungThuSo = returnedChungThuSo;
    }

    @Test
    @Transactional
    void createChungThuSoWithExistingId() throws Exception {
        // Create the ChungThuSo with an existing ID
        chungThuSo.setId(1L);
        ChungThuSoDTO chungThuSoDTO = chungThuSoMapper.toDto(chungThuSo);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restChungThuSoMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(chungThuSoDTO)))
            .andExpect(status().isBadRequest());

        // Validate the ChungThuSo in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkSoSerialIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        chungThuSo.setSoSerial(null);

        // Create the ChungThuSo, which fails.
        ChungThuSoDTO chungThuSoDTO = chungThuSoMapper.toDto(chungThuSo);

        restChungThuSoMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(chungThuSoDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkTrangThaiIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        chungThuSo.setTrangThai(null);

        // Create the ChungThuSo, which fails.
        ChungThuSoDTO chungThuSoDTO = chungThuSoMapper.toDto(chungThuSo);

        restChungThuSoMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(chungThuSoDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllChungThuSos() throws Exception {
        // Initialize the database
        insertedChungThuSo = chungThuSoRepository.saveAndFlush(chungThuSo);

        // Get all the chungThuSoList
        restChungThuSoMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(chungThuSo.getId().intValue())))
            .andExpect(jsonPath("$.[*].soSerial").value(hasItem(DEFAULT_SO_SERIAL)))
            .andExpect(jsonPath("$.[*].chuThe").value(hasItem(DEFAULT_CHU_THE)))
            .andExpect(jsonPath("$.[*].toChucCap").value(hasItem(DEFAULT_TO_CHUC_CAP)))
            .andExpect(jsonPath("$.[*].hieuLucTu").value(hasItem(DEFAULT_HIEU_LUC_TU.toString())))
            .andExpect(jsonPath("$.[*].hieuLucDen").value(hasItem(DEFAULT_HIEU_LUC_DEN.toString())))
            .andExpect(jsonPath("$.[*].duongDanTep").value(hasItem(DEFAULT_DUONG_DAN_TEP)))
            .andExpect(jsonPath("$.[*].matKhauTep").value(hasItem(DEFAULT_MAT_KHAU_TEP)))
            .andExpect(jsonPath("$.[*].trangThai").value(hasItem(DEFAULT_TRANG_THAI.toString())));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllChungThuSosWithEagerRelationshipsIsEnabled() throws Exception {
        when(chungThuSoServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restChungThuSoMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(chungThuSoServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllChungThuSosWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(chungThuSoServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restChungThuSoMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(chungThuSoRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getChungThuSo() throws Exception {
        // Initialize the database
        insertedChungThuSo = chungThuSoRepository.saveAndFlush(chungThuSo);

        // Get the chungThuSo
        restChungThuSoMockMvc
            .perform(get(ENTITY_API_URL_ID, chungThuSo.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(chungThuSo.getId().intValue()))
            .andExpect(jsonPath("$.soSerial").value(DEFAULT_SO_SERIAL))
            .andExpect(jsonPath("$.chuThe").value(DEFAULT_CHU_THE))
            .andExpect(jsonPath("$.toChucCap").value(DEFAULT_TO_CHUC_CAP))
            .andExpect(jsonPath("$.hieuLucTu").value(DEFAULT_HIEU_LUC_TU.toString()))
            .andExpect(jsonPath("$.hieuLucDen").value(DEFAULT_HIEU_LUC_DEN.toString()))
            .andExpect(jsonPath("$.duongDanTep").value(DEFAULT_DUONG_DAN_TEP))
            .andExpect(jsonPath("$.matKhauTep").value(DEFAULT_MAT_KHAU_TEP))
            .andExpect(jsonPath("$.trangThai").value(DEFAULT_TRANG_THAI.toString()));
    }

    @Test
    @Transactional
    void getNonExistingChungThuSo() throws Exception {
        // Get the chungThuSo
        restChungThuSoMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingChungThuSo() throws Exception {
        // Initialize the database
        insertedChungThuSo = chungThuSoRepository.saveAndFlush(chungThuSo);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the chungThuSo
        ChungThuSo updatedChungThuSo = chungThuSoRepository.findById(chungThuSo.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedChungThuSo are not directly saved in db
        em.detach(updatedChungThuSo);
        updatedChungThuSo
            .soSerial(UPDATED_SO_SERIAL)
            .chuThe(UPDATED_CHU_THE)
            .toChucCap(UPDATED_TO_CHUC_CAP)
            .hieuLucTu(UPDATED_HIEU_LUC_TU)
            .hieuLucDen(UPDATED_HIEU_LUC_DEN)
            .duongDanTep(UPDATED_DUONG_DAN_TEP)
            .matKhauTep(UPDATED_MAT_KHAU_TEP)
            .trangThai(UPDATED_TRANG_THAI);
        ChungThuSoDTO chungThuSoDTO = chungThuSoMapper.toDto(updatedChungThuSo);

        restChungThuSoMockMvc
            .perform(
                put(ENTITY_API_URL_ID, chungThuSoDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(chungThuSoDTO))
            )
            .andExpect(status().isOk());

        // Validate the ChungThuSo in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedChungThuSoToMatchAllProperties(updatedChungThuSo);
    }

    @Test
    @Transactional
    void putNonExistingChungThuSo() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        chungThuSo.setId(longCount.incrementAndGet());

        // Create the ChungThuSo
        ChungThuSoDTO chungThuSoDTO = chungThuSoMapper.toDto(chungThuSo);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restChungThuSoMockMvc
            .perform(
                put(ENTITY_API_URL_ID, chungThuSoDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(chungThuSoDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ChungThuSo in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchChungThuSo() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        chungThuSo.setId(longCount.incrementAndGet());

        // Create the ChungThuSo
        ChungThuSoDTO chungThuSoDTO = chungThuSoMapper.toDto(chungThuSo);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restChungThuSoMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(chungThuSoDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ChungThuSo in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamChungThuSo() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        chungThuSo.setId(longCount.incrementAndGet());

        // Create the ChungThuSo
        ChungThuSoDTO chungThuSoDTO = chungThuSoMapper.toDto(chungThuSo);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restChungThuSoMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(chungThuSoDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the ChungThuSo in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateChungThuSoWithPatch() throws Exception {
        // Initialize the database
        insertedChungThuSo = chungThuSoRepository.saveAndFlush(chungThuSo);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the chungThuSo using partial update
        ChungThuSo partialUpdatedChungThuSo = new ChungThuSo();
        partialUpdatedChungThuSo.setId(chungThuSo.getId());

        partialUpdatedChungThuSo
            .soSerial(UPDATED_SO_SERIAL)
            .chuThe(UPDATED_CHU_THE)
            .hieuLucTu(UPDATED_HIEU_LUC_TU)
            .duongDanTep(UPDATED_DUONG_DAN_TEP)
            .matKhauTep(UPDATED_MAT_KHAU_TEP);

        restChungThuSoMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedChungThuSo.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedChungThuSo))
            )
            .andExpect(status().isOk());

        // Validate the ChungThuSo in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertChungThuSoUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedChungThuSo, chungThuSo),
            getPersistedChungThuSo(chungThuSo)
        );
    }

    @Test
    @Transactional
    void fullUpdateChungThuSoWithPatch() throws Exception {
        // Initialize the database
        insertedChungThuSo = chungThuSoRepository.saveAndFlush(chungThuSo);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the chungThuSo using partial update
        ChungThuSo partialUpdatedChungThuSo = new ChungThuSo();
        partialUpdatedChungThuSo.setId(chungThuSo.getId());

        partialUpdatedChungThuSo
            .soSerial(UPDATED_SO_SERIAL)
            .chuThe(UPDATED_CHU_THE)
            .toChucCap(UPDATED_TO_CHUC_CAP)
            .hieuLucTu(UPDATED_HIEU_LUC_TU)
            .hieuLucDen(UPDATED_HIEU_LUC_DEN)
            .duongDanTep(UPDATED_DUONG_DAN_TEP)
            .matKhauTep(UPDATED_MAT_KHAU_TEP)
            .trangThai(UPDATED_TRANG_THAI);

        restChungThuSoMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedChungThuSo.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedChungThuSo))
            )
            .andExpect(status().isOk());

        // Validate the ChungThuSo in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertChungThuSoUpdatableFieldsEquals(partialUpdatedChungThuSo, getPersistedChungThuSo(partialUpdatedChungThuSo));
    }

    @Test
    @Transactional
    void patchNonExistingChungThuSo() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        chungThuSo.setId(longCount.incrementAndGet());

        // Create the ChungThuSo
        ChungThuSoDTO chungThuSoDTO = chungThuSoMapper.toDto(chungThuSo);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restChungThuSoMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, chungThuSoDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(chungThuSoDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ChungThuSo in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchChungThuSo() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        chungThuSo.setId(longCount.incrementAndGet());

        // Create the ChungThuSo
        ChungThuSoDTO chungThuSoDTO = chungThuSoMapper.toDto(chungThuSo);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restChungThuSoMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(chungThuSoDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ChungThuSo in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamChungThuSo() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        chungThuSo.setId(longCount.incrementAndGet());

        // Create the ChungThuSo
        ChungThuSoDTO chungThuSoDTO = chungThuSoMapper.toDto(chungThuSo);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restChungThuSoMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(chungThuSoDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the ChungThuSo in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteChungThuSo() throws Exception {
        // Initialize the database
        insertedChungThuSo = chungThuSoRepository.saveAndFlush(chungThuSo);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the chungThuSo
        restChungThuSoMockMvc
            .perform(delete(ENTITY_API_URL_ID, chungThuSo.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return chungThuSoRepository.count();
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

    protected ChungThuSo getPersistedChungThuSo(ChungThuSo chungThuSo) {
        return chungThuSoRepository.findById(chungThuSo.getId()).orElseThrow();
    }

    protected void assertPersistedChungThuSoToMatchAllProperties(ChungThuSo expectedChungThuSo) {
        assertChungThuSoAllPropertiesEquals(expectedChungThuSo, getPersistedChungThuSo(expectedChungThuSo));
    }

    protected void assertPersistedChungThuSoToMatchUpdatableProperties(ChungThuSo expectedChungThuSo) {
        assertChungThuSoAllUpdatablePropertiesEquals(expectedChungThuSo, getPersistedChungThuSo(expectedChungThuSo));
    }
}
