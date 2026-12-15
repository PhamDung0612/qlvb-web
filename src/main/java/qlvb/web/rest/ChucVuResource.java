package qlvb.web.rest;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import qlvb.repository.ChucVuRepository;
import qlvb.service.ChucVuService;
import qlvb.service.dto.ChucVuDTO;
import qlvb.web.rest.errors.BadRequestAlertException;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link qlvb.domain.ChucVu}.
 */
@RestController
@RequestMapping("/api/chuc-vus")
public class ChucVuResource {

    private static final Logger LOG = LoggerFactory.getLogger(ChucVuResource.class);

    private static final String ENTITY_NAME = "chucVu";

    @Value("${jhipster.clientApp.name:qlvb}")
    private String applicationName;

    private final ChucVuService chucVuService;

    private final ChucVuRepository chucVuRepository;

    public ChucVuResource(ChucVuService chucVuService, ChucVuRepository chucVuRepository) {
        this.chucVuService = chucVuService;
        this.chucVuRepository = chucVuRepository;
    }

    /**
     * {@code POST  /chuc-vus} : Create a new chucVu.
     *
     * @param chucVuDTO the chucVuDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new chucVuDTO, or with status {@code 400 (Bad Request)} if the chucVu has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<ChucVuDTO> createChucVu(@Valid @RequestBody ChucVuDTO chucVuDTO) throws URISyntaxException {
        LOG.debug("REST request to save ChucVu : {}", chucVuDTO);
        if (chucVuDTO.getId() != null) {
            throw new BadRequestAlertException("A new chucVu cannot already have an ID", ENTITY_NAME, "idexists");
        }
        chucVuDTO = chucVuService.save(chucVuDTO);
        return ResponseEntity.created(new URI("/api/chuc-vus/" + chucVuDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, chucVuDTO.getId().toString()))
            .body(chucVuDTO);
    }

    /**
     * {@code PUT  /chuc-vus/:id} : Updates an existing chucVu.
     *
     * @param id the id of the chucVuDTO to save.
     * @param chucVuDTO the chucVuDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated chucVuDTO,
     * or with status {@code 400 (Bad Request)} if the chucVuDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the chucVuDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<ChucVuDTO> updateChucVu(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody ChucVuDTO chucVuDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update ChucVu : {}, {}", id, chucVuDTO);
        if (chucVuDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, chucVuDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!chucVuRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        chucVuDTO = chucVuService.update(chucVuDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, chucVuDTO.getId().toString()))
            .body(chucVuDTO);
    }

    /**
     * {@code PATCH  /chuc-vus/:id} : Partial updates given fields of an existing chucVu, field will ignore if it is null
     *
     * @param id the id of the chucVuDTO to save.
     * @param chucVuDTO the chucVuDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated chucVuDTO,
     * or with status {@code 400 (Bad Request)} if the chucVuDTO is not valid,
     * or with status {@code 404 (Not Found)} if the chucVuDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the chucVuDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<ChucVuDTO> partialUpdateChucVu(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody ChucVuDTO chucVuDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update ChucVu partially : {}, {}", id, chucVuDTO);
        if (chucVuDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, chucVuDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!chucVuRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<ChucVuDTO> result = chucVuService.partialUpdate(chucVuDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, chucVuDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /chuc-vus} : get all the Chuc Vus.
     *
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Chuc Vus in body.
     */
    @GetMapping("")
    public List<ChucVuDTO> getAllChucVus() {
        LOG.debug("REST request to get all ChucVus");
        return chucVuService.findAll();
    }

    /**
     * {@code GET  /chuc-vus/:id} : get the "id" chucVu.
     *
     * @param id the id of the chucVuDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the chucVuDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ChucVuDTO> getChucVu(@PathVariable("id") Long id) {
        LOG.debug("REST request to get ChucVu : {}", id);
        Optional<ChucVuDTO> chucVuDTO = chucVuService.findOne(id);
        return ResponseUtil.wrapOrNotFound(chucVuDTO);
    }

    /**
     * {@code DELETE  /chuc-vus/:id} : delete the "id" chucVu.
     *
     * @param id the id of the chucVuDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteChucVu(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete ChucVu : {}", id);
        chucVuService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
