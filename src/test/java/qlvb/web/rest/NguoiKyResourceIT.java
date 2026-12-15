package qlvb.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static qlvb.domain.NguoiKyAsserts.*;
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
import qlvb.domain.NguoiDung;
import qlvb.domain.NguoiKy;
import qlvb.domain.TepVanBan;
import qlvb.domain.enumeration.LoaiKy;
import qlvb.repository.NguoiKyRepository;
import qlvb.service.NguoiKyService;
import qlvb.service.dto.NguoiKyDTO;
import qlvb.service.mapper.NguoiKyMapper;

/**
 * Integration tests for the {@link NguoiKyResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class NguoiKyResourceIT {

    private static final LoaiKy DEFAULT_LOAI_KY = LoaiKy.KY_NHAY;
    private static final LoaiKy UPDATED_LOAI_KY = LoaiKy.KY_CHINH;

    private static final Integer DEFAULT_THU_TU = 1;
    private static final Integer UPDATED_THU_TU = 2;
    private static final Integer SMALLER_THU_TU = 1 - 1;

    private static final Boolean DEFAULT_DA_KY = false;
    private static final Boolean UPDATED_DA_KY = true;

    private static final Instant DEFAULT_THOI_GIAN_THIET_LAP = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_THOI_GIAN_THIET_LAP = Instant.ofEpochMilli(1703369096388L);

    private static final Instant DEFAULT_THOI_GIAN_KY = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_THOI_GIAN_KY = Instant.ofEpochMilli(1703369096388L);

    private static final String ENTITY_API_URL = "/api/nguoi-kies";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    @Autowired
    private ObjectMapper om;

    @Autowired
    private NguoiKyRepository nguoiKyRepository;

    @Mock
    private NguoiKyRepository nguoiKyRepositoryMock;

    @Autowired
    private NguoiKyMapper nguoiKyMapper;

    @Mock
    private NguoiKyService nguoiKyServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restNguoiKyMockMvc;

    private NguoiKy nguoiKy;

    private NguoiKy insertedNguoiKy;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static NguoiKy createEntity(EntityManager em) {
        NguoiKy nguoiKy = new NguoiKy()
            .loaiKy(DEFAULT_LOAI_KY)
            .thuTu(DEFAULT_THU_TU)
            .daKy(DEFAULT_DA_KY)
            .thoiGianThietLap(DEFAULT_THOI_GIAN_THIET_LAP)
            .thoiGianKy(DEFAULT_THOI_GIAN_KY);
        // Add required entity
        TepVanBan tepVanBan;
        if (TestUtil.findAll(em, TepVanBan.class).isEmpty()) {
            tepVanBan = TepVanBanResourceIT.createEntity(em);
            em.persist(tepVanBan);
            em.flush();
        } else {
            tepVanBan = TestUtil.findAll(em, TepVanBan.class).get(0);
        }
        nguoiKy.setTepVanBan(tepVanBan);
        // Add required entity
        NguoiDung nguoiDung;
        if (TestUtil.findAll(em, NguoiDung.class).isEmpty()) {
            nguoiDung = NguoiDungResourceIT.createEntity();
            em.persist(nguoiDung);
            em.flush();
        } else {
            nguoiDung = TestUtil.findAll(em, NguoiDung.class).get(0);
        }
        nguoiKy.setNguoiDung(nguoiDung);
        return nguoiKy;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static NguoiKy createUpdatedEntity(EntityManager em) {
        NguoiKy updatedNguoiKy = new NguoiKy()
            .loaiKy(UPDATED_LOAI_KY)
            .thuTu(UPDATED_THU_TU)
            .daKy(UPDATED_DA_KY)
            .thoiGianThietLap(UPDATED_THOI_GIAN_THIET_LAP)
            .thoiGianKy(UPDATED_THOI_GIAN_KY);
        // Add required entity
        TepVanBan tepVanBan;
        if (TestUtil.findAll(em, TepVanBan.class).isEmpty()) {
            tepVanBan = TepVanBanResourceIT.createUpdatedEntity(em);
            em.persist(tepVanBan);
            em.flush();
        } else {
            tepVanBan = TestUtil.findAll(em, TepVanBan.class).get(0);
        }
        updatedNguoiKy.setTepVanBan(tepVanBan);
        // Add required entity
        NguoiDung nguoiDung;
        if (TestUtil.findAll(em, NguoiDung.class).isEmpty()) {
            nguoiDung = NguoiDungResourceIT.createUpdatedEntity();
            em.persist(nguoiDung);
            em.flush();
        } else {
            nguoiDung = TestUtil.findAll(em, NguoiDung.class).get(0);
        }
        updatedNguoiKy.setNguoiDung(nguoiDung);
        return updatedNguoiKy;
    }

    @BeforeEach
    void initTest() {
        nguoiKy = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedNguoiKy != null) {
            nguoiKyRepository.delete(insertedNguoiKy);
            insertedNguoiKy = null;
        }
    }

    @Test
    @Transactional
    void createNguoiKy() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the NguoiKy
        NguoiKyDTO nguoiKyDTO = nguoiKyMapper.toDto(nguoiKy);
        var returnedNguoiKyDTO = om.readValue(
            restNguoiKyMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(nguoiKyDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            NguoiKyDTO.class
        );

        // Validate the NguoiKy in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedNguoiKy = nguoiKyMapper.toEntity(returnedNguoiKyDTO);
        assertNguoiKyUpdatableFieldsEquals(returnedNguoiKy, getPersistedNguoiKy(returnedNguoiKy));

        insertedNguoiKy = returnedNguoiKy;
    }

    @Test
    @Transactional
    void createNguoiKyWithExistingId() throws Exception {
        // Create the NguoiKy with an existing ID
        nguoiKy.setId(1L);
        NguoiKyDTO nguoiKyDTO = nguoiKyMapper.toDto(nguoiKy);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restNguoiKyMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(nguoiKyDTO)))
            .andExpect(status().isBadRequest());

        // Validate the NguoiKy in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkLoaiKyIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        nguoiKy.setLoaiKy(null);

        // Create the NguoiKy, which fails.
        NguoiKyDTO nguoiKyDTO = nguoiKyMapper.toDto(nguoiKy);

        restNguoiKyMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(nguoiKyDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkThuTuIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        nguoiKy.setThuTu(null);

        // Create the NguoiKy, which fails.
        NguoiKyDTO nguoiKyDTO = nguoiKyMapper.toDto(nguoiKy);

        restNguoiKyMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(nguoiKyDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkDaKyIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        nguoiKy.setDaKy(null);

        // Create the NguoiKy, which fails.
        NguoiKyDTO nguoiKyDTO = nguoiKyMapper.toDto(nguoiKy);

        restNguoiKyMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(nguoiKyDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllNguoiKies() throws Exception {
        // Initialize the database
        insertedNguoiKy = nguoiKyRepository.saveAndFlush(nguoiKy);

        // Get all the nguoiKyList
        restNguoiKyMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(nguoiKy.getId().intValue())))
            .andExpect(jsonPath("$.[*].loaiKy").value(hasItem(DEFAULT_LOAI_KY.toString())))
            .andExpect(jsonPath("$.[*].thuTu").value(hasItem(DEFAULT_THU_TU)))
            .andExpect(jsonPath("$.[*].daKy").value(hasItem(DEFAULT_DA_KY)))
            .andExpect(jsonPath("$.[*].thoiGianThietLap").value(hasItem(DEFAULT_THOI_GIAN_THIET_LAP.toString())))
            .andExpect(jsonPath("$.[*].thoiGianKy").value(hasItem(DEFAULT_THOI_GIAN_KY.toString())));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllNguoiKiesWithEagerRelationshipsIsEnabled() throws Exception {
        when(nguoiKyServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restNguoiKyMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(nguoiKyServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllNguoiKiesWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(nguoiKyServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restNguoiKyMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(nguoiKyRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getNguoiKy() throws Exception {
        // Initialize the database
        insertedNguoiKy = nguoiKyRepository.saveAndFlush(nguoiKy);

        // Get the nguoiKy
        restNguoiKyMockMvc
            .perform(get(ENTITY_API_URL_ID, nguoiKy.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(nguoiKy.getId().intValue()))
            .andExpect(jsonPath("$.loaiKy").value(DEFAULT_LOAI_KY.toString()))
            .andExpect(jsonPath("$.thuTu").value(DEFAULT_THU_TU))
            .andExpect(jsonPath("$.daKy").value(DEFAULT_DA_KY))
            .andExpect(jsonPath("$.thoiGianThietLap").value(DEFAULT_THOI_GIAN_THIET_LAP.toString()))
            .andExpect(jsonPath("$.thoiGianKy").value(DEFAULT_THOI_GIAN_KY.toString()));
    }

    @Test
    @Transactional
    void getNguoiKiesByIdFiltering() throws Exception {
        // Initialize the database
        insertedNguoiKy = nguoiKyRepository.saveAndFlush(nguoiKy);

        Long id = nguoiKy.getId();

        defaultNguoiKyFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultNguoiKyFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultNguoiKyFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllNguoiKiesByLoaiKyIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedNguoiKy = nguoiKyRepository.saveAndFlush(nguoiKy);

        // Get all the nguoiKyList where loaiKy equals to
        defaultNguoiKyFiltering("loaiKy.equals=" + DEFAULT_LOAI_KY, "loaiKy.equals=" + UPDATED_LOAI_KY);
    }

    @Test
    @Transactional
    void getAllNguoiKiesByLoaiKyIsInShouldWork() throws Exception {
        // Initialize the database
        insertedNguoiKy = nguoiKyRepository.saveAndFlush(nguoiKy);

        // Get all the nguoiKyList where loaiKy in
        defaultNguoiKyFiltering("loaiKy.in=" + DEFAULT_LOAI_KY + "," + UPDATED_LOAI_KY, "loaiKy.in=" + UPDATED_LOAI_KY);
    }

    @Test
    @Transactional
    void getAllNguoiKiesByLoaiKyIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedNguoiKy = nguoiKyRepository.saveAndFlush(nguoiKy);

        // Get all the nguoiKyList where loaiKy is not null
        defaultNguoiKyFiltering("loaiKy.specified=true", "loaiKy.specified=false");
    }

    @Test
    @Transactional
    void getAllNguoiKiesByThuTuIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedNguoiKy = nguoiKyRepository.saveAndFlush(nguoiKy);

        // Get all the nguoiKyList where thuTu equals to
        defaultNguoiKyFiltering("thuTu.equals=" + DEFAULT_THU_TU, "thuTu.equals=" + UPDATED_THU_TU);
    }

    @Test
    @Transactional
    void getAllNguoiKiesByThuTuIsInShouldWork() throws Exception {
        // Initialize the database
        insertedNguoiKy = nguoiKyRepository.saveAndFlush(nguoiKy);

        // Get all the nguoiKyList where thuTu in
        defaultNguoiKyFiltering("thuTu.in=" + DEFAULT_THU_TU + "," + UPDATED_THU_TU, "thuTu.in=" + UPDATED_THU_TU);
    }

    @Test
    @Transactional
    void getAllNguoiKiesByThuTuIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedNguoiKy = nguoiKyRepository.saveAndFlush(nguoiKy);

        // Get all the nguoiKyList where thuTu is not null
        defaultNguoiKyFiltering("thuTu.specified=true", "thuTu.specified=false");
    }

    @Test
    @Transactional
    void getAllNguoiKiesByThuTuIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedNguoiKy = nguoiKyRepository.saveAndFlush(nguoiKy);

        // Get all the nguoiKyList where thuTu is greater than or equal to
        defaultNguoiKyFiltering("thuTu.greaterThanOrEqual=" + DEFAULT_THU_TU, "thuTu.greaterThanOrEqual=" + UPDATED_THU_TU);
    }

    @Test
    @Transactional
    void getAllNguoiKiesByThuTuIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedNguoiKy = nguoiKyRepository.saveAndFlush(nguoiKy);

        // Get all the nguoiKyList where thuTu is less than or equal to
        defaultNguoiKyFiltering("thuTu.lessThanOrEqual=" + DEFAULT_THU_TU, "thuTu.lessThanOrEqual=" + SMALLER_THU_TU);
    }

    @Test
    @Transactional
    void getAllNguoiKiesByThuTuIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedNguoiKy = nguoiKyRepository.saveAndFlush(nguoiKy);

        // Get all the nguoiKyList where thuTu is less than
        defaultNguoiKyFiltering("thuTu.lessThan=" + UPDATED_THU_TU, "thuTu.lessThan=" + DEFAULT_THU_TU);
    }

    @Test
    @Transactional
    void getAllNguoiKiesByThuTuIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedNguoiKy = nguoiKyRepository.saveAndFlush(nguoiKy);

        // Get all the nguoiKyList where thuTu is greater than
        defaultNguoiKyFiltering("thuTu.greaterThan=" + SMALLER_THU_TU, "thuTu.greaterThan=" + DEFAULT_THU_TU);
    }

    @Test
    @Transactional
    void getAllNguoiKiesByDaKyIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedNguoiKy = nguoiKyRepository.saveAndFlush(nguoiKy);

        // Get all the nguoiKyList where daKy equals to
        defaultNguoiKyFiltering("daKy.equals=" + DEFAULT_DA_KY, "daKy.equals=" + UPDATED_DA_KY);
    }

    @Test
    @Transactional
    void getAllNguoiKiesByDaKyIsInShouldWork() throws Exception {
        // Initialize the database
        insertedNguoiKy = nguoiKyRepository.saveAndFlush(nguoiKy);

        // Get all the nguoiKyList where daKy in
        defaultNguoiKyFiltering("daKy.in=" + DEFAULT_DA_KY + "," + UPDATED_DA_KY, "daKy.in=" + UPDATED_DA_KY);
    }

    @Test
    @Transactional
    void getAllNguoiKiesByDaKyIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedNguoiKy = nguoiKyRepository.saveAndFlush(nguoiKy);

        // Get all the nguoiKyList where daKy is not null
        defaultNguoiKyFiltering("daKy.specified=true", "daKy.specified=false");
    }

    @Test
    @Transactional
    void getAllNguoiKiesByThoiGianThietLapIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedNguoiKy = nguoiKyRepository.saveAndFlush(nguoiKy);

        // Get all the nguoiKyList where thoiGianThietLap equals to
        defaultNguoiKyFiltering(
            "thoiGianThietLap.equals=" + DEFAULT_THOI_GIAN_THIET_LAP,
            "thoiGianThietLap.equals=" + UPDATED_THOI_GIAN_THIET_LAP
        );
    }

    @Test
    @Transactional
    void getAllNguoiKiesByThoiGianThietLapIsInShouldWork() throws Exception {
        // Initialize the database
        insertedNguoiKy = nguoiKyRepository.saveAndFlush(nguoiKy);

        // Get all the nguoiKyList where thoiGianThietLap in
        defaultNguoiKyFiltering(
            "thoiGianThietLap.in=" + DEFAULT_THOI_GIAN_THIET_LAP + "," + UPDATED_THOI_GIAN_THIET_LAP,
            "thoiGianThietLap.in=" + UPDATED_THOI_GIAN_THIET_LAP
        );
    }

    @Test
    @Transactional
    void getAllNguoiKiesByThoiGianThietLapIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedNguoiKy = nguoiKyRepository.saveAndFlush(nguoiKy);

        // Get all the nguoiKyList where thoiGianThietLap is not null
        defaultNguoiKyFiltering("thoiGianThietLap.specified=true", "thoiGianThietLap.specified=false");
    }

    @Test
    @Transactional
    void getAllNguoiKiesByThoiGianKyIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedNguoiKy = nguoiKyRepository.saveAndFlush(nguoiKy);

        // Get all the nguoiKyList where thoiGianKy equals to
        defaultNguoiKyFiltering("thoiGianKy.equals=" + DEFAULT_THOI_GIAN_KY, "thoiGianKy.equals=" + UPDATED_THOI_GIAN_KY);
    }

    @Test
    @Transactional
    void getAllNguoiKiesByThoiGianKyIsInShouldWork() throws Exception {
        // Initialize the database
        insertedNguoiKy = nguoiKyRepository.saveAndFlush(nguoiKy);

        // Get all the nguoiKyList where thoiGianKy in
        defaultNguoiKyFiltering(
            "thoiGianKy.in=" + DEFAULT_THOI_GIAN_KY + "," + UPDATED_THOI_GIAN_KY,
            "thoiGianKy.in=" + UPDATED_THOI_GIAN_KY
        );
    }

    @Test
    @Transactional
    void getAllNguoiKiesByThoiGianKyIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedNguoiKy = nguoiKyRepository.saveAndFlush(nguoiKy);

        // Get all the nguoiKyList where thoiGianKy is not null
        defaultNguoiKyFiltering("thoiGianKy.specified=true", "thoiGianKy.specified=false");
    }

    @Test
    @Transactional
    void getAllNguoiKiesByTepVanBanIsEqualToSomething() throws Exception {
        TepVanBan tepVanBan;
        if (TestUtil.findAll(em, TepVanBan.class).isEmpty()) {
            nguoiKyRepository.saveAndFlush(nguoiKy);
            tepVanBan = TepVanBanResourceIT.createEntity(em);
        } else {
            tepVanBan = TestUtil.findAll(em, TepVanBan.class).get(0);
        }
        em.persist(tepVanBan);
        em.flush();
        nguoiKy.setTepVanBan(tepVanBan);
        nguoiKyRepository.saveAndFlush(nguoiKy);
        Long tepVanBanId = tepVanBan.getId();
        // Get all the nguoiKyList where tepVanBan equals to tepVanBanId
        defaultNguoiKyShouldBeFound("tepVanBanId.equals=" + tepVanBanId);

        // Get all the nguoiKyList where tepVanBan equals to (tepVanBanId + 1)
        defaultNguoiKyShouldNotBeFound("tepVanBanId.equals=" + (tepVanBanId + 1));
    }

    @Test
    @Transactional
    void getAllNguoiKiesByNguoiDungIsEqualToSomething() throws Exception {
        NguoiDung nguoiDung;
        if (TestUtil.findAll(em, NguoiDung.class).isEmpty()) {
            nguoiKyRepository.saveAndFlush(nguoiKy);
            nguoiDung = NguoiDungResourceIT.createEntity();
        } else {
            nguoiDung = TestUtil.findAll(em, NguoiDung.class).get(0);
        }
        em.persist(nguoiDung);
        em.flush();
        nguoiKy.setNguoiDung(nguoiDung);
        nguoiKyRepository.saveAndFlush(nguoiKy);
        Long nguoiDungId = nguoiDung.getId();
        // Get all the nguoiKyList where nguoiDung equals to nguoiDungId
        defaultNguoiKyShouldBeFound("nguoiDungId.equals=" + nguoiDungId);

        // Get all the nguoiKyList where nguoiDung equals to (nguoiDungId + 1)
        defaultNguoiKyShouldNotBeFound("nguoiDungId.equals=" + (nguoiDungId + 1));
    }

    private void defaultNguoiKyFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultNguoiKyShouldBeFound(shouldBeFound);
        defaultNguoiKyShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultNguoiKyShouldBeFound(String filter) throws Exception {
        restNguoiKyMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(nguoiKy.getId().intValue())))
            .andExpect(jsonPath("$.[*].loaiKy").value(hasItem(DEFAULT_LOAI_KY.toString())))
            .andExpect(jsonPath("$.[*].thuTu").value(hasItem(DEFAULT_THU_TU)))
            .andExpect(jsonPath("$.[*].daKy").value(hasItem(DEFAULT_DA_KY)))
            .andExpect(jsonPath("$.[*].thoiGianThietLap").value(hasItem(DEFAULT_THOI_GIAN_THIET_LAP.toString())))
            .andExpect(jsonPath("$.[*].thoiGianKy").value(hasItem(DEFAULT_THOI_GIAN_KY.toString())));

        // Check, that the count call also returns 1
        restNguoiKyMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultNguoiKyShouldNotBeFound(String filter) throws Exception {
        restNguoiKyMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restNguoiKyMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingNguoiKy() throws Exception {
        // Get the nguoiKy
        restNguoiKyMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingNguoiKy() throws Exception {
        // Initialize the database
        insertedNguoiKy = nguoiKyRepository.saveAndFlush(nguoiKy);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the nguoiKy
        NguoiKy updatedNguoiKy = nguoiKyRepository.findById(nguoiKy.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedNguoiKy are not directly saved in db
        em.detach(updatedNguoiKy);
        updatedNguoiKy
            .loaiKy(UPDATED_LOAI_KY)
            .thuTu(UPDATED_THU_TU)
            .daKy(UPDATED_DA_KY)
            .thoiGianThietLap(UPDATED_THOI_GIAN_THIET_LAP)
            .thoiGianKy(UPDATED_THOI_GIAN_KY);
        NguoiKyDTO nguoiKyDTO = nguoiKyMapper.toDto(updatedNguoiKy);

        restNguoiKyMockMvc
            .perform(
                put(ENTITY_API_URL_ID, nguoiKyDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(nguoiKyDTO))
            )
            .andExpect(status().isOk());

        // Validate the NguoiKy in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedNguoiKyToMatchAllProperties(updatedNguoiKy);
    }

    @Test
    @Transactional
    void putNonExistingNguoiKy() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        nguoiKy.setId(longCount.incrementAndGet());

        // Create the NguoiKy
        NguoiKyDTO nguoiKyDTO = nguoiKyMapper.toDto(nguoiKy);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restNguoiKyMockMvc
            .perform(
                put(ENTITY_API_URL_ID, nguoiKyDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(nguoiKyDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the NguoiKy in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchNguoiKy() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        nguoiKy.setId(longCount.incrementAndGet());

        // Create the NguoiKy
        NguoiKyDTO nguoiKyDTO = nguoiKyMapper.toDto(nguoiKy);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restNguoiKyMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(nguoiKyDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the NguoiKy in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamNguoiKy() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        nguoiKy.setId(longCount.incrementAndGet());

        // Create the NguoiKy
        NguoiKyDTO nguoiKyDTO = nguoiKyMapper.toDto(nguoiKy);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restNguoiKyMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(nguoiKyDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the NguoiKy in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateNguoiKyWithPatch() throws Exception {
        // Initialize the database
        insertedNguoiKy = nguoiKyRepository.saveAndFlush(nguoiKy);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the nguoiKy using partial update
        NguoiKy partialUpdatedNguoiKy = new NguoiKy();
        partialUpdatedNguoiKy.setId(nguoiKy.getId());

        partialUpdatedNguoiKy.daKy(UPDATED_DA_KY);

        restNguoiKyMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedNguoiKy.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedNguoiKy))
            )
            .andExpect(status().isOk());

        // Validate the NguoiKy in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertNguoiKyUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedNguoiKy, nguoiKy), getPersistedNguoiKy(nguoiKy));
    }

    @Test
    @Transactional
    void fullUpdateNguoiKyWithPatch() throws Exception {
        // Initialize the database
        insertedNguoiKy = nguoiKyRepository.saveAndFlush(nguoiKy);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the nguoiKy using partial update
        NguoiKy partialUpdatedNguoiKy = new NguoiKy();
        partialUpdatedNguoiKy.setId(nguoiKy.getId());

        partialUpdatedNguoiKy
            .loaiKy(UPDATED_LOAI_KY)
            .thuTu(UPDATED_THU_TU)
            .daKy(UPDATED_DA_KY)
            .thoiGianThietLap(UPDATED_THOI_GIAN_THIET_LAP)
            .thoiGianKy(UPDATED_THOI_GIAN_KY);

        restNguoiKyMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedNguoiKy.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedNguoiKy))
            )
            .andExpect(status().isOk());

        // Validate the NguoiKy in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertNguoiKyUpdatableFieldsEquals(partialUpdatedNguoiKy, getPersistedNguoiKy(partialUpdatedNguoiKy));
    }

    @Test
    @Transactional
    void patchNonExistingNguoiKy() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        nguoiKy.setId(longCount.incrementAndGet());

        // Create the NguoiKy
        NguoiKyDTO nguoiKyDTO = nguoiKyMapper.toDto(nguoiKy);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restNguoiKyMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, nguoiKyDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(nguoiKyDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the NguoiKy in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchNguoiKy() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        nguoiKy.setId(longCount.incrementAndGet());

        // Create the NguoiKy
        NguoiKyDTO nguoiKyDTO = nguoiKyMapper.toDto(nguoiKy);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restNguoiKyMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(nguoiKyDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the NguoiKy in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamNguoiKy() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        nguoiKy.setId(longCount.incrementAndGet());

        // Create the NguoiKy
        NguoiKyDTO nguoiKyDTO = nguoiKyMapper.toDto(nguoiKy);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restNguoiKyMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(nguoiKyDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the NguoiKy in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteNguoiKy() throws Exception {
        // Initialize the database
        insertedNguoiKy = nguoiKyRepository.saveAndFlush(nguoiKy);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the nguoiKy
        restNguoiKyMockMvc
            .perform(delete(ENTITY_API_URL_ID, nguoiKy.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return nguoiKyRepository.count();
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

    protected NguoiKy getPersistedNguoiKy(NguoiKy nguoiKy) {
        return nguoiKyRepository.findById(nguoiKy.getId()).orElseThrow();
    }

    protected void assertPersistedNguoiKyToMatchAllProperties(NguoiKy expectedNguoiKy) {
        assertNguoiKyAllPropertiesEquals(expectedNguoiKy, getPersistedNguoiKy(expectedNguoiKy));
    }

    protected void assertPersistedNguoiKyToMatchUpdatableProperties(NguoiKy expectedNguoiKy) {
        assertNguoiKyAllUpdatablePropertiesEquals(expectedNguoiKy, getPersistedNguoiKy(expectedNguoiKy));
    }
}
