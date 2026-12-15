package qlvb.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static qlvb.domain.VanBanAsserts.*;
import static qlvb.web.rest.TestUtil.createUpdateProxyForBean;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.time.LocalDate;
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
import qlvb.domain.NguoiDung;
import qlvb.domain.SoVanBan;
import qlvb.domain.VanBan;
import qlvb.domain.enumeration.DoKhan;
import qlvb.domain.enumeration.DoMat;
import qlvb.domain.enumeration.HuongVanBan;
import qlvb.domain.enumeration.TrangThaiVanBan;
import qlvb.repository.VanBanRepository;
import qlvb.service.VanBanService;
import qlvb.service.dto.VanBanDTO;
import qlvb.service.mapper.VanBanMapper;

/**
 * Integration tests for the {@link VanBanResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class VanBanResourceIT {

    private static final HuongVanBan DEFAULT_HUONG = HuongVanBan.DI;
    private static final HuongVanBan UPDATED_HUONG = HuongVanBan.DEN;

    private static final String DEFAULT_TRICH_YEU = "AAAAAAAAAA";
    private static final String UPDATED_TRICH_YEU = "BBBBBBBBBB";

    private static final String DEFAULT_HINH_THUC = "AAAAAAAAAA";
    private static final String UPDATED_HINH_THUC = "BBBBBBBBBB";

    private static final DoKhan DEFAULT_DO_KHAN = DoKhan.THUONG;
    private static final DoKhan UPDATED_DO_KHAN = DoKhan.KHAN;

    private static final DoMat DEFAULT_DO_MAT = DoMat.THUONG;
    private static final DoMat UPDATED_DO_MAT = DoMat.MAT;

    private static final String DEFAULT_LINH_VUC = "AAAAAAAAAA";
    private static final String UPDATED_LINH_VUC = "BBBBBBBBBB";

    private static final LocalDate DEFAULT_HAN_XU_LY = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_HAN_XU_LY = LocalDate.parse("2023-12-23");
    private static final LocalDate SMALLER_HAN_XU_LY = LocalDate.ofEpochDay(-1L);

    private static final Instant DEFAULT_NGAY_TAO = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_NGAY_TAO = Instant.ofEpochMilli(1703369096388L);

    private static final Integer DEFAULT_SO = 1;
    private static final Integer UPDATED_SO = 2;
    private static final Integer SMALLER_SO = 1 - 1;

    private static final String DEFAULT_SO_KY_HIEU = "AAAAAAAAAA";
    private static final String UPDATED_SO_KY_HIEU = "BBBBBBBBBB";

    private static final LocalDate DEFAULT_NGAY_VAN_BAN = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_NGAY_VAN_BAN = LocalDate.parse("2023-12-23");
    private static final LocalDate SMALLER_NGAY_VAN_BAN = LocalDate.ofEpochDay(-1L);

    private static final TrangThaiVanBan DEFAULT_TRANG_THAI = TrangThaiVanBan.DU_THAO;
    private static final TrangThaiVanBan UPDATED_TRANG_THAI = TrangThaiVanBan.CHO_KY;

    private static final String DEFAULT_LY_DO_TRA_LAI = "AAAAAAAAAA";
    private static final String UPDATED_LY_DO_TRA_LAI = "BBBBBBBBBB";

    private static final String DEFAULT_CO_QUAN_BAN_HANH = "AAAAAAAAAA";
    private static final String UPDATED_CO_QUAN_BAN_HANH = "BBBBBBBBBB";

    private static final LocalDate DEFAULT_NGAY_DEN = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_NGAY_DEN = LocalDate.parse("2023-12-23");
    private static final LocalDate SMALLER_NGAY_DEN = LocalDate.ofEpochDay(-1L);

    private static final String ENTITY_API_URL = "/api/van-bans";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    @Autowired
    private ObjectMapper om;

    @Autowired
    private VanBanRepository vanBanRepository;

    @Mock
    private VanBanRepository vanBanRepositoryMock;

    @Autowired
    private VanBanMapper vanBanMapper;

    @Mock
    private VanBanService vanBanServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restVanBanMockMvc;

    private VanBan vanBan;

    private VanBan insertedVanBan;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static VanBan createEntity(EntityManager em) {
        VanBan vanBan = new VanBan()
            .huong(DEFAULT_HUONG)
            .trichYeu(DEFAULT_TRICH_YEU)
            .hinhThuc(DEFAULT_HINH_THUC)
            .doKhan(DEFAULT_DO_KHAN)
            .doMat(DEFAULT_DO_MAT)
            .linhVuc(DEFAULT_LINH_VUC)
            .hanXuLy(DEFAULT_HAN_XU_LY)
            .ngayTao(DEFAULT_NGAY_TAO)
            .so(DEFAULT_SO)
            .soKyHieu(DEFAULT_SO_KY_HIEU)
            .ngayVanBan(DEFAULT_NGAY_VAN_BAN)
            .trangThai(DEFAULT_TRANG_THAI)
            .lyDoTraLai(DEFAULT_LY_DO_TRA_LAI)
            .coQuanBanHanh(DEFAULT_CO_QUAN_BAN_HANH)
            .ngayDen(DEFAULT_NGAY_DEN);
        // Add required entity
        DonVi donVi;
        if (TestUtil.findAll(em, DonVi.class).isEmpty()) {
            donVi = DonViResourceIT.createEntity();
            em.persist(donVi);
            em.flush();
        } else {
            donVi = TestUtil.findAll(em, DonVi.class).get(0);
        }
        vanBan.setDonVi(donVi);
        return vanBan;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static VanBan createUpdatedEntity(EntityManager em) {
        VanBan updatedVanBan = new VanBan()
            .huong(UPDATED_HUONG)
            .trichYeu(UPDATED_TRICH_YEU)
            .hinhThuc(UPDATED_HINH_THUC)
            .doKhan(UPDATED_DO_KHAN)
            .doMat(UPDATED_DO_MAT)
            .linhVuc(UPDATED_LINH_VUC)
            .hanXuLy(UPDATED_HAN_XU_LY)
            .ngayTao(UPDATED_NGAY_TAO)
            .so(UPDATED_SO)
            .soKyHieu(UPDATED_SO_KY_HIEU)
            .ngayVanBan(UPDATED_NGAY_VAN_BAN)
            .trangThai(UPDATED_TRANG_THAI)
            .lyDoTraLai(UPDATED_LY_DO_TRA_LAI)
            .coQuanBanHanh(UPDATED_CO_QUAN_BAN_HANH)
            .ngayDen(UPDATED_NGAY_DEN);
        // Add required entity
        DonVi donVi;
        if (TestUtil.findAll(em, DonVi.class).isEmpty()) {
            donVi = DonViResourceIT.createUpdatedEntity();
            em.persist(donVi);
            em.flush();
        } else {
            donVi = TestUtil.findAll(em, DonVi.class).get(0);
        }
        updatedVanBan.setDonVi(donVi);
        return updatedVanBan;
    }

    @BeforeEach
    void initTest() {
        vanBan = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedVanBan != null) {
            vanBanRepository.delete(insertedVanBan);
            insertedVanBan = null;
        }
    }

    @Test
    @Transactional
    void createVanBan() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the VanBan
        VanBanDTO vanBanDTO = vanBanMapper.toDto(vanBan);
        var returnedVanBanDTO = om.readValue(
            restVanBanMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(vanBanDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            VanBanDTO.class
        );

        // Validate the VanBan in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedVanBan = vanBanMapper.toEntity(returnedVanBanDTO);
        assertVanBanUpdatableFieldsEquals(returnedVanBan, getPersistedVanBan(returnedVanBan));

        insertedVanBan = returnedVanBan;
    }

    @Test
    @Transactional
    void createVanBanWithExistingId() throws Exception {
        // Create the VanBan with an existing ID
        vanBan.setId(1L);
        VanBanDTO vanBanDTO = vanBanMapper.toDto(vanBan);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restVanBanMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(vanBanDTO)))
            .andExpect(status().isBadRequest());

        // Validate the VanBan in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkHuongIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        vanBan.setHuong(null);

        // Create the VanBan, which fails.
        VanBanDTO vanBanDTO = vanBanMapper.toDto(vanBan);

        restVanBanMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(vanBanDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkTrichYeuIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        vanBan.setTrichYeu(null);

        // Create the VanBan, which fails.
        VanBanDTO vanBanDTO = vanBanMapper.toDto(vanBan);

        restVanBanMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(vanBanDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkTrangThaiIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        vanBan.setTrangThai(null);

        // Create the VanBan, which fails.
        VanBanDTO vanBanDTO = vanBanMapper.toDto(vanBan);

        restVanBanMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(vanBanDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllVanBans() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList
        restVanBanMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(vanBan.getId().intValue())))
            .andExpect(jsonPath("$.[*].huong").value(hasItem(DEFAULT_HUONG.toString())))
            .andExpect(jsonPath("$.[*].trichYeu").value(hasItem(DEFAULT_TRICH_YEU)))
            .andExpect(jsonPath("$.[*].hinhThuc").value(hasItem(DEFAULT_HINH_THUC)))
            .andExpect(jsonPath("$.[*].doKhan").value(hasItem(DEFAULT_DO_KHAN.toString())))
            .andExpect(jsonPath("$.[*].doMat").value(hasItem(DEFAULT_DO_MAT.toString())))
            .andExpect(jsonPath("$.[*].linhVuc").value(hasItem(DEFAULT_LINH_VUC)))
            .andExpect(jsonPath("$.[*].hanXuLy").value(hasItem(DEFAULT_HAN_XU_LY.toString())))
            .andExpect(jsonPath("$.[*].ngayTao").value(hasItem(DEFAULT_NGAY_TAO.toString())))
            .andExpect(jsonPath("$.[*].so").value(hasItem(DEFAULT_SO)))
            .andExpect(jsonPath("$.[*].soKyHieu").value(hasItem(DEFAULT_SO_KY_HIEU)))
            .andExpect(jsonPath("$.[*].ngayVanBan").value(hasItem(DEFAULT_NGAY_VAN_BAN.toString())))
            .andExpect(jsonPath("$.[*].trangThai").value(hasItem(DEFAULT_TRANG_THAI.toString())))
            .andExpect(jsonPath("$.[*].lyDoTraLai").value(hasItem(DEFAULT_LY_DO_TRA_LAI)))
            .andExpect(jsonPath("$.[*].coQuanBanHanh").value(hasItem(DEFAULT_CO_QUAN_BAN_HANH)))
            .andExpect(jsonPath("$.[*].ngayDen").value(hasItem(DEFAULT_NGAY_DEN.toString())));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllVanBansWithEagerRelationshipsIsEnabled() throws Exception {
        when(vanBanServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restVanBanMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(vanBanServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllVanBansWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(vanBanServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restVanBanMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(vanBanRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getVanBan() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get the vanBan
        restVanBanMockMvc
            .perform(get(ENTITY_API_URL_ID, vanBan.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(vanBan.getId().intValue()))
            .andExpect(jsonPath("$.huong").value(DEFAULT_HUONG.toString()))
            .andExpect(jsonPath("$.trichYeu").value(DEFAULT_TRICH_YEU))
            .andExpect(jsonPath("$.hinhThuc").value(DEFAULT_HINH_THUC))
            .andExpect(jsonPath("$.doKhan").value(DEFAULT_DO_KHAN.toString()))
            .andExpect(jsonPath("$.doMat").value(DEFAULT_DO_MAT.toString()))
            .andExpect(jsonPath("$.linhVuc").value(DEFAULT_LINH_VUC))
            .andExpect(jsonPath("$.hanXuLy").value(DEFAULT_HAN_XU_LY.toString()))
            .andExpect(jsonPath("$.ngayTao").value(DEFAULT_NGAY_TAO.toString()))
            .andExpect(jsonPath("$.so").value(DEFAULT_SO))
            .andExpect(jsonPath("$.soKyHieu").value(DEFAULT_SO_KY_HIEU))
            .andExpect(jsonPath("$.ngayVanBan").value(DEFAULT_NGAY_VAN_BAN.toString()))
            .andExpect(jsonPath("$.trangThai").value(DEFAULT_TRANG_THAI.toString()))
            .andExpect(jsonPath("$.lyDoTraLai").value(DEFAULT_LY_DO_TRA_LAI))
            .andExpect(jsonPath("$.coQuanBanHanh").value(DEFAULT_CO_QUAN_BAN_HANH))
            .andExpect(jsonPath("$.ngayDen").value(DEFAULT_NGAY_DEN.toString()));
    }

    @Test
    @Transactional
    void getVanBansByIdFiltering() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        Long id = vanBan.getId();

        defaultVanBanFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultVanBanFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultVanBanFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllVanBansByHuongIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where huong equals to
        defaultVanBanFiltering("huong.equals=" + DEFAULT_HUONG, "huong.equals=" + UPDATED_HUONG);
    }

    @Test
    @Transactional
    void getAllVanBansByHuongIsInShouldWork() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where huong in
        defaultVanBanFiltering("huong.in=" + DEFAULT_HUONG + "," + UPDATED_HUONG, "huong.in=" + UPDATED_HUONG);
    }

    @Test
    @Transactional
    void getAllVanBansByHuongIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where huong is not null
        defaultVanBanFiltering("huong.specified=true", "huong.specified=false");
    }

    @Test
    @Transactional
    void getAllVanBansByTrichYeuIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where trichYeu equals to
        defaultVanBanFiltering("trichYeu.equals=" + DEFAULT_TRICH_YEU, "trichYeu.equals=" + UPDATED_TRICH_YEU);
    }

    @Test
    @Transactional
    void getAllVanBansByTrichYeuIsInShouldWork() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where trichYeu in
        defaultVanBanFiltering("trichYeu.in=" + DEFAULT_TRICH_YEU + "," + UPDATED_TRICH_YEU, "trichYeu.in=" + UPDATED_TRICH_YEU);
    }

    @Test
    @Transactional
    void getAllVanBansByTrichYeuIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where trichYeu is not null
        defaultVanBanFiltering("trichYeu.specified=true", "trichYeu.specified=false");
    }

    @Test
    @Transactional
    void getAllVanBansByTrichYeuContainsSomething() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where trichYeu contains
        defaultVanBanFiltering("trichYeu.contains=" + DEFAULT_TRICH_YEU, "trichYeu.contains=" + UPDATED_TRICH_YEU);
    }

    @Test
    @Transactional
    void getAllVanBansByTrichYeuNotContainsSomething() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where trichYeu does not contain
        defaultVanBanFiltering("trichYeu.doesNotContain=" + UPDATED_TRICH_YEU, "trichYeu.doesNotContain=" + DEFAULT_TRICH_YEU);
    }

    @Test
    @Transactional
    void getAllVanBansByHinhThucIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where hinhThuc equals to
        defaultVanBanFiltering("hinhThuc.equals=" + DEFAULT_HINH_THUC, "hinhThuc.equals=" + UPDATED_HINH_THUC);
    }

    @Test
    @Transactional
    void getAllVanBansByHinhThucIsInShouldWork() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where hinhThuc in
        defaultVanBanFiltering("hinhThuc.in=" + DEFAULT_HINH_THUC + "," + UPDATED_HINH_THUC, "hinhThuc.in=" + UPDATED_HINH_THUC);
    }

    @Test
    @Transactional
    void getAllVanBansByHinhThucIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where hinhThuc is not null
        defaultVanBanFiltering("hinhThuc.specified=true", "hinhThuc.specified=false");
    }

    @Test
    @Transactional
    void getAllVanBansByHinhThucContainsSomething() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where hinhThuc contains
        defaultVanBanFiltering("hinhThuc.contains=" + DEFAULT_HINH_THUC, "hinhThuc.contains=" + UPDATED_HINH_THUC);
    }

    @Test
    @Transactional
    void getAllVanBansByHinhThucNotContainsSomething() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where hinhThuc does not contain
        defaultVanBanFiltering("hinhThuc.doesNotContain=" + UPDATED_HINH_THUC, "hinhThuc.doesNotContain=" + DEFAULT_HINH_THUC);
    }

    @Test
    @Transactional
    void getAllVanBansByDoKhanIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where doKhan equals to
        defaultVanBanFiltering("doKhan.equals=" + DEFAULT_DO_KHAN, "doKhan.equals=" + UPDATED_DO_KHAN);
    }

    @Test
    @Transactional
    void getAllVanBansByDoKhanIsInShouldWork() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where doKhan in
        defaultVanBanFiltering("doKhan.in=" + DEFAULT_DO_KHAN + "," + UPDATED_DO_KHAN, "doKhan.in=" + UPDATED_DO_KHAN);
    }

    @Test
    @Transactional
    void getAllVanBansByDoKhanIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where doKhan is not null
        defaultVanBanFiltering("doKhan.specified=true", "doKhan.specified=false");
    }

    @Test
    @Transactional
    void getAllVanBansByDoMatIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where doMat equals to
        defaultVanBanFiltering("doMat.equals=" + DEFAULT_DO_MAT, "doMat.equals=" + UPDATED_DO_MAT);
    }

    @Test
    @Transactional
    void getAllVanBansByDoMatIsInShouldWork() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where doMat in
        defaultVanBanFiltering("doMat.in=" + DEFAULT_DO_MAT + "," + UPDATED_DO_MAT, "doMat.in=" + UPDATED_DO_MAT);
    }

    @Test
    @Transactional
    void getAllVanBansByDoMatIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where doMat is not null
        defaultVanBanFiltering("doMat.specified=true", "doMat.specified=false");
    }

    @Test
    @Transactional
    void getAllVanBansByLinhVucIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where linhVuc equals to
        defaultVanBanFiltering("linhVuc.equals=" + DEFAULT_LINH_VUC, "linhVuc.equals=" + UPDATED_LINH_VUC);
    }

    @Test
    @Transactional
    void getAllVanBansByLinhVucIsInShouldWork() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where linhVuc in
        defaultVanBanFiltering("linhVuc.in=" + DEFAULT_LINH_VUC + "," + UPDATED_LINH_VUC, "linhVuc.in=" + UPDATED_LINH_VUC);
    }

    @Test
    @Transactional
    void getAllVanBansByLinhVucIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where linhVuc is not null
        defaultVanBanFiltering("linhVuc.specified=true", "linhVuc.specified=false");
    }

    @Test
    @Transactional
    void getAllVanBansByLinhVucContainsSomething() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where linhVuc contains
        defaultVanBanFiltering("linhVuc.contains=" + DEFAULT_LINH_VUC, "linhVuc.contains=" + UPDATED_LINH_VUC);
    }

    @Test
    @Transactional
    void getAllVanBansByLinhVucNotContainsSomething() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where linhVuc does not contain
        defaultVanBanFiltering("linhVuc.doesNotContain=" + UPDATED_LINH_VUC, "linhVuc.doesNotContain=" + DEFAULT_LINH_VUC);
    }

    @Test
    @Transactional
    void getAllVanBansByHanXuLyIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where hanXuLy equals to
        defaultVanBanFiltering("hanXuLy.equals=" + DEFAULT_HAN_XU_LY, "hanXuLy.equals=" + UPDATED_HAN_XU_LY);
    }

    @Test
    @Transactional
    void getAllVanBansByHanXuLyIsInShouldWork() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where hanXuLy in
        defaultVanBanFiltering("hanXuLy.in=" + DEFAULT_HAN_XU_LY + "," + UPDATED_HAN_XU_LY, "hanXuLy.in=" + UPDATED_HAN_XU_LY);
    }

    @Test
    @Transactional
    void getAllVanBansByHanXuLyIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where hanXuLy is not null
        defaultVanBanFiltering("hanXuLy.specified=true", "hanXuLy.specified=false");
    }

    @Test
    @Transactional
    void getAllVanBansByHanXuLyIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where hanXuLy is greater than or equal to
        defaultVanBanFiltering("hanXuLy.greaterThanOrEqual=" + DEFAULT_HAN_XU_LY, "hanXuLy.greaterThanOrEqual=" + UPDATED_HAN_XU_LY);
    }

    @Test
    @Transactional
    void getAllVanBansByHanXuLyIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where hanXuLy is less than or equal to
        defaultVanBanFiltering("hanXuLy.lessThanOrEqual=" + DEFAULT_HAN_XU_LY, "hanXuLy.lessThanOrEqual=" + SMALLER_HAN_XU_LY);
    }

    @Test
    @Transactional
    void getAllVanBansByHanXuLyIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where hanXuLy is less than
        defaultVanBanFiltering("hanXuLy.lessThan=" + UPDATED_HAN_XU_LY, "hanXuLy.lessThan=" + DEFAULT_HAN_XU_LY);
    }

    @Test
    @Transactional
    void getAllVanBansByHanXuLyIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where hanXuLy is greater than
        defaultVanBanFiltering("hanXuLy.greaterThan=" + SMALLER_HAN_XU_LY, "hanXuLy.greaterThan=" + DEFAULT_HAN_XU_LY);
    }

    @Test
    @Transactional
    void getAllVanBansByNgayTaoIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where ngayTao equals to
        defaultVanBanFiltering("ngayTao.equals=" + DEFAULT_NGAY_TAO, "ngayTao.equals=" + UPDATED_NGAY_TAO);
    }

    @Test
    @Transactional
    void getAllVanBansByNgayTaoIsInShouldWork() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where ngayTao in
        defaultVanBanFiltering("ngayTao.in=" + DEFAULT_NGAY_TAO + "," + UPDATED_NGAY_TAO, "ngayTao.in=" + UPDATED_NGAY_TAO);
    }

    @Test
    @Transactional
    void getAllVanBansByNgayTaoIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where ngayTao is not null
        defaultVanBanFiltering("ngayTao.specified=true", "ngayTao.specified=false");
    }

    @Test
    @Transactional
    void getAllVanBansBySoIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where so equals to
        defaultVanBanFiltering("so.equals=" + DEFAULT_SO, "so.equals=" + UPDATED_SO);
    }

    @Test
    @Transactional
    void getAllVanBansBySoIsInShouldWork() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where so in
        defaultVanBanFiltering("so.in=" + DEFAULT_SO + "," + UPDATED_SO, "so.in=" + UPDATED_SO);
    }

    @Test
    @Transactional
    void getAllVanBansBySoIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where so is not null
        defaultVanBanFiltering("so.specified=true", "so.specified=false");
    }

    @Test
    @Transactional
    void getAllVanBansBySoIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where so is greater than or equal to
        defaultVanBanFiltering("so.greaterThanOrEqual=" + DEFAULT_SO, "so.greaterThanOrEqual=" + UPDATED_SO);
    }

    @Test
    @Transactional
    void getAllVanBansBySoIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where so is less than or equal to
        defaultVanBanFiltering("so.lessThanOrEqual=" + DEFAULT_SO, "so.lessThanOrEqual=" + SMALLER_SO);
    }

    @Test
    @Transactional
    void getAllVanBansBySoIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where so is less than
        defaultVanBanFiltering("so.lessThan=" + UPDATED_SO, "so.lessThan=" + DEFAULT_SO);
    }

    @Test
    @Transactional
    void getAllVanBansBySoIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where so is greater than
        defaultVanBanFiltering("so.greaterThan=" + SMALLER_SO, "so.greaterThan=" + DEFAULT_SO);
    }

    @Test
    @Transactional
    void getAllVanBansBySoKyHieuIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where soKyHieu equals to
        defaultVanBanFiltering("soKyHieu.equals=" + DEFAULT_SO_KY_HIEU, "soKyHieu.equals=" + UPDATED_SO_KY_HIEU);
    }

    @Test
    @Transactional
    void getAllVanBansBySoKyHieuIsInShouldWork() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where soKyHieu in
        defaultVanBanFiltering("soKyHieu.in=" + DEFAULT_SO_KY_HIEU + "," + UPDATED_SO_KY_HIEU, "soKyHieu.in=" + UPDATED_SO_KY_HIEU);
    }

    @Test
    @Transactional
    void getAllVanBansBySoKyHieuIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where soKyHieu is not null
        defaultVanBanFiltering("soKyHieu.specified=true", "soKyHieu.specified=false");
    }

    @Test
    @Transactional
    void getAllVanBansBySoKyHieuContainsSomething() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where soKyHieu contains
        defaultVanBanFiltering("soKyHieu.contains=" + DEFAULT_SO_KY_HIEU, "soKyHieu.contains=" + UPDATED_SO_KY_HIEU);
    }

    @Test
    @Transactional
    void getAllVanBansBySoKyHieuNotContainsSomething() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where soKyHieu does not contain
        defaultVanBanFiltering("soKyHieu.doesNotContain=" + UPDATED_SO_KY_HIEU, "soKyHieu.doesNotContain=" + DEFAULT_SO_KY_HIEU);
    }

    @Test
    @Transactional
    void getAllVanBansByNgayVanBanIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where ngayVanBan equals to
        defaultVanBanFiltering("ngayVanBan.equals=" + DEFAULT_NGAY_VAN_BAN, "ngayVanBan.equals=" + UPDATED_NGAY_VAN_BAN);
    }

    @Test
    @Transactional
    void getAllVanBansByNgayVanBanIsInShouldWork() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where ngayVanBan in
        defaultVanBanFiltering(
            "ngayVanBan.in=" + DEFAULT_NGAY_VAN_BAN + "," + UPDATED_NGAY_VAN_BAN,
            "ngayVanBan.in=" + UPDATED_NGAY_VAN_BAN
        );
    }

    @Test
    @Transactional
    void getAllVanBansByNgayVanBanIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where ngayVanBan is not null
        defaultVanBanFiltering("ngayVanBan.specified=true", "ngayVanBan.specified=false");
    }

    @Test
    @Transactional
    void getAllVanBansByNgayVanBanIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where ngayVanBan is greater than or equal to
        defaultVanBanFiltering(
            "ngayVanBan.greaterThanOrEqual=" + DEFAULT_NGAY_VAN_BAN,
            "ngayVanBan.greaterThanOrEqual=" + UPDATED_NGAY_VAN_BAN
        );
    }

    @Test
    @Transactional
    void getAllVanBansByNgayVanBanIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where ngayVanBan is less than or equal to
        defaultVanBanFiltering("ngayVanBan.lessThanOrEqual=" + DEFAULT_NGAY_VAN_BAN, "ngayVanBan.lessThanOrEqual=" + SMALLER_NGAY_VAN_BAN);
    }

    @Test
    @Transactional
    void getAllVanBansByNgayVanBanIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where ngayVanBan is less than
        defaultVanBanFiltering("ngayVanBan.lessThan=" + UPDATED_NGAY_VAN_BAN, "ngayVanBan.lessThan=" + DEFAULT_NGAY_VAN_BAN);
    }

    @Test
    @Transactional
    void getAllVanBansByNgayVanBanIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where ngayVanBan is greater than
        defaultVanBanFiltering("ngayVanBan.greaterThan=" + SMALLER_NGAY_VAN_BAN, "ngayVanBan.greaterThan=" + DEFAULT_NGAY_VAN_BAN);
    }

    @Test
    @Transactional
    void getAllVanBansByTrangThaiIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where trangThai equals to
        defaultVanBanFiltering("trangThai.equals=" + DEFAULT_TRANG_THAI, "trangThai.equals=" + UPDATED_TRANG_THAI);
    }

    @Test
    @Transactional
    void getAllVanBansByTrangThaiIsInShouldWork() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where trangThai in
        defaultVanBanFiltering("trangThai.in=" + DEFAULT_TRANG_THAI + "," + UPDATED_TRANG_THAI, "trangThai.in=" + UPDATED_TRANG_THAI);
    }

    @Test
    @Transactional
    void getAllVanBansByTrangThaiIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where trangThai is not null
        defaultVanBanFiltering("trangThai.specified=true", "trangThai.specified=false");
    }

    @Test
    @Transactional
    void getAllVanBansByLyDoTraLaiIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where lyDoTraLai equals to
        defaultVanBanFiltering("lyDoTraLai.equals=" + DEFAULT_LY_DO_TRA_LAI, "lyDoTraLai.equals=" + UPDATED_LY_DO_TRA_LAI);
    }

    @Test
    @Transactional
    void getAllVanBansByLyDoTraLaiIsInShouldWork() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where lyDoTraLai in
        defaultVanBanFiltering(
            "lyDoTraLai.in=" + DEFAULT_LY_DO_TRA_LAI + "," + UPDATED_LY_DO_TRA_LAI,
            "lyDoTraLai.in=" + UPDATED_LY_DO_TRA_LAI
        );
    }

    @Test
    @Transactional
    void getAllVanBansByLyDoTraLaiIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where lyDoTraLai is not null
        defaultVanBanFiltering("lyDoTraLai.specified=true", "lyDoTraLai.specified=false");
    }

    @Test
    @Transactional
    void getAllVanBansByLyDoTraLaiContainsSomething() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where lyDoTraLai contains
        defaultVanBanFiltering("lyDoTraLai.contains=" + DEFAULT_LY_DO_TRA_LAI, "lyDoTraLai.contains=" + UPDATED_LY_DO_TRA_LAI);
    }

    @Test
    @Transactional
    void getAllVanBansByLyDoTraLaiNotContainsSomething() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where lyDoTraLai does not contain
        defaultVanBanFiltering("lyDoTraLai.doesNotContain=" + UPDATED_LY_DO_TRA_LAI, "lyDoTraLai.doesNotContain=" + DEFAULT_LY_DO_TRA_LAI);
    }

    @Test
    @Transactional
    void getAllVanBansByCoQuanBanHanhIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where coQuanBanHanh equals to
        defaultVanBanFiltering("coQuanBanHanh.equals=" + DEFAULT_CO_QUAN_BAN_HANH, "coQuanBanHanh.equals=" + UPDATED_CO_QUAN_BAN_HANH);
    }

    @Test
    @Transactional
    void getAllVanBansByCoQuanBanHanhIsInShouldWork() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where coQuanBanHanh in
        defaultVanBanFiltering(
            "coQuanBanHanh.in=" + DEFAULT_CO_QUAN_BAN_HANH + "," + UPDATED_CO_QUAN_BAN_HANH,
            "coQuanBanHanh.in=" + UPDATED_CO_QUAN_BAN_HANH
        );
    }

    @Test
    @Transactional
    void getAllVanBansByCoQuanBanHanhIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where coQuanBanHanh is not null
        defaultVanBanFiltering("coQuanBanHanh.specified=true", "coQuanBanHanh.specified=false");
    }

    @Test
    @Transactional
    void getAllVanBansByCoQuanBanHanhContainsSomething() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where coQuanBanHanh contains
        defaultVanBanFiltering("coQuanBanHanh.contains=" + DEFAULT_CO_QUAN_BAN_HANH, "coQuanBanHanh.contains=" + UPDATED_CO_QUAN_BAN_HANH);
    }

    @Test
    @Transactional
    void getAllVanBansByCoQuanBanHanhNotContainsSomething() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where coQuanBanHanh does not contain
        defaultVanBanFiltering(
            "coQuanBanHanh.doesNotContain=" + UPDATED_CO_QUAN_BAN_HANH,
            "coQuanBanHanh.doesNotContain=" + DEFAULT_CO_QUAN_BAN_HANH
        );
    }

    @Test
    @Transactional
    void getAllVanBansByNgayDenIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where ngayDen equals to
        defaultVanBanFiltering("ngayDen.equals=" + DEFAULT_NGAY_DEN, "ngayDen.equals=" + UPDATED_NGAY_DEN);
    }

    @Test
    @Transactional
    void getAllVanBansByNgayDenIsInShouldWork() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where ngayDen in
        defaultVanBanFiltering("ngayDen.in=" + DEFAULT_NGAY_DEN + "," + UPDATED_NGAY_DEN, "ngayDen.in=" + UPDATED_NGAY_DEN);
    }

    @Test
    @Transactional
    void getAllVanBansByNgayDenIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where ngayDen is not null
        defaultVanBanFiltering("ngayDen.specified=true", "ngayDen.specified=false");
    }

    @Test
    @Transactional
    void getAllVanBansByNgayDenIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where ngayDen is greater than or equal to
        defaultVanBanFiltering("ngayDen.greaterThanOrEqual=" + DEFAULT_NGAY_DEN, "ngayDen.greaterThanOrEqual=" + UPDATED_NGAY_DEN);
    }

    @Test
    @Transactional
    void getAllVanBansByNgayDenIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where ngayDen is less than or equal to
        defaultVanBanFiltering("ngayDen.lessThanOrEqual=" + DEFAULT_NGAY_DEN, "ngayDen.lessThanOrEqual=" + SMALLER_NGAY_DEN);
    }

    @Test
    @Transactional
    void getAllVanBansByNgayDenIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where ngayDen is less than
        defaultVanBanFiltering("ngayDen.lessThan=" + UPDATED_NGAY_DEN, "ngayDen.lessThan=" + DEFAULT_NGAY_DEN);
    }

    @Test
    @Transactional
    void getAllVanBansByNgayDenIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        // Get all the vanBanList where ngayDen is greater than
        defaultVanBanFiltering("ngayDen.greaterThan=" + SMALLER_NGAY_DEN, "ngayDen.greaterThan=" + DEFAULT_NGAY_DEN);
    }

    @Test
    @Transactional
    void getAllVanBansByDonViIsEqualToSomething() throws Exception {
        DonVi donVi;
        if (TestUtil.findAll(em, DonVi.class).isEmpty()) {
            vanBanRepository.saveAndFlush(vanBan);
            donVi = DonViResourceIT.createEntity();
        } else {
            donVi = TestUtil.findAll(em, DonVi.class).get(0);
        }
        em.persist(donVi);
        em.flush();
        vanBan.setDonVi(donVi);
        vanBanRepository.saveAndFlush(vanBan);
        Long donViId = donVi.getId();
        // Get all the vanBanList where donVi equals to donViId
        defaultVanBanShouldBeFound("donViId.equals=" + donViId);

        // Get all the vanBanList where donVi equals to (donViId + 1)
        defaultVanBanShouldNotBeFound("donViId.equals=" + (donViId + 1));
    }

    @Test
    @Transactional
    void getAllVanBansBySoVanBanIsEqualToSomething() throws Exception {
        SoVanBan soVanBan;
        if (TestUtil.findAll(em, SoVanBan.class).isEmpty()) {
            vanBanRepository.saveAndFlush(vanBan);
            soVanBan = SoVanBanResourceIT.createEntity(em);
        } else {
            soVanBan = TestUtil.findAll(em, SoVanBan.class).get(0);
        }
        em.persist(soVanBan);
        em.flush();
        vanBan.setSoVanBan(soVanBan);
        vanBanRepository.saveAndFlush(vanBan);
        Long soVanBanId = soVanBan.getId();
        // Get all the vanBanList where soVanBan equals to soVanBanId
        defaultVanBanShouldBeFound("soVanBanId.equals=" + soVanBanId);

        // Get all the vanBanList where soVanBan equals to (soVanBanId + 1)
        defaultVanBanShouldNotBeFound("soVanBanId.equals=" + (soVanBanId + 1));
    }

    @Test
    @Transactional
    void getAllVanBansByNguoiTaoIsEqualToSomething() throws Exception {
        NguoiDung nguoiTao;
        if (TestUtil.findAll(em, NguoiDung.class).isEmpty()) {
            vanBanRepository.saveAndFlush(vanBan);
            nguoiTao = NguoiDungResourceIT.createEntity();
        } else {
            nguoiTao = TestUtil.findAll(em, NguoiDung.class).get(0);
        }
        em.persist(nguoiTao);
        em.flush();
        vanBan.setNguoiTao(nguoiTao);
        vanBanRepository.saveAndFlush(vanBan);
        Long nguoiTaoId = nguoiTao.getId();
        // Get all the vanBanList where nguoiTao equals to nguoiTaoId
        defaultVanBanShouldBeFound("nguoiTaoId.equals=" + nguoiTaoId);

        // Get all the vanBanList where nguoiTao equals to (nguoiTaoId + 1)
        defaultVanBanShouldNotBeFound("nguoiTaoId.equals=" + (nguoiTaoId + 1));
    }

    @Test
    @Transactional
    void getAllVanBansByNguoiXuLyIsEqualToSomething() throws Exception {
        NguoiDung nguoiXuLy;
        if (TestUtil.findAll(em, NguoiDung.class).isEmpty()) {
            vanBanRepository.saveAndFlush(vanBan);
            nguoiXuLy = NguoiDungResourceIT.createEntity();
        } else {
            nguoiXuLy = TestUtil.findAll(em, NguoiDung.class).get(0);
        }
        em.persist(nguoiXuLy);
        em.flush();
        vanBan.setNguoiXuLy(nguoiXuLy);
        vanBanRepository.saveAndFlush(vanBan);
        Long nguoiXuLyId = nguoiXuLy.getId();
        // Get all the vanBanList where nguoiXuLy equals to nguoiXuLyId
        defaultVanBanShouldBeFound("nguoiXuLyId.equals=" + nguoiXuLyId);

        // Get all the vanBanList where nguoiXuLy equals to (nguoiXuLyId + 1)
        defaultVanBanShouldNotBeFound("nguoiXuLyId.equals=" + (nguoiXuLyId + 1));
    }

    private void defaultVanBanFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultVanBanShouldBeFound(shouldBeFound);
        defaultVanBanShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultVanBanShouldBeFound(String filter) throws Exception {
        restVanBanMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(vanBan.getId().intValue())))
            .andExpect(jsonPath("$.[*].huong").value(hasItem(DEFAULT_HUONG.toString())))
            .andExpect(jsonPath("$.[*].trichYeu").value(hasItem(DEFAULT_TRICH_YEU)))
            .andExpect(jsonPath("$.[*].hinhThuc").value(hasItem(DEFAULT_HINH_THUC)))
            .andExpect(jsonPath("$.[*].doKhan").value(hasItem(DEFAULT_DO_KHAN.toString())))
            .andExpect(jsonPath("$.[*].doMat").value(hasItem(DEFAULT_DO_MAT.toString())))
            .andExpect(jsonPath("$.[*].linhVuc").value(hasItem(DEFAULT_LINH_VUC)))
            .andExpect(jsonPath("$.[*].hanXuLy").value(hasItem(DEFAULT_HAN_XU_LY.toString())))
            .andExpect(jsonPath("$.[*].ngayTao").value(hasItem(DEFAULT_NGAY_TAO.toString())))
            .andExpect(jsonPath("$.[*].so").value(hasItem(DEFAULT_SO)))
            .andExpect(jsonPath("$.[*].soKyHieu").value(hasItem(DEFAULT_SO_KY_HIEU)))
            .andExpect(jsonPath("$.[*].ngayVanBan").value(hasItem(DEFAULT_NGAY_VAN_BAN.toString())))
            .andExpect(jsonPath("$.[*].trangThai").value(hasItem(DEFAULT_TRANG_THAI.toString())))
            .andExpect(jsonPath("$.[*].lyDoTraLai").value(hasItem(DEFAULT_LY_DO_TRA_LAI)))
            .andExpect(jsonPath("$.[*].coQuanBanHanh").value(hasItem(DEFAULT_CO_QUAN_BAN_HANH)))
            .andExpect(jsonPath("$.[*].ngayDen").value(hasItem(DEFAULT_NGAY_DEN.toString())));

        // Check, that the count call also returns 1
        restVanBanMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultVanBanShouldNotBeFound(String filter) throws Exception {
        restVanBanMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restVanBanMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingVanBan() throws Exception {
        // Get the vanBan
        restVanBanMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingVanBan() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the vanBan
        VanBan updatedVanBan = vanBanRepository.findById(vanBan.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedVanBan are not directly saved in db
        em.detach(updatedVanBan);
        updatedVanBan
            .huong(UPDATED_HUONG)
            .trichYeu(UPDATED_TRICH_YEU)
            .hinhThuc(UPDATED_HINH_THUC)
            .doKhan(UPDATED_DO_KHAN)
            .doMat(UPDATED_DO_MAT)
            .linhVuc(UPDATED_LINH_VUC)
            .hanXuLy(UPDATED_HAN_XU_LY)
            .ngayTao(UPDATED_NGAY_TAO)
            .so(UPDATED_SO)
            .soKyHieu(UPDATED_SO_KY_HIEU)
            .ngayVanBan(UPDATED_NGAY_VAN_BAN)
            .trangThai(UPDATED_TRANG_THAI)
            .lyDoTraLai(UPDATED_LY_DO_TRA_LAI)
            .coQuanBanHanh(UPDATED_CO_QUAN_BAN_HANH)
            .ngayDen(UPDATED_NGAY_DEN);
        VanBanDTO vanBanDTO = vanBanMapper.toDto(updatedVanBan);

        restVanBanMockMvc
            .perform(
                put(ENTITY_API_URL_ID, vanBanDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(vanBanDTO))
            )
            .andExpect(status().isOk());

        // Validate the VanBan in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedVanBanToMatchAllProperties(updatedVanBan);
    }

    @Test
    @Transactional
    void putNonExistingVanBan() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        vanBan.setId(longCount.incrementAndGet());

        // Create the VanBan
        VanBanDTO vanBanDTO = vanBanMapper.toDto(vanBan);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restVanBanMockMvc
            .perform(
                put(ENTITY_API_URL_ID, vanBanDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(vanBanDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the VanBan in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchVanBan() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        vanBan.setId(longCount.incrementAndGet());

        // Create the VanBan
        VanBanDTO vanBanDTO = vanBanMapper.toDto(vanBan);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restVanBanMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(vanBanDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the VanBan in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamVanBan() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        vanBan.setId(longCount.incrementAndGet());

        // Create the VanBan
        VanBanDTO vanBanDTO = vanBanMapper.toDto(vanBan);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restVanBanMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(vanBanDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the VanBan in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateVanBanWithPatch() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the vanBan using partial update
        VanBan partialUpdatedVanBan = new VanBan();
        partialUpdatedVanBan.setId(vanBan.getId());

        partialUpdatedVanBan
            .hinhThuc(UPDATED_HINH_THUC)
            .doKhan(UPDATED_DO_KHAN)
            .doMat(UPDATED_DO_MAT)
            .linhVuc(UPDATED_LINH_VUC)
            .hanXuLy(UPDATED_HAN_XU_LY)
            .so(UPDATED_SO)
            .soKyHieu(UPDATED_SO_KY_HIEU)
            .ngayVanBan(UPDATED_NGAY_VAN_BAN)
            .trangThai(UPDATED_TRANG_THAI)
            .lyDoTraLai(UPDATED_LY_DO_TRA_LAI)
            .ngayDen(UPDATED_NGAY_DEN);

        restVanBanMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedVanBan.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedVanBan))
            )
            .andExpect(status().isOk());

        // Validate the VanBan in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertVanBanUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedVanBan, vanBan), getPersistedVanBan(vanBan));
    }

    @Test
    @Transactional
    void fullUpdateVanBanWithPatch() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the vanBan using partial update
        VanBan partialUpdatedVanBan = new VanBan();
        partialUpdatedVanBan.setId(vanBan.getId());

        partialUpdatedVanBan
            .huong(UPDATED_HUONG)
            .trichYeu(UPDATED_TRICH_YEU)
            .hinhThuc(UPDATED_HINH_THUC)
            .doKhan(UPDATED_DO_KHAN)
            .doMat(UPDATED_DO_MAT)
            .linhVuc(UPDATED_LINH_VUC)
            .hanXuLy(UPDATED_HAN_XU_LY)
            .ngayTao(UPDATED_NGAY_TAO)
            .so(UPDATED_SO)
            .soKyHieu(UPDATED_SO_KY_HIEU)
            .ngayVanBan(UPDATED_NGAY_VAN_BAN)
            .trangThai(UPDATED_TRANG_THAI)
            .lyDoTraLai(UPDATED_LY_DO_TRA_LAI)
            .coQuanBanHanh(UPDATED_CO_QUAN_BAN_HANH)
            .ngayDen(UPDATED_NGAY_DEN);

        restVanBanMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedVanBan.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedVanBan))
            )
            .andExpect(status().isOk());

        // Validate the VanBan in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertVanBanUpdatableFieldsEquals(partialUpdatedVanBan, getPersistedVanBan(partialUpdatedVanBan));
    }

    @Test
    @Transactional
    void patchNonExistingVanBan() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        vanBan.setId(longCount.incrementAndGet());

        // Create the VanBan
        VanBanDTO vanBanDTO = vanBanMapper.toDto(vanBan);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restVanBanMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, vanBanDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(vanBanDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the VanBan in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchVanBan() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        vanBan.setId(longCount.incrementAndGet());

        // Create the VanBan
        VanBanDTO vanBanDTO = vanBanMapper.toDto(vanBan);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restVanBanMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(vanBanDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the VanBan in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamVanBan() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        vanBan.setId(longCount.incrementAndGet());

        // Create the VanBan
        VanBanDTO vanBanDTO = vanBanMapper.toDto(vanBan);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restVanBanMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(vanBanDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the VanBan in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteVanBan() throws Exception {
        // Initialize the database
        insertedVanBan = vanBanRepository.saveAndFlush(vanBan);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the vanBan
        restVanBanMockMvc
            .perform(delete(ENTITY_API_URL_ID, vanBan.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return vanBanRepository.count();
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

    protected VanBan getPersistedVanBan(VanBan vanBan) {
        return vanBanRepository.findById(vanBan.getId()).orElseThrow();
    }

    protected void assertPersistedVanBanToMatchAllProperties(VanBan expectedVanBan) {
        assertVanBanAllPropertiesEquals(expectedVanBan, getPersistedVanBan(expectedVanBan));
    }

    protected void assertPersistedVanBanToMatchUpdatableProperties(VanBan expectedVanBan) {
        assertVanBanAllUpdatablePropertiesEquals(expectedVanBan, getPersistedVanBan(expectedVanBan));
    }
}
