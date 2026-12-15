package qlvb.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static qlvb.domain.LuanChuyenAsserts.*;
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
import qlvb.domain.LuanChuyen;
import qlvb.domain.NguoiDung;
import qlvb.domain.VanBan;
import qlvb.domain.enumeration.HanhDongLuanChuyen;
import qlvb.repository.LuanChuyenRepository;
import qlvb.service.LuanChuyenService;
import qlvb.service.dto.LuanChuyenDTO;
import qlvb.service.mapper.LuanChuyenMapper;

/**
 * Integration tests for the {@link LuanChuyenResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class LuanChuyenResourceIT {

    private static final HanhDongLuanChuyen DEFAULT_HANH_DONG = HanhDongLuanChuyen.TRINH;
    private static final HanhDongLuanChuyen UPDATED_HANH_DONG = HanhDongLuanChuyen.TRA_LAI;

    private static final String DEFAULT_Y_KIEN = "AAAAAAAAAA";
    private static final String UPDATED_Y_KIEN = "BBBBBBBBBB";

    private static final Instant DEFAULT_THOI_GIAN = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_THOI_GIAN = Instant.ofEpochMilli(1703369096388L);

    private static final Instant DEFAULT_THOI_GIAN_XEM = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_THOI_GIAN_XEM = Instant.ofEpochMilli(1703369096388L);

    private static final Instant DEFAULT_THOI_GIAN_XU_LY = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_THOI_GIAN_XU_LY = Instant.ofEpochMilli(1703369096388L);

    private static final String ENTITY_API_URL = "/api/luan-chuyens";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    @Autowired
    private ObjectMapper om;

    @Autowired
    private LuanChuyenRepository luanChuyenRepository;

    @Mock
    private LuanChuyenRepository luanChuyenRepositoryMock;

    @Autowired
    private LuanChuyenMapper luanChuyenMapper;

    @Mock
    private LuanChuyenService luanChuyenServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restLuanChuyenMockMvc;

    private LuanChuyen luanChuyen;

    private LuanChuyen insertedLuanChuyen;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static LuanChuyen createEntity(EntityManager em) {
        LuanChuyen luanChuyen = new LuanChuyen()
            .hanhDong(DEFAULT_HANH_DONG)
            .yKien(DEFAULT_Y_KIEN)
            .thoiGian(DEFAULT_THOI_GIAN)
            .thoiGianXem(DEFAULT_THOI_GIAN_XEM)
            .thoiGianXuLy(DEFAULT_THOI_GIAN_XU_LY);
        // Add required entity
        VanBan vanBan;
        if (TestUtil.findAll(em, VanBan.class).isEmpty()) {
            vanBan = VanBanResourceIT.createEntity(em);
            em.persist(vanBan);
            em.flush();
        } else {
            vanBan = TestUtil.findAll(em, VanBan.class).get(0);
        }
        luanChuyen.setVanBan(vanBan);
        // Add required entity
        NguoiDung nguoiDung;
        if (TestUtil.findAll(em, NguoiDung.class).isEmpty()) {
            nguoiDung = NguoiDungResourceIT.createEntity();
            em.persist(nguoiDung);
            em.flush();
        } else {
            nguoiDung = TestUtil.findAll(em, NguoiDung.class).get(0);
        }
        luanChuyen.setNguoiGui(nguoiDung);
        return luanChuyen;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static LuanChuyen createUpdatedEntity(EntityManager em) {
        LuanChuyen updatedLuanChuyen = new LuanChuyen()
            .hanhDong(UPDATED_HANH_DONG)
            .yKien(UPDATED_Y_KIEN)
            .thoiGian(UPDATED_THOI_GIAN)
            .thoiGianXem(UPDATED_THOI_GIAN_XEM)
            .thoiGianXuLy(UPDATED_THOI_GIAN_XU_LY);
        // Add required entity
        VanBan vanBan;
        if (TestUtil.findAll(em, VanBan.class).isEmpty()) {
            vanBan = VanBanResourceIT.createUpdatedEntity(em);
            em.persist(vanBan);
            em.flush();
        } else {
            vanBan = TestUtil.findAll(em, VanBan.class).get(0);
        }
        updatedLuanChuyen.setVanBan(vanBan);
        // Add required entity
        NguoiDung nguoiDung;
        if (TestUtil.findAll(em, NguoiDung.class).isEmpty()) {
            nguoiDung = NguoiDungResourceIT.createUpdatedEntity();
            em.persist(nguoiDung);
            em.flush();
        } else {
            nguoiDung = TestUtil.findAll(em, NguoiDung.class).get(0);
        }
        updatedLuanChuyen.setNguoiGui(nguoiDung);
        return updatedLuanChuyen;
    }

    @BeforeEach
    void initTest() {
        luanChuyen = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedLuanChuyen != null) {
            luanChuyenRepository.delete(insertedLuanChuyen);
            insertedLuanChuyen = null;
        }
    }

    @Test
    @Transactional
    void createLuanChuyen() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the LuanChuyen
        LuanChuyenDTO luanChuyenDTO = luanChuyenMapper.toDto(luanChuyen);
        var returnedLuanChuyenDTO = om.readValue(
            restLuanChuyenMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(luanChuyenDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            LuanChuyenDTO.class
        );

        // Validate the LuanChuyen in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedLuanChuyen = luanChuyenMapper.toEntity(returnedLuanChuyenDTO);
        assertLuanChuyenUpdatableFieldsEquals(returnedLuanChuyen, getPersistedLuanChuyen(returnedLuanChuyen));

        insertedLuanChuyen = returnedLuanChuyen;
    }

    @Test
    @Transactional
    void createLuanChuyenWithExistingId() throws Exception {
        // Create the LuanChuyen with an existing ID
        luanChuyen.setId(1L);
        LuanChuyenDTO luanChuyenDTO = luanChuyenMapper.toDto(luanChuyen);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restLuanChuyenMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(luanChuyenDTO)))
            .andExpect(status().isBadRequest());

        // Validate the LuanChuyen in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkHanhDongIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        luanChuyen.setHanhDong(null);

        // Create the LuanChuyen, which fails.
        LuanChuyenDTO luanChuyenDTO = luanChuyenMapper.toDto(luanChuyen);

        restLuanChuyenMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(luanChuyenDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkThoiGianIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        luanChuyen.setThoiGian(null);

        // Create the LuanChuyen, which fails.
        LuanChuyenDTO luanChuyenDTO = luanChuyenMapper.toDto(luanChuyen);

        restLuanChuyenMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(luanChuyenDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllLuanChuyens() throws Exception {
        // Initialize the database
        insertedLuanChuyen = luanChuyenRepository.saveAndFlush(luanChuyen);

        // Get all the luanChuyenList
        restLuanChuyenMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(luanChuyen.getId().intValue())))
            .andExpect(jsonPath("$.[*].hanhDong").value(hasItem(DEFAULT_HANH_DONG.toString())))
            .andExpect(jsonPath("$.[*].yKien").value(hasItem(DEFAULT_Y_KIEN)))
            .andExpect(jsonPath("$.[*].thoiGian").value(hasItem(DEFAULT_THOI_GIAN.toString())))
            .andExpect(jsonPath("$.[*].thoiGianXem").value(hasItem(DEFAULT_THOI_GIAN_XEM.toString())))
            .andExpect(jsonPath("$.[*].thoiGianXuLy").value(hasItem(DEFAULT_THOI_GIAN_XU_LY.toString())));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllLuanChuyensWithEagerRelationshipsIsEnabled() throws Exception {
        when(luanChuyenServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restLuanChuyenMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(luanChuyenServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllLuanChuyensWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(luanChuyenServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restLuanChuyenMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(luanChuyenRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getLuanChuyen() throws Exception {
        // Initialize the database
        insertedLuanChuyen = luanChuyenRepository.saveAndFlush(luanChuyen);

        // Get the luanChuyen
        restLuanChuyenMockMvc
            .perform(get(ENTITY_API_URL_ID, luanChuyen.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(luanChuyen.getId().intValue()))
            .andExpect(jsonPath("$.hanhDong").value(DEFAULT_HANH_DONG.toString()))
            .andExpect(jsonPath("$.yKien").value(DEFAULT_Y_KIEN))
            .andExpect(jsonPath("$.thoiGian").value(DEFAULT_THOI_GIAN.toString()))
            .andExpect(jsonPath("$.thoiGianXem").value(DEFAULT_THOI_GIAN_XEM.toString()))
            .andExpect(jsonPath("$.thoiGianXuLy").value(DEFAULT_THOI_GIAN_XU_LY.toString()));
    }

    @Test
    @Transactional
    void getNonExistingLuanChuyen() throws Exception {
        // Get the luanChuyen
        restLuanChuyenMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingLuanChuyen() throws Exception {
        // Initialize the database
        insertedLuanChuyen = luanChuyenRepository.saveAndFlush(luanChuyen);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the luanChuyen
        LuanChuyen updatedLuanChuyen = luanChuyenRepository.findById(luanChuyen.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedLuanChuyen are not directly saved in db
        em.detach(updatedLuanChuyen);
        updatedLuanChuyen
            .hanhDong(UPDATED_HANH_DONG)
            .yKien(UPDATED_Y_KIEN)
            .thoiGian(UPDATED_THOI_GIAN)
            .thoiGianXem(UPDATED_THOI_GIAN_XEM)
            .thoiGianXuLy(UPDATED_THOI_GIAN_XU_LY);
        LuanChuyenDTO luanChuyenDTO = luanChuyenMapper.toDto(updatedLuanChuyen);

        restLuanChuyenMockMvc
            .perform(
                put(ENTITY_API_URL_ID, luanChuyenDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(luanChuyenDTO))
            )
            .andExpect(status().isOk());

        // Validate the LuanChuyen in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedLuanChuyenToMatchAllProperties(updatedLuanChuyen);
    }

    @Test
    @Transactional
    void putNonExistingLuanChuyen() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        luanChuyen.setId(longCount.incrementAndGet());

        // Create the LuanChuyen
        LuanChuyenDTO luanChuyenDTO = luanChuyenMapper.toDto(luanChuyen);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restLuanChuyenMockMvc
            .perform(
                put(ENTITY_API_URL_ID, luanChuyenDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(luanChuyenDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the LuanChuyen in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchLuanChuyen() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        luanChuyen.setId(longCount.incrementAndGet());

        // Create the LuanChuyen
        LuanChuyenDTO luanChuyenDTO = luanChuyenMapper.toDto(luanChuyen);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restLuanChuyenMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(luanChuyenDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the LuanChuyen in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamLuanChuyen() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        luanChuyen.setId(longCount.incrementAndGet());

        // Create the LuanChuyen
        LuanChuyenDTO luanChuyenDTO = luanChuyenMapper.toDto(luanChuyen);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restLuanChuyenMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(luanChuyenDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the LuanChuyen in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateLuanChuyenWithPatch() throws Exception {
        // Initialize the database
        insertedLuanChuyen = luanChuyenRepository.saveAndFlush(luanChuyen);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the luanChuyen using partial update
        LuanChuyen partialUpdatedLuanChuyen = new LuanChuyen();
        partialUpdatedLuanChuyen.setId(luanChuyen.getId());

        partialUpdatedLuanChuyen.hanhDong(UPDATED_HANH_DONG).thoiGian(UPDATED_THOI_GIAN);

        restLuanChuyenMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedLuanChuyen.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedLuanChuyen))
            )
            .andExpect(status().isOk());

        // Validate the LuanChuyen in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertLuanChuyenUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedLuanChuyen, luanChuyen),
            getPersistedLuanChuyen(luanChuyen)
        );
    }

    @Test
    @Transactional
    void fullUpdateLuanChuyenWithPatch() throws Exception {
        // Initialize the database
        insertedLuanChuyen = luanChuyenRepository.saveAndFlush(luanChuyen);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the luanChuyen using partial update
        LuanChuyen partialUpdatedLuanChuyen = new LuanChuyen();
        partialUpdatedLuanChuyen.setId(luanChuyen.getId());

        partialUpdatedLuanChuyen
            .hanhDong(UPDATED_HANH_DONG)
            .yKien(UPDATED_Y_KIEN)
            .thoiGian(UPDATED_THOI_GIAN)
            .thoiGianXem(UPDATED_THOI_GIAN_XEM)
            .thoiGianXuLy(UPDATED_THOI_GIAN_XU_LY);

        restLuanChuyenMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedLuanChuyen.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedLuanChuyen))
            )
            .andExpect(status().isOk());

        // Validate the LuanChuyen in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertLuanChuyenUpdatableFieldsEquals(partialUpdatedLuanChuyen, getPersistedLuanChuyen(partialUpdatedLuanChuyen));
    }

    @Test
    @Transactional
    void patchNonExistingLuanChuyen() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        luanChuyen.setId(longCount.incrementAndGet());

        // Create the LuanChuyen
        LuanChuyenDTO luanChuyenDTO = luanChuyenMapper.toDto(luanChuyen);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restLuanChuyenMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, luanChuyenDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(luanChuyenDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the LuanChuyen in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchLuanChuyen() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        luanChuyen.setId(longCount.incrementAndGet());

        // Create the LuanChuyen
        LuanChuyenDTO luanChuyenDTO = luanChuyenMapper.toDto(luanChuyen);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restLuanChuyenMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(luanChuyenDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the LuanChuyen in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamLuanChuyen() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        luanChuyen.setId(longCount.incrementAndGet());

        // Create the LuanChuyen
        LuanChuyenDTO luanChuyenDTO = luanChuyenMapper.toDto(luanChuyen);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restLuanChuyenMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(luanChuyenDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the LuanChuyen in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteLuanChuyen() throws Exception {
        // Initialize the database
        insertedLuanChuyen = luanChuyenRepository.saveAndFlush(luanChuyen);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the luanChuyen
        restLuanChuyenMockMvc
            .perform(delete(ENTITY_API_URL_ID, luanChuyen.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return luanChuyenRepository.count();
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

    protected LuanChuyen getPersistedLuanChuyen(LuanChuyen luanChuyen) {
        return luanChuyenRepository.findById(luanChuyen.getId()).orElseThrow();
    }

    protected void assertPersistedLuanChuyenToMatchAllProperties(LuanChuyen expectedLuanChuyen) {
        assertLuanChuyenAllPropertiesEquals(expectedLuanChuyen, getPersistedLuanChuyen(expectedLuanChuyen));
    }

    protected void assertPersistedLuanChuyenToMatchUpdatableProperties(LuanChuyen expectedLuanChuyen) {
        assertLuanChuyenAllUpdatablePropertiesEquals(expectedLuanChuyen, getPersistedLuanChuyen(expectedLuanChuyen));
    }
}
