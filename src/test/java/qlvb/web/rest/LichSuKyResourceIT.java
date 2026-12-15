package qlvb.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static qlvb.domain.LichSuKyAsserts.*;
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
import qlvb.domain.LichSuKy;
import qlvb.domain.NguoiDung;
import qlvb.domain.TepVanBan;
import qlvb.domain.enumeration.KetQuaKy;
import qlvb.domain.enumeration.LoaiKy;
import qlvb.repository.LichSuKyRepository;
import qlvb.service.LichSuKyService;
import qlvb.service.dto.LichSuKyDTO;
import qlvb.service.mapper.LichSuKyMapper;

/**
 * Integration tests for the {@link LichSuKyResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class LichSuKyResourceIT {

    private static final LoaiKy DEFAULT_LOAI_KY = LoaiKy.KY_NHAY;
    private static final LoaiKy UPDATED_LOAI_KY = LoaiKy.KY_CHINH;

    private static final Instant DEFAULT_THOI_GIAN = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_THOI_GIAN = Instant.ofEpochMilli(1703369096388L);

    private static final String DEFAULT_MA_BAM_TRUOC = "AAAAAAAAAA";
    private static final String UPDATED_MA_BAM_TRUOC = "BBBBBBBBBB";

    private static final String DEFAULT_MA_BAM_SAU = "AAAAAAAAAA";
    private static final String UPDATED_MA_BAM_SAU = "BBBBBBBBBB";

    private static final KetQuaKy DEFAULT_KET_QUA = KetQuaKy.THANH_CONG;
    private static final KetQuaKy UPDATED_KET_QUA = KetQuaKy.THAT_BAI;

    private static final String DEFAULT_THONG_BAO = "AAAAAAAAAA";
    private static final String UPDATED_THONG_BAO = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/lich-su-kies";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    @Autowired
    private ObjectMapper om;

    @Autowired
    private LichSuKyRepository lichSuKyRepository;

    @Mock
    private LichSuKyRepository lichSuKyRepositoryMock;

    @Autowired
    private LichSuKyMapper lichSuKyMapper;

    @Mock
    private LichSuKyService lichSuKyServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restLichSuKyMockMvc;

    private LichSuKy lichSuKy;

    private LichSuKy insertedLichSuKy;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static LichSuKy createEntity(EntityManager em) {
        LichSuKy lichSuKy = new LichSuKy()
            .loaiKy(DEFAULT_LOAI_KY)
            .thoiGian(DEFAULT_THOI_GIAN)
            .maBamTruoc(DEFAULT_MA_BAM_TRUOC)
            .maBamSau(DEFAULT_MA_BAM_SAU)
            .ketQua(DEFAULT_KET_QUA)
            .thongBao(DEFAULT_THONG_BAO);
        // Add required entity
        TepVanBan tepVanBan;
        if (TestUtil.findAll(em, TepVanBan.class).isEmpty()) {
            tepVanBan = TepVanBanResourceIT.createEntity(em);
            em.persist(tepVanBan);
            em.flush();
        } else {
            tepVanBan = TestUtil.findAll(em, TepVanBan.class).get(0);
        }
        lichSuKy.setTepVanBan(tepVanBan);
        // Add required entity
        NguoiDung nguoiDung;
        if (TestUtil.findAll(em, NguoiDung.class).isEmpty()) {
            nguoiDung = NguoiDungResourceIT.createEntity();
            em.persist(nguoiDung);
            em.flush();
        } else {
            nguoiDung = TestUtil.findAll(em, NguoiDung.class).get(0);
        }
        lichSuKy.setNguoiDung(nguoiDung);
        return lichSuKy;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static LichSuKy createUpdatedEntity(EntityManager em) {
        LichSuKy updatedLichSuKy = new LichSuKy()
            .loaiKy(UPDATED_LOAI_KY)
            .thoiGian(UPDATED_THOI_GIAN)
            .maBamTruoc(UPDATED_MA_BAM_TRUOC)
            .maBamSau(UPDATED_MA_BAM_SAU)
            .ketQua(UPDATED_KET_QUA)
            .thongBao(UPDATED_THONG_BAO);
        // Add required entity
        TepVanBan tepVanBan;
        if (TestUtil.findAll(em, TepVanBan.class).isEmpty()) {
            tepVanBan = TepVanBanResourceIT.createUpdatedEntity(em);
            em.persist(tepVanBan);
            em.flush();
        } else {
            tepVanBan = TestUtil.findAll(em, TepVanBan.class).get(0);
        }
        updatedLichSuKy.setTepVanBan(tepVanBan);
        // Add required entity
        NguoiDung nguoiDung;
        if (TestUtil.findAll(em, NguoiDung.class).isEmpty()) {
            nguoiDung = NguoiDungResourceIT.createUpdatedEntity();
            em.persist(nguoiDung);
            em.flush();
        } else {
            nguoiDung = TestUtil.findAll(em, NguoiDung.class).get(0);
        }
        updatedLichSuKy.setNguoiDung(nguoiDung);
        return updatedLichSuKy;
    }

    @BeforeEach
    void initTest() {
        lichSuKy = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedLichSuKy != null) {
            lichSuKyRepository.delete(insertedLichSuKy);
            insertedLichSuKy = null;
        }
    }

    @Test
    @Transactional
    void createLichSuKy() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the LichSuKy
        LichSuKyDTO lichSuKyDTO = lichSuKyMapper.toDto(lichSuKy);
        var returnedLichSuKyDTO = om.readValue(
            restLichSuKyMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(lichSuKyDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            LichSuKyDTO.class
        );

        // Validate the LichSuKy in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedLichSuKy = lichSuKyMapper.toEntity(returnedLichSuKyDTO);
        assertLichSuKyUpdatableFieldsEquals(returnedLichSuKy, getPersistedLichSuKy(returnedLichSuKy));

        insertedLichSuKy = returnedLichSuKy;
    }

    @Test
    @Transactional
    void createLichSuKyWithExistingId() throws Exception {
        // Create the LichSuKy with an existing ID
        lichSuKy.setId(1L);
        LichSuKyDTO lichSuKyDTO = lichSuKyMapper.toDto(lichSuKy);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restLichSuKyMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(lichSuKyDTO)))
            .andExpect(status().isBadRequest());

        // Validate the LichSuKy in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkThoiGianIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        lichSuKy.setThoiGian(null);

        // Create the LichSuKy, which fails.
        LichSuKyDTO lichSuKyDTO = lichSuKyMapper.toDto(lichSuKy);

        restLichSuKyMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(lichSuKyDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkKetQuaIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        lichSuKy.setKetQua(null);

        // Create the LichSuKy, which fails.
        LichSuKyDTO lichSuKyDTO = lichSuKyMapper.toDto(lichSuKy);

        restLichSuKyMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(lichSuKyDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllLichSuKies() throws Exception {
        // Initialize the database
        insertedLichSuKy = lichSuKyRepository.saveAndFlush(lichSuKy);

        // Get all the lichSuKyList
        restLichSuKyMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(lichSuKy.getId().intValue())))
            .andExpect(jsonPath("$.[*].loaiKy").value(hasItem(DEFAULT_LOAI_KY.toString())))
            .andExpect(jsonPath("$.[*].thoiGian").value(hasItem(DEFAULT_THOI_GIAN.toString())))
            .andExpect(jsonPath("$.[*].maBamTruoc").value(hasItem(DEFAULT_MA_BAM_TRUOC)))
            .andExpect(jsonPath("$.[*].maBamSau").value(hasItem(DEFAULT_MA_BAM_SAU)))
            .andExpect(jsonPath("$.[*].ketQua").value(hasItem(DEFAULT_KET_QUA.toString())))
            .andExpect(jsonPath("$.[*].thongBao").value(hasItem(DEFAULT_THONG_BAO)));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllLichSuKiesWithEagerRelationshipsIsEnabled() throws Exception {
        when(lichSuKyServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restLichSuKyMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(lichSuKyServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllLichSuKiesWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(lichSuKyServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restLichSuKyMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(lichSuKyRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getLichSuKy() throws Exception {
        // Initialize the database
        insertedLichSuKy = lichSuKyRepository.saveAndFlush(lichSuKy);

        // Get the lichSuKy
        restLichSuKyMockMvc
            .perform(get(ENTITY_API_URL_ID, lichSuKy.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(lichSuKy.getId().intValue()))
            .andExpect(jsonPath("$.loaiKy").value(DEFAULT_LOAI_KY.toString()))
            .andExpect(jsonPath("$.thoiGian").value(DEFAULT_THOI_GIAN.toString()))
            .andExpect(jsonPath("$.maBamTruoc").value(DEFAULT_MA_BAM_TRUOC))
            .andExpect(jsonPath("$.maBamSau").value(DEFAULT_MA_BAM_SAU))
            .andExpect(jsonPath("$.ketQua").value(DEFAULT_KET_QUA.toString()))
            .andExpect(jsonPath("$.thongBao").value(DEFAULT_THONG_BAO));
    }

    @Test
    @Transactional
    void getLichSuKiesByIdFiltering() throws Exception {
        // Initialize the database
        insertedLichSuKy = lichSuKyRepository.saveAndFlush(lichSuKy);

        Long id = lichSuKy.getId();

        defaultLichSuKyFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultLichSuKyFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultLichSuKyFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllLichSuKiesByLoaiKyIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedLichSuKy = lichSuKyRepository.saveAndFlush(lichSuKy);

        // Get all the lichSuKyList where loaiKy equals to
        defaultLichSuKyFiltering("loaiKy.equals=" + DEFAULT_LOAI_KY, "loaiKy.equals=" + UPDATED_LOAI_KY);
    }

    @Test
    @Transactional
    void getAllLichSuKiesByLoaiKyIsInShouldWork() throws Exception {
        // Initialize the database
        insertedLichSuKy = lichSuKyRepository.saveAndFlush(lichSuKy);

        // Get all the lichSuKyList where loaiKy in
        defaultLichSuKyFiltering("loaiKy.in=" + DEFAULT_LOAI_KY + "," + UPDATED_LOAI_KY, "loaiKy.in=" + UPDATED_LOAI_KY);
    }

    @Test
    @Transactional
    void getAllLichSuKiesByLoaiKyIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedLichSuKy = lichSuKyRepository.saveAndFlush(lichSuKy);

        // Get all the lichSuKyList where loaiKy is not null
        defaultLichSuKyFiltering("loaiKy.specified=true", "loaiKy.specified=false");
    }

    @Test
    @Transactional
    void getAllLichSuKiesByThoiGianIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedLichSuKy = lichSuKyRepository.saveAndFlush(lichSuKy);

        // Get all the lichSuKyList where thoiGian equals to
        defaultLichSuKyFiltering("thoiGian.equals=" + DEFAULT_THOI_GIAN, "thoiGian.equals=" + UPDATED_THOI_GIAN);
    }

    @Test
    @Transactional
    void getAllLichSuKiesByThoiGianIsInShouldWork() throws Exception {
        // Initialize the database
        insertedLichSuKy = lichSuKyRepository.saveAndFlush(lichSuKy);

        // Get all the lichSuKyList where thoiGian in
        defaultLichSuKyFiltering("thoiGian.in=" + DEFAULT_THOI_GIAN + "," + UPDATED_THOI_GIAN, "thoiGian.in=" + UPDATED_THOI_GIAN);
    }

    @Test
    @Transactional
    void getAllLichSuKiesByThoiGianIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedLichSuKy = lichSuKyRepository.saveAndFlush(lichSuKy);

        // Get all the lichSuKyList where thoiGian is not null
        defaultLichSuKyFiltering("thoiGian.specified=true", "thoiGian.specified=false");
    }

    @Test
    @Transactional
    void getAllLichSuKiesByMaBamTruocIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedLichSuKy = lichSuKyRepository.saveAndFlush(lichSuKy);

        // Get all the lichSuKyList where maBamTruoc equals to
        defaultLichSuKyFiltering("maBamTruoc.equals=" + DEFAULT_MA_BAM_TRUOC, "maBamTruoc.equals=" + UPDATED_MA_BAM_TRUOC);
    }

    @Test
    @Transactional
    void getAllLichSuKiesByMaBamTruocIsInShouldWork() throws Exception {
        // Initialize the database
        insertedLichSuKy = lichSuKyRepository.saveAndFlush(lichSuKy);

        // Get all the lichSuKyList where maBamTruoc in
        defaultLichSuKyFiltering(
            "maBamTruoc.in=" + DEFAULT_MA_BAM_TRUOC + "," + UPDATED_MA_BAM_TRUOC,
            "maBamTruoc.in=" + UPDATED_MA_BAM_TRUOC
        );
    }

    @Test
    @Transactional
    void getAllLichSuKiesByMaBamTruocIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedLichSuKy = lichSuKyRepository.saveAndFlush(lichSuKy);

        // Get all the lichSuKyList where maBamTruoc is not null
        defaultLichSuKyFiltering("maBamTruoc.specified=true", "maBamTruoc.specified=false");
    }

    @Test
    @Transactional
    void getAllLichSuKiesByMaBamTruocContainsSomething() throws Exception {
        // Initialize the database
        insertedLichSuKy = lichSuKyRepository.saveAndFlush(lichSuKy);

        // Get all the lichSuKyList where maBamTruoc contains
        defaultLichSuKyFiltering("maBamTruoc.contains=" + DEFAULT_MA_BAM_TRUOC, "maBamTruoc.contains=" + UPDATED_MA_BAM_TRUOC);
    }

    @Test
    @Transactional
    void getAllLichSuKiesByMaBamTruocNotContainsSomething() throws Exception {
        // Initialize the database
        insertedLichSuKy = lichSuKyRepository.saveAndFlush(lichSuKy);

        // Get all the lichSuKyList where maBamTruoc does not contain
        defaultLichSuKyFiltering("maBamTruoc.doesNotContain=" + UPDATED_MA_BAM_TRUOC, "maBamTruoc.doesNotContain=" + DEFAULT_MA_BAM_TRUOC);
    }

    @Test
    @Transactional
    void getAllLichSuKiesByMaBamSauIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedLichSuKy = lichSuKyRepository.saveAndFlush(lichSuKy);

        // Get all the lichSuKyList where maBamSau equals to
        defaultLichSuKyFiltering("maBamSau.equals=" + DEFAULT_MA_BAM_SAU, "maBamSau.equals=" + UPDATED_MA_BAM_SAU);
    }

    @Test
    @Transactional
    void getAllLichSuKiesByMaBamSauIsInShouldWork() throws Exception {
        // Initialize the database
        insertedLichSuKy = lichSuKyRepository.saveAndFlush(lichSuKy);

        // Get all the lichSuKyList where maBamSau in
        defaultLichSuKyFiltering("maBamSau.in=" + DEFAULT_MA_BAM_SAU + "," + UPDATED_MA_BAM_SAU, "maBamSau.in=" + UPDATED_MA_BAM_SAU);
    }

    @Test
    @Transactional
    void getAllLichSuKiesByMaBamSauIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedLichSuKy = lichSuKyRepository.saveAndFlush(lichSuKy);

        // Get all the lichSuKyList where maBamSau is not null
        defaultLichSuKyFiltering("maBamSau.specified=true", "maBamSau.specified=false");
    }

    @Test
    @Transactional
    void getAllLichSuKiesByMaBamSauContainsSomething() throws Exception {
        // Initialize the database
        insertedLichSuKy = lichSuKyRepository.saveAndFlush(lichSuKy);

        // Get all the lichSuKyList where maBamSau contains
        defaultLichSuKyFiltering("maBamSau.contains=" + DEFAULT_MA_BAM_SAU, "maBamSau.contains=" + UPDATED_MA_BAM_SAU);
    }

    @Test
    @Transactional
    void getAllLichSuKiesByMaBamSauNotContainsSomething() throws Exception {
        // Initialize the database
        insertedLichSuKy = lichSuKyRepository.saveAndFlush(lichSuKy);

        // Get all the lichSuKyList where maBamSau does not contain
        defaultLichSuKyFiltering("maBamSau.doesNotContain=" + UPDATED_MA_BAM_SAU, "maBamSau.doesNotContain=" + DEFAULT_MA_BAM_SAU);
    }

    @Test
    @Transactional
    void getAllLichSuKiesByKetQuaIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedLichSuKy = lichSuKyRepository.saveAndFlush(lichSuKy);

        // Get all the lichSuKyList where ketQua equals to
        defaultLichSuKyFiltering("ketQua.equals=" + DEFAULT_KET_QUA, "ketQua.equals=" + UPDATED_KET_QUA);
    }

    @Test
    @Transactional
    void getAllLichSuKiesByKetQuaIsInShouldWork() throws Exception {
        // Initialize the database
        insertedLichSuKy = lichSuKyRepository.saveAndFlush(lichSuKy);

        // Get all the lichSuKyList where ketQua in
        defaultLichSuKyFiltering("ketQua.in=" + DEFAULT_KET_QUA + "," + UPDATED_KET_QUA, "ketQua.in=" + UPDATED_KET_QUA);
    }

    @Test
    @Transactional
    void getAllLichSuKiesByKetQuaIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedLichSuKy = lichSuKyRepository.saveAndFlush(lichSuKy);

        // Get all the lichSuKyList where ketQua is not null
        defaultLichSuKyFiltering("ketQua.specified=true", "ketQua.specified=false");
    }

    @Test
    @Transactional
    void getAllLichSuKiesByThongBaoIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedLichSuKy = lichSuKyRepository.saveAndFlush(lichSuKy);

        // Get all the lichSuKyList where thongBao equals to
        defaultLichSuKyFiltering("thongBao.equals=" + DEFAULT_THONG_BAO, "thongBao.equals=" + UPDATED_THONG_BAO);
    }

    @Test
    @Transactional
    void getAllLichSuKiesByThongBaoIsInShouldWork() throws Exception {
        // Initialize the database
        insertedLichSuKy = lichSuKyRepository.saveAndFlush(lichSuKy);

        // Get all the lichSuKyList where thongBao in
        defaultLichSuKyFiltering("thongBao.in=" + DEFAULT_THONG_BAO + "," + UPDATED_THONG_BAO, "thongBao.in=" + UPDATED_THONG_BAO);
    }

    @Test
    @Transactional
    void getAllLichSuKiesByThongBaoIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedLichSuKy = lichSuKyRepository.saveAndFlush(lichSuKy);

        // Get all the lichSuKyList where thongBao is not null
        defaultLichSuKyFiltering("thongBao.specified=true", "thongBao.specified=false");
    }

    @Test
    @Transactional
    void getAllLichSuKiesByThongBaoContainsSomething() throws Exception {
        // Initialize the database
        insertedLichSuKy = lichSuKyRepository.saveAndFlush(lichSuKy);

        // Get all the lichSuKyList where thongBao contains
        defaultLichSuKyFiltering("thongBao.contains=" + DEFAULT_THONG_BAO, "thongBao.contains=" + UPDATED_THONG_BAO);
    }

    @Test
    @Transactional
    void getAllLichSuKiesByThongBaoNotContainsSomething() throws Exception {
        // Initialize the database
        insertedLichSuKy = lichSuKyRepository.saveAndFlush(lichSuKy);

        // Get all the lichSuKyList where thongBao does not contain
        defaultLichSuKyFiltering("thongBao.doesNotContain=" + UPDATED_THONG_BAO, "thongBao.doesNotContain=" + DEFAULT_THONG_BAO);
    }

    @Test
    @Transactional
    void getAllLichSuKiesByTepVanBanIsEqualToSomething() throws Exception {
        TepVanBan tepVanBan;
        if (TestUtil.findAll(em, TepVanBan.class).isEmpty()) {
            lichSuKyRepository.saveAndFlush(lichSuKy);
            tepVanBan = TepVanBanResourceIT.createEntity(em);
        } else {
            tepVanBan = TestUtil.findAll(em, TepVanBan.class).get(0);
        }
        em.persist(tepVanBan);
        em.flush();
        lichSuKy.setTepVanBan(tepVanBan);
        lichSuKyRepository.saveAndFlush(lichSuKy);
        Long tepVanBanId = tepVanBan.getId();
        // Get all the lichSuKyList where tepVanBan equals to tepVanBanId
        defaultLichSuKyShouldBeFound("tepVanBanId.equals=" + tepVanBanId);

        // Get all the lichSuKyList where tepVanBan equals to (tepVanBanId + 1)
        defaultLichSuKyShouldNotBeFound("tepVanBanId.equals=" + (tepVanBanId + 1));
    }

    @Test
    @Transactional
    void getAllLichSuKiesByNguoiDungIsEqualToSomething() throws Exception {
        NguoiDung nguoiDung;
        if (TestUtil.findAll(em, NguoiDung.class).isEmpty()) {
            lichSuKyRepository.saveAndFlush(lichSuKy);
            nguoiDung = NguoiDungResourceIT.createEntity();
        } else {
            nguoiDung = TestUtil.findAll(em, NguoiDung.class).get(0);
        }
        em.persist(nguoiDung);
        em.flush();
        lichSuKy.setNguoiDung(nguoiDung);
        lichSuKyRepository.saveAndFlush(lichSuKy);
        Long nguoiDungId = nguoiDung.getId();
        // Get all the lichSuKyList where nguoiDung equals to nguoiDungId
        defaultLichSuKyShouldBeFound("nguoiDungId.equals=" + nguoiDungId);

        // Get all the lichSuKyList where nguoiDung equals to (nguoiDungId + 1)
        defaultLichSuKyShouldNotBeFound("nguoiDungId.equals=" + (nguoiDungId + 1));
    }

    @Test
    @Transactional
    void getAllLichSuKiesByChungThuSoIsEqualToSomething() throws Exception {
        ChungThuSo chungThuSo;
        if (TestUtil.findAll(em, ChungThuSo.class).isEmpty()) {
            lichSuKyRepository.saveAndFlush(lichSuKy);
            chungThuSo = ChungThuSoResourceIT.createEntity(em);
        } else {
            chungThuSo = TestUtil.findAll(em, ChungThuSo.class).get(0);
        }
        em.persist(chungThuSo);
        em.flush();
        lichSuKy.setChungThuSo(chungThuSo);
        lichSuKyRepository.saveAndFlush(lichSuKy);
        Long chungThuSoId = chungThuSo.getId();
        // Get all the lichSuKyList where chungThuSo equals to chungThuSoId
        defaultLichSuKyShouldBeFound("chungThuSoId.equals=" + chungThuSoId);

        // Get all the lichSuKyList where chungThuSo equals to (chungThuSoId + 1)
        defaultLichSuKyShouldNotBeFound("chungThuSoId.equals=" + (chungThuSoId + 1));
    }

    private void defaultLichSuKyFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultLichSuKyShouldBeFound(shouldBeFound);
        defaultLichSuKyShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultLichSuKyShouldBeFound(String filter) throws Exception {
        restLichSuKyMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(lichSuKy.getId().intValue())))
            .andExpect(jsonPath("$.[*].loaiKy").value(hasItem(DEFAULT_LOAI_KY.toString())))
            .andExpect(jsonPath("$.[*].thoiGian").value(hasItem(DEFAULT_THOI_GIAN.toString())))
            .andExpect(jsonPath("$.[*].maBamTruoc").value(hasItem(DEFAULT_MA_BAM_TRUOC)))
            .andExpect(jsonPath("$.[*].maBamSau").value(hasItem(DEFAULT_MA_BAM_SAU)))
            .andExpect(jsonPath("$.[*].ketQua").value(hasItem(DEFAULT_KET_QUA.toString())))
            .andExpect(jsonPath("$.[*].thongBao").value(hasItem(DEFAULT_THONG_BAO)));

        // Check, that the count call also returns 1
        restLichSuKyMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultLichSuKyShouldNotBeFound(String filter) throws Exception {
        restLichSuKyMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restLichSuKyMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingLichSuKy() throws Exception {
        // Get the lichSuKy
        restLichSuKyMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingLichSuKy() throws Exception {
        // Initialize the database
        insertedLichSuKy = lichSuKyRepository.saveAndFlush(lichSuKy);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the lichSuKy
        LichSuKy updatedLichSuKy = lichSuKyRepository.findById(lichSuKy.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedLichSuKy are not directly saved in db
        em.detach(updatedLichSuKy);
        updatedLichSuKy
            .loaiKy(UPDATED_LOAI_KY)
            .thoiGian(UPDATED_THOI_GIAN)
            .maBamTruoc(UPDATED_MA_BAM_TRUOC)
            .maBamSau(UPDATED_MA_BAM_SAU)
            .ketQua(UPDATED_KET_QUA)
            .thongBao(UPDATED_THONG_BAO);
        LichSuKyDTO lichSuKyDTO = lichSuKyMapper.toDto(updatedLichSuKy);

        restLichSuKyMockMvc
            .perform(
                put(ENTITY_API_URL_ID, lichSuKyDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(lichSuKyDTO))
            )
            .andExpect(status().isOk());

        // Validate the LichSuKy in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedLichSuKyToMatchAllProperties(updatedLichSuKy);
    }

    @Test
    @Transactional
    void putNonExistingLichSuKy() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        lichSuKy.setId(longCount.incrementAndGet());

        // Create the LichSuKy
        LichSuKyDTO lichSuKyDTO = lichSuKyMapper.toDto(lichSuKy);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restLichSuKyMockMvc
            .perform(
                put(ENTITY_API_URL_ID, lichSuKyDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(lichSuKyDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the LichSuKy in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchLichSuKy() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        lichSuKy.setId(longCount.incrementAndGet());

        // Create the LichSuKy
        LichSuKyDTO lichSuKyDTO = lichSuKyMapper.toDto(lichSuKy);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restLichSuKyMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(lichSuKyDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the LichSuKy in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamLichSuKy() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        lichSuKy.setId(longCount.incrementAndGet());

        // Create the LichSuKy
        LichSuKyDTO lichSuKyDTO = lichSuKyMapper.toDto(lichSuKy);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restLichSuKyMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(lichSuKyDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the LichSuKy in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateLichSuKyWithPatch() throws Exception {
        // Initialize the database
        insertedLichSuKy = lichSuKyRepository.saveAndFlush(lichSuKy);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the lichSuKy using partial update
        LichSuKy partialUpdatedLichSuKy = new LichSuKy();
        partialUpdatedLichSuKy.setId(lichSuKy.getId());

        partialUpdatedLichSuKy.loaiKy(UPDATED_LOAI_KY).thoiGian(UPDATED_THOI_GIAN).maBamSau(UPDATED_MA_BAM_SAU).thongBao(UPDATED_THONG_BAO);

        restLichSuKyMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedLichSuKy.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedLichSuKy))
            )
            .andExpect(status().isOk());

        // Validate the LichSuKy in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertLichSuKyUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedLichSuKy, lichSuKy), getPersistedLichSuKy(lichSuKy));
    }

    @Test
    @Transactional
    void fullUpdateLichSuKyWithPatch() throws Exception {
        // Initialize the database
        insertedLichSuKy = lichSuKyRepository.saveAndFlush(lichSuKy);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the lichSuKy using partial update
        LichSuKy partialUpdatedLichSuKy = new LichSuKy();
        partialUpdatedLichSuKy.setId(lichSuKy.getId());

        partialUpdatedLichSuKy
            .loaiKy(UPDATED_LOAI_KY)
            .thoiGian(UPDATED_THOI_GIAN)
            .maBamTruoc(UPDATED_MA_BAM_TRUOC)
            .maBamSau(UPDATED_MA_BAM_SAU)
            .ketQua(UPDATED_KET_QUA)
            .thongBao(UPDATED_THONG_BAO);

        restLichSuKyMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedLichSuKy.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedLichSuKy))
            )
            .andExpect(status().isOk());

        // Validate the LichSuKy in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertLichSuKyUpdatableFieldsEquals(partialUpdatedLichSuKy, getPersistedLichSuKy(partialUpdatedLichSuKy));
    }

    @Test
    @Transactional
    void patchNonExistingLichSuKy() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        lichSuKy.setId(longCount.incrementAndGet());

        // Create the LichSuKy
        LichSuKyDTO lichSuKyDTO = lichSuKyMapper.toDto(lichSuKy);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restLichSuKyMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, lichSuKyDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(lichSuKyDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the LichSuKy in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchLichSuKy() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        lichSuKy.setId(longCount.incrementAndGet());

        // Create the LichSuKy
        LichSuKyDTO lichSuKyDTO = lichSuKyMapper.toDto(lichSuKy);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restLichSuKyMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(lichSuKyDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the LichSuKy in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamLichSuKy() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        lichSuKy.setId(longCount.incrementAndGet());

        // Create the LichSuKy
        LichSuKyDTO lichSuKyDTO = lichSuKyMapper.toDto(lichSuKy);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restLichSuKyMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(lichSuKyDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the LichSuKy in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteLichSuKy() throws Exception {
        // Initialize the database
        insertedLichSuKy = lichSuKyRepository.saveAndFlush(lichSuKy);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the lichSuKy
        restLichSuKyMockMvc
            .perform(delete(ENTITY_API_URL_ID, lichSuKy.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return lichSuKyRepository.count();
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

    protected LichSuKy getPersistedLichSuKy(LichSuKy lichSuKy) {
        return lichSuKyRepository.findById(lichSuKy.getId()).orElseThrow();
    }

    protected void assertPersistedLichSuKyToMatchAllProperties(LichSuKy expectedLichSuKy) {
        assertLichSuKyAllPropertiesEquals(expectedLichSuKy, getPersistedLichSuKy(expectedLichSuKy));
    }

    protected void assertPersistedLichSuKyToMatchUpdatableProperties(LichSuKy expectedLichSuKy) {
        assertLichSuKyAllUpdatablePropertiesEquals(expectedLichSuKy, getPersistedLichSuKy(expectedLichSuKy));
    }
}
