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
import qlvb.repository.NguoiKyRepository;
import qlvb.service.NguoiKyQueryService;
import qlvb.service.NguoiKyService;
import qlvb.service.criteria.NguoiKyCriteria;
import qlvb.service.dto.NguoiKyDTO;
import qlvb.web.rest.errors.BadRequestAlertException;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link qlvb.domain.NguoiKy}.
 */
@RestController
@RequestMapping("/api/nguoi-kies")
public class NguoiKyResource {

    private static final Logger LOG = LoggerFactory.getLogger(NguoiKyResource.class);

    private static final String ENTITY_NAME = "nguoiKy";

    @Value("${jhipster.clientApp.name:qlvb}")
    private String applicationName;

    private final NguoiKyService nguoiKyService;

    private final NguoiKyRepository nguoiKyRepository;

    private final NguoiKyQueryService nguoiKyQueryService;

    public NguoiKyResource(NguoiKyService nguoiKyService, NguoiKyRepository nguoiKyRepository, NguoiKyQueryService nguoiKyQueryService) {
        this.nguoiKyService = nguoiKyService;
        this.nguoiKyRepository = nguoiKyRepository;
        this.nguoiKyQueryService = nguoiKyQueryService;
    }

    /**
     * {@code POST  /nguoi-kies} : Create a new nguoiKy.
     *
     * @param nguoiKyDTO the nguoiKyDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new nguoiKyDTO, or with status {@code 400 (Bad Request)} if the nguoiKy has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<NguoiKyDTO> createNguoiKy(@Valid @RequestBody NguoiKyDTO nguoiKyDTO) throws URISyntaxException {
        LOG.debug("REST request to save NguoiKy : {}", nguoiKyDTO);
        if (nguoiKyDTO.getId() != null) {
            throw new BadRequestAlertException("A new nguoiKy cannot already have an ID", ENTITY_NAME, "idexists");
        }
        nguoiKyDTO = nguoiKyService.save(nguoiKyDTO);
        return ResponseEntity.created(new URI("/api/nguoi-kies/" + nguoiKyDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, nguoiKyDTO.getId().toString()))
            .body(nguoiKyDTO);
    }

    /**
     * {@code PUT  /nguoi-kies/:id} : Updates an existing nguoiKy.
     *
     * @param id the id of the nguoiKyDTO to save.
     * @param nguoiKyDTO the nguoiKyDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated nguoiKyDTO,
     * or with status {@code 400 (Bad Request)} if the nguoiKyDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the nguoiKyDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<NguoiKyDTO> updateNguoiKy(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody NguoiKyDTO nguoiKyDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update NguoiKy : {}, {}", id, nguoiKyDTO);
        if (nguoiKyDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, nguoiKyDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!nguoiKyRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        nguoiKyDTO = nguoiKyService.update(nguoiKyDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, nguoiKyDTO.getId().toString()))
            .body(nguoiKyDTO);
    }

    /**
     * {@code PATCH  /nguoi-kies/:id} : Partial updates given fields of an existing nguoiKy, field will ignore if it is null
     *
     * @param id the id of the nguoiKyDTO to save.
     * @param nguoiKyDTO the nguoiKyDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated nguoiKyDTO,
     * or with status {@code 400 (Bad Request)} if the nguoiKyDTO is not valid,
     * or with status {@code 404 (Not Found)} if the nguoiKyDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the nguoiKyDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<NguoiKyDTO> partialUpdateNguoiKy(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody NguoiKyDTO nguoiKyDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update NguoiKy partially : {}, {}", id, nguoiKyDTO);
        if (nguoiKyDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, nguoiKyDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!nguoiKyRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<NguoiKyDTO> result = nguoiKyService.partialUpdate(nguoiKyDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, nguoiKyDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /nguoi-kies} : get all the Nguoi Kies.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Nguoi Kies in body.
     */
    @GetMapping("")
    public ResponseEntity<List<NguoiKyDTO>> getAllNguoiKies(NguoiKyCriteria criteria) {
        LOG.debug("REST request to get NguoiKies by criteria: {}", criteria);

        List<NguoiKyDTO> entityList = nguoiKyQueryService.findByCriteria(criteria);
        return ResponseEntity.ok().body(entityList);
    }

    /**
     * {@code GET  /nguoi-kies/count} : count all the nguoiKies.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the count in body.
     */
    @GetMapping("/count")
    public ResponseEntity<Long> countNguoiKies(NguoiKyCriteria criteria) {
        LOG.debug("REST request to count NguoiKies by criteria: {}", criteria);
        return ResponseEntity.ok().body(nguoiKyQueryService.countByCriteria(criteria));
    }

    /**
     * {@code GET  /nguoi-kies/:id} : get the "id" nguoiKy.
     *
     * @param id the id of the nguoiKyDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the nguoiKyDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<NguoiKyDTO> getNguoiKy(@PathVariable("id") Long id) {
        LOG.debug("REST request to get NguoiKy : {}", id);
        Optional<NguoiKyDTO> nguoiKyDTO = nguoiKyService.findOne(id);
        return ResponseUtil.wrapOrNotFound(nguoiKyDTO);
    }

    /**
     * {@code DELETE  /nguoi-kies/:id} : delete the "id" nguoiKy.
     *
     * @param id the id of the nguoiKyDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNguoiKy(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete NguoiKy : {}", id);
        nguoiKyService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
