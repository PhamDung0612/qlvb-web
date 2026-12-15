package qlvb.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static qlvb.domain.DonViNhanAsserts.*;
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
import qlvb.domain.DonVi;
import qlvb.domain.DonViNhan;
import qlvb.domain.VanBan;
import qlvb.domain.enumeration.KetQuaKiemTra;
import qlvb.domain.enumeration.TrangThaiNhan;
import qlvb.repository.DonViNhanRepository;
import qlvb.service.DonViNhanService;
import qlvb.service.dto.DonViNhanDTO;
import qlvb.service.mapper.DonViNhanMapper;

/**
 * Integration tests for the {@link DonViNhanResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class DonViNhanResourceIT {

    private static final TrangThaiNhan DEFAULT_TRANG_THAI = TrangThaiNhan.DU_KIEN;
    private static final TrangThaiNhan UPDATED_TRANG_THAI = TrangThaiNhan.CHO_TIEP_NHAN;

    private static final Instant DEFAULT_NGAY_GUI = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_NGAY_GUI = Instant.ofEpochMilli(1703369096388L);

    private static final Instant DEFAULT_NGAY_NHAN = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_NGAY_NHAN = Instant.ofEpochMilli(1703369096388L);

    private static final KetQuaKiemTra DEFAULT_KET_QUA_KIEM_TRA = KetQuaKiemTra.CHUA_KIEM_TRA;
    private static final KetQuaKiemTra UPDATED_KET_QUA_KIEM_TRA = KetQuaKiemTra.HOP_LE;

    private static final String DEFAULT_GHI_CHU = "AAAAAAAAAA";
    private static final String UPDATED_GHI_CHU = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/don-vi-nhans";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    @Autowired
    private ObjectMapper om;

    @Autowired
    private DonViNhanRepository donViNhanRepository;

    @Mock
    private DonViNhanRepository donViNhanRepositoryMock;

    @Autowired
    private DonViNhanMapper donViNhanMapper;

    @Mock
    private DonViNhanService donViNhanServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restDonViNhanMockMvc;

    private DonViNhan donViNhan;

    private DonViNhan insertedDonViNhan;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static DonViNhan createEntity(EntityManager em) {
        DonViNhan donViNhan = new DonViNhan()
            .trangThai(DEFAULT_TRANG_THAI)
            .ngayGui(DEFAULT_NGAY_GUI)
            .ngayNhan(DEFAULT_NGAY_NHAN)
            .ketQuaKiemTra(DEFAULT_KET_QUA_KIEM_TRA)
            .ghiChu(DEFAULT_GHI_CHU);
        // Add required entity
        VanBan vanBan;
        if (TestUtil.findAll(em, VanBan.class).isEmpty()) {
            vanBan = VanBanResourceIT.createEntity(em);
            em.persist(vanBan);
            em.flush();
        } else {
            vanBan = TestUtil.findAll(em, VanBan.class).get(0);
        }
        donViNhan.setVanBanDi(vanBan);
        // Add required entity
        DonVi donVi;
        if (TestUtil.findAll(em, DonVi.class).isEmpty()) {
            donVi = DonViResourceIT.createEntity();
            em.persist(donVi);
            em.flush();
        } else {
            donVi = TestUtil.findAll(em, DonVi.class).get(0);
        }
        donViNhan.setDonVi(donVi);
        return donViNhan;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static DonViNhan createUpdatedEntity(EntityManager em) {
        DonViNhan updatedDonViNhan = new DonViNhan()
            .trangThai(UPDATED_TRANG_THAI)
            .ngayGui(UPDATED_NGAY_GUI)
            .ngayNhan(UPDATED_NGAY_NHAN)
            .ketQuaKiemTra(UPDATED_KET_QUA_KIEM_TRA)
            .ghiChu(UPDATED_GHI_CHU);
        // Add required entity
        VanBan vanBan;
        if (TestUtil.findAll(em, VanBan.class).isEmpty()) {
            vanBan = VanBanResourceIT.createUpdatedEntity(em);
            em.persist(vanBan);
            em.flush();
        } else {
            vanBan = TestUtil.findAll(em, VanBan.class).get(0);
        }
        updatedDonViNhan.setVanBanDi(vanBan);
        // Add required entity
        DonVi donVi;
        if (TestUtil.findAll(em, DonVi.class).isEmpty()) {
            donVi = DonViResourceIT.createUpdatedEntity();
            em.persist(donVi);
            em.flush();
        } else {
            donVi = TestUtil.findAll(em, DonVi.class).get(0);
        }
        updatedDonViNhan.setDonVi(donVi);
        return updatedDonViNhan;
    }

    @BeforeEach
    void initTest() {
        donViNhan = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedDonViNhan != null) {
            donViNhanRepository.delete(insertedDonViNhan);
            insertedDonViNhan = null;
        }
    }

    @Test
    @Transactional
    void createDonViNhan() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the DonViNhan
        DonViNhanDTO donViNhanDTO = donViNhanMapper.toDto(donViNhan);
        var returnedDonViNhanDTO = om.readValue(
            restDonViNhanMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(donViNhanDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            DonViNhanDTO.class
        );

        // Validate the DonViNhan in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedDonViNhan = donViNhanMapper.toEntity(returnedDonViNhanDTO);
        assertDonViNhanUpdatableFieldsEquals(returnedDonViNhan, getPersistedDonViNhan(returnedDonViNhan));

        insertedDonViNhan = returnedDonViNhan;
    }

    @Test
    @Transactional
    void createDonViNhanWithExistingId() throws Exception {
        // Create the DonViNhan with an existing ID
        donViNhan.setId(1L);
        DonViNhanDTO donViNhanDTO = donViNhanMapper.toDto(donViNhan);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restDonViNhanMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(donViNhanDTO)))
            .andExpect(status().isBadRequest());

        // Validate the DonViNhan in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkTrangThaiIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        donViNhan.setTrangThai(null);

        // Create the DonViNhan, which fails.
        DonViNhanDTO donViNhanDTO = donViNhanMapper.toDto(donViNhan);

        restDonViNhanMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(donViNhanDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkKetQuaKiemTraIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        donViNhan.setKetQuaKiemTra(null);

        // Create the DonViNhan, which fails.
        DonViNhanDTO donViNhanDTO = donViNhanMapper.toDto(donViNhan);

        restDonViNhanMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(donViNhanDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllDonViNhans() throws Exception {
        // Initialize the database
        insertedDonViNhan = donViNhanRepository.saveAndFlush(donViNhan);

        // Get all the donViNhanList
        restDonViNhanMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(donViNhan.getId().intValue())))
            .andExpect(jsonPath("$.[*].trangThai").value(hasItem(DEFAULT_TRANG_THAI.toString())))
            .andExpect(jsonPath("$.[*].ngayGui").value(hasItem(DEFAULT_NGAY_GUI.toString())))
            .andExpect(jsonPath("$.[*].ngayNhan").value(hasItem(DEFAULT_NGAY_NHAN.toString())))
            .andExpect(jsonPath("$.[*].ketQuaKiemTra").value(hasItem(DEFAULT_KET_QUA_KIEM_TRA.toString())))
            .andExpect(jsonPath("$.[*].ghiChu").value(hasItem(DEFAULT_GHI_CHU)));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllDonViNhansWithEagerRelationshipsIsEnabled() throws Exception {
        when(donViNhanServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restDonViNhanMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(donViNhanServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllDonViNhansWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(donViNhanServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restDonViNhanMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(donViNhanRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getDonViNhan() throws Exception {
        // Initialize the database
        insertedDonViNhan = donViNhanRepository.saveAndFlush(donViNhan);

        // Get the donViNhan
        restDonViNhanMockMvc
            .perform(get(ENTITY_API_URL_ID, donViNhan.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(donViNhan.getId().intValue()))
            .andExpect(jsonPath("$.trangThai").value(DEFAULT_TRANG_THAI.toString()))
            .andExpect(jsonPath("$.ngayGui").value(DEFAULT_NGAY_GUI.toString()))
            .andExpect(jsonPath("$.ngayNhan").value(DEFAULT_NGAY_NHAN.toString()))
            .andExpect(jsonPath("$.ketQuaKiemTra").value(DEFAULT_KET_QUA_KIEM_TRA.toString()))
            .andExpect(jsonPath("$.ghiChu").value(DEFAULT_GHI_CHU));
    }

    @Test
    @Transactional
    void getDonViNhansByIdFiltering() throws Exception {
        // Initialize the database
        insertedDonViNhan = donViNhanRepository.saveAndFlush(donViNhan);

        Long id = donViNhan.getId();

        defaultDonViNhanFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultDonViNhanFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultDonViNhanFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllDonViNhansByTrangThaiIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedDonViNhan = donViNhanRepository.saveAndFlush(donViNhan);

        // Get all the donViNhanList where trangThai equals to
        defaultDonViNhanFiltering("trangThai.equals=" + DEFAULT_TRANG_THAI, "trangThai.equals=" + UPDATED_TRANG_THAI);
    }

    @Test
    @Transactional
    void getAllDonViNhansByTrangThaiIsInShouldWork() throws Exception {
        // Initialize the database
        insertedDonViNhan = donViNhanRepository.saveAndFlush(donViNhan);

        // Get all the donViNhanList where trangThai in
        defaultDonViNhanFiltering("trangThai.in=" + DEFAULT_TRANG_THAI + "," + UPDATED_TRANG_THAI, "trangThai.in=" + UPDATED_TRANG_THAI);
    }

    @Test
    @Transactional
    void getAllDonViNhansByTrangThaiIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedDonViNhan = donViNhanRepository.saveAndFlush(donViNhan);

        // Get all the donViNhanList where trangThai is not null
        defaultDonViNhanFiltering("trangThai.specified=true", "trangThai.specified=false");
    }

    @Test
    @Transactional
    void getAllDonViNhansByNgayGuiIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedDonViNhan = donViNhanRepository.saveAndFlush(donViNhan);

        // Get all the donViNhanList where ngayGui equals to
        defaultDonViNhanFiltering("ngayGui.equals=" + DEFAULT_NGAY_GUI, "ngayGui.equals=" + UPDATED_NGAY_GUI);
    }

    @Test
    @Transactional
    void getAllDonViNhansByNgayGuiIsInShouldWork() throws Exception {
        // Initialize the database
        insertedDonViNhan = donViNhanRepository.saveAndFlush(donViNhan);

        // Get all the donViNhanList where ngayGui in
        defaultDonViNhanFiltering("ngayGui.in=" + DEFAULT_NGAY_GUI + "," + UPDATED_NGAY_GUI, "ngayGui.in=" + UPDATED_NGAY_GUI);
    }

    @Test
    @Transactional
    void getAllDonViNhansByNgayGuiIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedDonViNhan = donViNhanRepository.saveAndFlush(donViNhan);

        // Get all the donViNhanList where ngayGui is not null
        defaultDonViNhanFiltering("ngayGui.specified=true", "ngayGui.specified=false");
    }

    @Test
    @Transactional
    void getAllDonViNhansByNgayNhanIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedDonViNhan = donViNhanRepository.saveAndFlush(donViNhan);

        // Get all the donViNhanList where ngayNhan equals to
        defaultDonViNhanFiltering("ngayNhan.equals=" + DEFAULT_NGAY_NHAN, "ngayNhan.equals=" + UPDATED_NGAY_NHAN);
    }

    @Test
    @Transactional
    void getAllDonViNhansByNgayNhanIsInShouldWork() throws Exception {
        // Initialize the database
        insertedDonViNhan = donViNhanRepository.saveAndFlush(donViNhan);

        // Get all the donViNhanList where ngayNhan in
        defaultDonViNhanFiltering("ngayNhan.in=" + DEFAULT_NGAY_NHAN + "," + UPDATED_NGAY_NHAN, "ngayNhan.in=" + UPDATED_NGAY_NHAN);
    }

    @Test
    @Transactional
    void getAllDonViNhansByNgayNhanIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedDonViNhan = donViNhanRepository.saveAndFlush(donViNhan);

        // Get all the donViNhanList where ngayNhan is not null
        defaultDonViNhanFiltering("ngayNhan.specified=true", "ngayNhan.specified=false");
    }

    @Test
    @Transactional
    void getAllDonViNhansByKetQuaKiemTraIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedDonViNhan = donViNhanRepository.saveAndFlush(donViNhan);

        // Get all the donViNhanList where ketQuaKiemTra equals to
        defaultDonViNhanFiltering("ketQuaKiemTra.equals=" + DEFAULT_KET_QUA_KIEM_TRA, "ketQuaKiemTra.equals=" + UPDATED_KET_QUA_KIEM_TRA);
    }

    @Test
    @Transactional
    void getAllDonViNhansByKetQuaKiemTraIsInShouldWork() throws Exception {
        // Initialize the database
        insertedDonViNhan = donViNhanRepository.saveAndFlush(donViNhan);

        // Get all the donViNhanList where ketQuaKiemTra in
        defaultDonViNhanFiltering(
            "ketQuaKiemTra.in=" + DEFAULT_KET_QUA_KIEM_TRA + "," + UPDATED_KET_QUA_KIEM_TRA,
            "ketQuaKiemTra.in=" + UPDATED_KET_QUA_KIEM_TRA
        );
    }

    @Test
    @Transactional
    void getAllDonViNhansByKetQuaKiemTraIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedDonViNhan = donViNhanRepository.saveAndFlush(donViNhan);

        // Get all the donViNhanList where ketQuaKiemTra is not null
        defaultDonViNhanFiltering("ketQuaKiemTra.specified=true", "ketQuaKiemTra.specified=false");
    }

    @Test
    @Transactional
    void getAllDonViNhansByGhiChuIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedDonViNhan = donViNhanRepository.saveAndFlush(donViNhan);

        // Get all the donViNhanList where ghiChu equals to
        defaultDonViNhanFiltering("ghiChu.equals=" + DEFAULT_GHI_CHU, "ghiChu.equals=" + UPDATED_GHI_CHU);
    }

    @Test
    @Transactional
    void getAllDonViNhansByGhiChuIsInShouldWork() throws Exception {
        // Initialize the database
        insertedDonViNhan = donViNhanRepository.saveAndFlush(donViNhan);

        // Get all the donViNhanList where ghiChu in
        defaultDonViNhanFiltering("ghiChu.in=" + DEFAULT_GHI_CHU + "," + UPDATED_GHI_CHU, "ghiChu.in=" + UPDATED_GHI_CHU);
    }

    @Test
    @Transactional
    void getAllDonViNhansByGhiChuIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedDonViNhan = donViNhanRepository.saveAndFlush(donViNhan);

        // Get all the donViNhanList where ghiChu is not null
        defaultDonViNhanFiltering("ghiChu.specified=true", "ghiChu.specified=false");
    }

    @Test
    @Transactional
    void getAllDonViNhansByGhiChuContainsSomething() throws Exception {
        // Initialize the database
        insertedDonViNhan = donViNhanRepository.saveAndFlush(donViNhan);

        // Get all the donViNhanList where ghiChu contains
        defaultDonViNhanFiltering("ghiChu.contains=" + DEFAULT_GHI_CHU, "ghiChu.contains=" + UPDATED_GHI_CHU);
    }

    @Test
    @Transactional
    void getAllDonViNhansByGhiChuNotContainsSomething() throws Exception {
        // Initialize the database
        insertedDonViNhan = donViNhanRepository.saveAndFlush(donViNhan);

        // Get all the donViNhanList where ghiChu does not contain
        defaultDonViNhanFiltering("ghiChu.doesNotContain=" + UPDATED_GHI_CHU, "ghiChu.doesNotContain=" + DEFAULT_GHI_CHU);
    }

    @Test
    @Transactional
    void getAllDonViNhansByVanBanDiIsEqualToSomething() throws Exception {
        VanBan vanBanDi;
        if (TestUtil.findAll(em, VanBan.class).isEmpty()) {
            donViNhanRepository.saveAndFlush(donViNhan);
            vanBanDi = VanBanResourceIT.createEntity(em);
        } else {
            vanBanDi = TestUtil.findAll(em, VanBan.class).get(0);
        }
        em.persist(vanBanDi);
        em.flush();
        donViNhan.setVanBanDi(vanBanDi);
        donViNhanRepository.saveAndFlush(donViNhan);
        Long vanBanDiId = vanBanDi.getId();
        // Get all the donViNhanList where vanBanDi equals to vanBanDiId
        defaultDonViNhanShouldBeFound("vanBanDiId.equals=" + vanBanDiId);

        // Get all the donViNhanList where vanBanDi equals to (vanBanDiId + 1)
        defaultDonViNhanShouldNotBeFound("vanBanDiId.equals=" + (vanBanDiId + 1));
    }

    @Test
    @Transactional
    void getAllDonViNhansByDonViIsEqualToSomething() throws Exception {
        DonVi donVi;
        if (TestUtil.findAll(em, DonVi.class).isEmpty()) {
            donViNhanRepository.saveAndFlush(donViNhan);
            donVi = DonViResourceIT.createEntity();
        } else {
            donVi = TestUtil.findAll(em, DonVi.class).get(0);
        }
        em.persist(donVi);
        em.flush();
        donViNhan.setDonVi(donVi);
        donViNhanRepository.saveAndFlush(donViNhan);
        Long donViId = donVi.getId();
        // Get all the donViNhanList where donVi equals to donViId
        defaultDonViNhanShouldBeFound("donViId.equals=" + donViId);

        // Get all the donViNhanList where donVi equals to (donViId + 1)
        defaultDonViNhanShouldNotBeFound("donViId.equals=" + (donViId + 1));
    }

    @Test
    @Transactional
    void getAllDonViNhansByVanBanDenIsEqualToSomething() throws Exception {
        VanBan vanBanDen;
        if (TestUtil.findAll(em, VanBan.class).isEmpty()) {
            donViNhanRepository.saveAndFlush(donViNhan);
            vanBanDen = VanBanResourceIT.createEntity(em);
        } else {
            vanBanDen = TestUtil.findAll(em, VanBan.class).get(0);
        }
        em.persist(vanBanDen);
        em.flush();
        donViNhan.setVanBanDen(vanBanDen);
        donViNhanRepository.saveAndFlush(donViNhan);
        Long vanBanDenId = vanBanDen.getId();
        // Get all the donViNhanList where vanBanDen equals to vanBanDenId
        defaultDonViNhanShouldBeFound("vanBanDenId.equals=" + vanBanDenId);

        // Get all the donViNhanList where vanBanDen equals to (vanBanDenId + 1)
        defaultDonViNhanShouldNotBeFound("vanBanDenId.equals=" + (vanBanDenId + 1));
    }

    private void defaultDonViNhanFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultDonViNhanShouldBeFound(shouldBeFound);
        defaultDonViNhanShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultDonViNhanShouldBeFound(String filter) throws Exception {
        restDonViNhanMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(donViNhan.getId().intValue())))
            .andExpect(jsonPath("$.[*].trangThai").value(hasItem(DEFAULT_TRANG_THAI.toString())))
            .andExpect(jsonPath("$.[*].ngayGui").value(hasItem(DEFAULT_NGAY_GUI.toString())))
            .andExpect(jsonPath("$.[*].ngayNhan").value(hasItem(DEFAULT_NGAY_NHAN.toString())))
            .andExpect(jsonPath("$.[*].ketQuaKiemTra").value(hasItem(DEFAULT_KET_QUA_KIEM_TRA.toString())))
            .andExpect(jsonPath("$.[*].ghiChu").value(hasItem(DEFAULT_GHI_CHU)));

        // Check, that the count call also returns 1
        restDonViNhanMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultDonViNhanShouldNotBeFound(String filter) throws Exception {
        restDonViNhanMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restDonViNhanMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingDonViNhan() throws Exception {
        // Get the donViNhan
        restDonViNhanMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingDonViNhan() throws Exception {
        // Initialize the database
        insertedDonViNhan = donViNhanRepository.saveAndFlush(donViNhan);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the donViNhan
        DonViNhan updatedDonViNhan = donViNhanRepository.findById(donViNhan.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedDonViNhan are not directly saved in db
        em.detach(updatedDonViNhan);
        updatedDonViNhan
            .trangThai(UPDATED_TRANG_THAI)
            .ngayGui(UPDATED_NGAY_GUI)
            .ngayNhan(UPDATED_NGAY_NHAN)
            .ketQuaKiemTra(UPDATED_KET_QUA_KIEM_TRA)
            .ghiChu(UPDATED_GHI_CHU);
        DonViNhanDTO donViNhanDTO = donViNhanMapper.toDto(updatedDonViNhan);

        restDonViNhanMockMvc
            .perform(
                put(ENTITY_API_URL_ID, donViNhanDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(donViNhanDTO))
            )
            .andExpect(status().isOk());

        // Validate the DonViNhan in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedDonViNhanToMatchAllProperties(updatedDonViNhan);
    }

    @Test
    @Transactional
    void putNonExistingDonViNhan() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        donViNhan.setId(longCount.incrementAndGet());

        // Create the DonViNhan
        DonViNhanDTO donViNhanDTO = donViNhanMapper.toDto(donViNhan);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restDonViNhanMockMvc
            .perform(
                put(ENTITY_API_URL_ID, donViNhanDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(donViNhanDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the DonViNhan in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchDonViNhan() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        donViNhan.setId(longCount.incrementAndGet());

        // Create the DonViNhan
        DonViNhanDTO donViNhanDTO = donViNhanMapper.toDto(donViNhan);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restDonViNhanMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(donViNhanDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the DonViNhan in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamDonViNhan() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        donViNhan.setId(longCount.incrementAndGet());

        // Create the DonViNhan
        DonViNhanDTO donViNhanDTO = donViNhanMapper.toDto(donViNhan);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restDonViNhanMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(donViNhanDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the DonViNhan in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateDonViNhanWithPatch() throws Exception {
        // Initialize the database
        insertedDonViNhan = donViNhanRepository.saveAndFlush(donViNhan);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the donViNhan using partial update
        DonViNhan partialUpdatedDonViNhan = new DonViNhan();
        partialUpdatedDonViNhan.setId(donViNhan.getId());

        partialUpdatedDonViNhan.ngayGui(UPDATED_NGAY_GUI).ngayNhan(UPDATED_NGAY_NHAN).ketQuaKiemTra(UPDATED_KET_QUA_KIEM_TRA);

        restDonViNhanMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedDonViNhan.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedDonViNhan))
            )
            .andExpect(status().isOk());

        // Validate the DonViNhan in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertDonViNhanUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedDonViNhan, donViNhan),
            getPersistedDonViNhan(donViNhan)
        );
    }

    @Test
    @Transactional
    void fullUpdateDonViNhanWithPatch() throws Exception {
        // Initialize the database
        insertedDonViNhan = donViNhanRepository.saveAndFlush(donViNhan);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the donViNhan using partial update
        DonViNhan partialUpdatedDonViNhan = new DonViNhan();
        partialUpdatedDonViNhan.setId(donViNhan.getId());

        partialUpdatedDonViNhan
            .trangThai(UPDATED_TRANG_THAI)
            .ngayGui(UPDATED_NGAY_GUI)
            .ngayNhan(UPDATED_NGAY_NHAN)
            .ketQuaKiemTra(UPDATED_KET_QUA_KIEM_TRA)
            .ghiChu(UPDATED_GHI_CHU);

        restDonViNhanMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedDonViNhan.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedDonViNhan))
            )
            .andExpect(status().isOk());

        // Validate the DonViNhan in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertDonViNhanUpdatableFieldsEquals(partialUpdatedDonViNhan, getPersistedDonViNhan(partialUpdatedDonViNhan));
    }

    @Test
    @Transactional
    void patchNonExistingDonViNhan() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        donViNhan.setId(longCount.incrementAndGet());

        // Create the DonViNhan
        DonViNhanDTO donViNhanDTO = donViNhanMapper.toDto(donViNhan);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restDonViNhanMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, donViNhanDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(donViNhanDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the DonViNhan in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchDonViNhan() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        donViNhan.setId(longCount.incrementAndGet());

        // Create the DonViNhan
        DonViNhanDTO donViNhanDTO = donViNhanMapper.toDto(donViNhan);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restDonViNhanMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(donViNhanDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the DonViNhan in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamDonViNhan() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        donViNhan.setId(longCount.incrementAndGet());

        // Create the DonViNhan
        DonViNhanDTO donViNhanDTO = donViNhanMapper.toDto(donViNhan);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restDonViNhanMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(donViNhanDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the DonViNhan in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteDonViNhan() throws Exception {
        // Initialize the database
        insertedDonViNhan = donViNhanRepository.saveAndFlush(donViNhan);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the donViNhan
        restDonViNhanMockMvc
            .perform(delete(ENTITY_API_URL_ID, donViNhan.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return donViNhanRepository.count();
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

    protected DonViNhan getPersistedDonViNhan(DonViNhan donViNhan) {
        return donViNhanRepository.findById(donViNhan.getId()).orElseThrow();
    }

    protected void assertPersistedDonViNhanToMatchAllProperties(DonViNhan expectedDonViNhan) {
        assertDonViNhanAllPropertiesEquals(expectedDonViNhan, getPersistedDonViNhan(expectedDonViNhan));
    }

    protected void assertPersistedDonViNhanToMatchUpdatableProperties(DonViNhan expectedDonViNhan) {
        assertDonViNhanAllUpdatablePropertiesEquals(expectedDonViNhan, getPersistedDonViNhan(expectedDonViNhan));
    }
}
