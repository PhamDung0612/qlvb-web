package qlvb.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static qlvb.domain.NguoiDungAsserts.*;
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
import qlvb.domain.NguoiDung;
import qlvb.repository.NguoiDungRepository;
import qlvb.repository.UserRepository;
import qlvb.service.NguoiDungService;
import qlvb.service.dto.NguoiDungDTO;
import qlvb.service.mapper.NguoiDungMapper;

/**
 * Integration tests for the {@link NguoiDungResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class NguoiDungResourceIT {

    private static final String DEFAULT_HO_TEN = "AAAAAAAAAA";
    private static final String UPDATED_HO_TEN = "BBBBBBBBBB";

    private static final String DEFAULT_SO_DIEN_THOAI = "AAAAAAAAAA";
    private static final String UPDATED_SO_DIEN_THOAI = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/nguoi-dungs";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    @Autowired
    private ObjectMapper om;

    @Autowired
    private NguoiDungRepository nguoiDungRepository;

    @Autowired
    private UserRepository userRepository;

    @Mock
    private NguoiDungRepository nguoiDungRepositoryMock;

    @Autowired
    private NguoiDungMapper nguoiDungMapper;

    @Mock
    private NguoiDungService nguoiDungServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restNguoiDungMockMvc;

    private NguoiDung nguoiDung;

    private NguoiDung insertedNguoiDung;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static NguoiDung createEntity() {
        return new NguoiDung().hoTen(DEFAULT_HO_TEN).soDienThoai(DEFAULT_SO_DIEN_THOAI);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static NguoiDung createUpdatedEntity() {
        return new NguoiDung().hoTen(UPDATED_HO_TEN).soDienThoai(UPDATED_SO_DIEN_THOAI);
    }

    @BeforeEach
    void initTest() {
        nguoiDung = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedNguoiDung != null) {
            nguoiDungRepository.delete(insertedNguoiDung);
            insertedNguoiDung = null;
        }
    }

    @Test
    @Transactional
    void createNguoiDung() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the NguoiDung
        NguoiDungDTO nguoiDungDTO = nguoiDungMapper.toDto(nguoiDung);
        var returnedNguoiDungDTO = om.readValue(
            restNguoiDungMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(nguoiDungDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            NguoiDungDTO.class
        );

        // Validate the NguoiDung in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedNguoiDung = nguoiDungMapper.toEntity(returnedNguoiDungDTO);
        assertNguoiDungUpdatableFieldsEquals(returnedNguoiDung, getPersistedNguoiDung(returnedNguoiDung));

        insertedNguoiDung = returnedNguoiDung;
    }

    @Test
    @Transactional
    void createNguoiDungWithExistingId() throws Exception {
        // Create the NguoiDung with an existing ID
        nguoiDung.setId(1L);
        NguoiDungDTO nguoiDungDTO = nguoiDungMapper.toDto(nguoiDung);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restNguoiDungMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(nguoiDungDTO)))
            .andExpect(status().isBadRequest());

        // Validate the NguoiDung in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkHoTenIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        nguoiDung.setHoTen(null);

        // Create the NguoiDung, which fails.
        NguoiDungDTO nguoiDungDTO = nguoiDungMapper.toDto(nguoiDung);

        restNguoiDungMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(nguoiDungDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllNguoiDungs() throws Exception {
        // Initialize the database
        insertedNguoiDung = nguoiDungRepository.saveAndFlush(nguoiDung);

        // Get all the nguoiDungList
        restNguoiDungMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(nguoiDung.getId().intValue())))
            .andExpect(jsonPath("$.[*].hoTen").value(hasItem(DEFAULT_HO_TEN)))
            .andExpect(jsonPath("$.[*].soDienThoai").value(hasItem(DEFAULT_SO_DIEN_THOAI)));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllNguoiDungsWithEagerRelationshipsIsEnabled() throws Exception {
        when(nguoiDungServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restNguoiDungMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(nguoiDungServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllNguoiDungsWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(nguoiDungServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restNguoiDungMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(nguoiDungRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getNguoiDung() throws Exception {
        // Initialize the database
        insertedNguoiDung = nguoiDungRepository.saveAndFlush(nguoiDung);

        // Get the nguoiDung
        restNguoiDungMockMvc
            .perform(get(ENTITY_API_URL_ID, nguoiDung.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(nguoiDung.getId().intValue()))
            .andExpect(jsonPath("$.hoTen").value(DEFAULT_HO_TEN))
            .andExpect(jsonPath("$.soDienThoai").value(DEFAULT_SO_DIEN_THOAI));
    }

    @Test
    @Transactional
    void getNonExistingNguoiDung() throws Exception {
        // Get the nguoiDung
        restNguoiDungMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingNguoiDung() throws Exception {
        // Initialize the database
        insertedNguoiDung = nguoiDungRepository.saveAndFlush(nguoiDung);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the nguoiDung
        NguoiDung updatedNguoiDung = nguoiDungRepository.findById(nguoiDung.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedNguoiDung are not directly saved in db
        em.detach(updatedNguoiDung);
        updatedNguoiDung.hoTen(UPDATED_HO_TEN).soDienThoai(UPDATED_SO_DIEN_THOAI);
        NguoiDungDTO nguoiDungDTO = nguoiDungMapper.toDto(updatedNguoiDung);

        restNguoiDungMockMvc
            .perform(
                put(ENTITY_API_URL_ID, nguoiDungDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(nguoiDungDTO))
            )
            .andExpect(status().isOk());

        // Validate the NguoiDung in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedNguoiDungToMatchAllProperties(updatedNguoiDung);
    }

    @Test
    @Transactional
    void putNonExistingNguoiDung() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        nguoiDung.setId(longCount.incrementAndGet());

        // Create the NguoiDung
        NguoiDungDTO nguoiDungDTO = nguoiDungMapper.toDto(nguoiDung);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restNguoiDungMockMvc
            .perform(
                put(ENTITY_API_URL_ID, nguoiDungDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(nguoiDungDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the NguoiDung in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchNguoiDung() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        nguoiDung.setId(longCount.incrementAndGet());

        // Create the NguoiDung
        NguoiDungDTO nguoiDungDTO = nguoiDungMapper.toDto(nguoiDung);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restNguoiDungMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(nguoiDungDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the NguoiDung in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamNguoiDung() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        nguoiDung.setId(longCount.incrementAndGet());

        // Create the NguoiDung
        NguoiDungDTO nguoiDungDTO = nguoiDungMapper.toDto(nguoiDung);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restNguoiDungMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(nguoiDungDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the NguoiDung in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateNguoiDungWithPatch() throws Exception {
        // Initialize the database
        insertedNguoiDung = nguoiDungRepository.saveAndFlush(nguoiDung);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the nguoiDung using partial update
        NguoiDung partialUpdatedNguoiDung = new NguoiDung();
        partialUpdatedNguoiDung.setId(nguoiDung.getId());

        partialUpdatedNguoiDung.hoTen(UPDATED_HO_TEN).soDienThoai(UPDATED_SO_DIEN_THOAI);

        restNguoiDungMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedNguoiDung.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedNguoiDung))
            )
            .andExpect(status().isOk());

        // Validate the NguoiDung in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertNguoiDungUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedNguoiDung, nguoiDung),
            getPersistedNguoiDung(nguoiDung)
        );
    }

    @Test
    @Transactional
    void fullUpdateNguoiDungWithPatch() throws Exception {
        // Initialize the database
        insertedNguoiDung = nguoiDungRepository.saveAndFlush(nguoiDung);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the nguoiDung using partial update
        NguoiDung partialUpdatedNguoiDung = new NguoiDung();
        partialUpdatedNguoiDung.setId(nguoiDung.getId());

        partialUpdatedNguoiDung.hoTen(UPDATED_HO_TEN).soDienThoai(UPDATED_SO_DIEN_THOAI);

        restNguoiDungMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedNguoiDung.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedNguoiDung))
            )
            .andExpect(status().isOk());

        // Validate the NguoiDung in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertNguoiDungUpdatableFieldsEquals(partialUpdatedNguoiDung, getPersistedNguoiDung(partialUpdatedNguoiDung));
    }

    @Test
    @Transactional
    void patchNonExistingNguoiDung() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        nguoiDung.setId(longCount.incrementAndGet());

        // Create the NguoiDung
        NguoiDungDTO nguoiDungDTO = nguoiDungMapper.toDto(nguoiDung);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restNguoiDungMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, nguoiDungDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(nguoiDungDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the NguoiDung in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchNguoiDung() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        nguoiDung.setId(longCount.incrementAndGet());

        // Create the NguoiDung
        NguoiDungDTO nguoiDungDTO = nguoiDungMapper.toDto(nguoiDung);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restNguoiDungMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(nguoiDungDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the NguoiDung in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamNguoiDung() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        nguoiDung.setId(longCount.incrementAndGet());

        // Create the NguoiDung
        NguoiDungDTO nguoiDungDTO = nguoiDungMapper.toDto(nguoiDung);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restNguoiDungMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(nguoiDungDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the NguoiDung in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteNguoiDung() throws Exception {
        // Initialize the database
        insertedNguoiDung = nguoiDungRepository.saveAndFlush(nguoiDung);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the nguoiDung
        restNguoiDungMockMvc
            .perform(delete(ENTITY_API_URL_ID, nguoiDung.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return nguoiDungRepository.count();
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

    protected NguoiDung getPersistedNguoiDung(NguoiDung nguoiDung) {
        return nguoiDungRepository.findById(nguoiDung.getId()).orElseThrow();
    }

    protected void assertPersistedNguoiDungToMatchAllProperties(NguoiDung expectedNguoiDung) {
        assertNguoiDungAllPropertiesEquals(expectedNguoiDung, getPersistedNguoiDung(expectedNguoiDung));
    }

    protected void assertPersistedNguoiDungToMatchUpdatableProperties(NguoiDung expectedNguoiDung) {
        assertNguoiDungAllUpdatablePropertiesEquals(expectedNguoiDung, getPersistedNguoiDung(expectedNguoiDung));
    }
}
