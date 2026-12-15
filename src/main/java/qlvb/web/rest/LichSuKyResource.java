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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import qlvb.repository.LichSuKyRepository;
import qlvb.service.LichSuKyQueryService;
import qlvb.service.LichSuKyService;
import qlvb.service.criteria.LichSuKyCriteria;
import qlvb.service.dto.LichSuKyDTO;
import qlvb.web.rest.errors.BadRequestAlertException;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.PaginationUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link qlvb.domain.LichSuKy}.
 */
@RestController
@RequestMapping("/api/lich-su-kies")
public class LichSuKyResource {

    private static final Logger LOG = LoggerFactory.getLogger(LichSuKyResource.class);

    private static final String ENTITY_NAME = "lichSuKy";

    @Value("${jhipster.clientApp.name:qlvb}")
    private String applicationName;

    private final LichSuKyService lichSuKyService;

    private final LichSuKyRepository lichSuKyRepository;

    private final LichSuKyQueryService lichSuKyQueryService;

    public LichSuKyResource(
        LichSuKyService lichSuKyService,
        LichSuKyRepository lichSuKyRepository,
        LichSuKyQueryService lichSuKyQueryService
    ) {
        this.lichSuKyService = lichSuKyService;
        this.lichSuKyRepository = lichSuKyRepository;
        this.lichSuKyQueryService = lichSuKyQueryService;
    }

    /**
     * {@code POST  /lich-su-kies} : Create a new lichSuKy.
     *
     * @param lichSuKyDTO the lichSuKyDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new lichSuKyDTO, or with status {@code 400 (Bad Request)} if the lichSuKy has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<LichSuKyDTO> createLichSuKy(@Valid @RequestBody LichSuKyDTO lichSuKyDTO) throws URISyntaxException {
        LOG.debug("REST request to save LichSuKy : {}", lichSuKyDTO);
        if (lichSuKyDTO.getId() != null) {
            throw new BadRequestAlertException("A new lichSuKy cannot already have an ID", ENTITY_NAME, "idexists");
        }
        lichSuKyDTO = lichSuKyService.save(lichSuKyDTO);
        return ResponseEntity.created(new URI("/api/lich-su-kies/" + lichSuKyDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, lichSuKyDTO.getId().toString()))
            .body(lichSuKyDTO);
    }

    /**
     * {@code PUT  /lich-su-kies/:id} : Updates an existing lichSuKy.
     *
     * @param id the id of the lichSuKyDTO to save.
     * @param lichSuKyDTO the lichSuKyDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated lichSuKyDTO,
     * or with status {@code 400 (Bad Request)} if the lichSuKyDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the lichSuKyDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<LichSuKyDTO> updateLichSuKy(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody LichSuKyDTO lichSuKyDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update LichSuKy : {}, {}", id, lichSuKyDTO);
        if (lichSuKyDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, lichSuKyDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!lichSuKyRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        lichSuKyDTO = lichSuKyService.update(lichSuKyDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, lichSuKyDTO.getId().toString()))
            .body(lichSuKyDTO);
    }

    /**
     * {@code PATCH  /lich-su-kies/:id} : Partial updates given fields of an existing lichSuKy, field will ignore if it is null
     *
     * @param id the id of the lichSuKyDTO to save.
     * @param lichSuKyDTO the lichSuKyDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated lichSuKyDTO,
     * or with status {@code 400 (Bad Request)} if the lichSuKyDTO is not valid,
     * or with status {@code 404 (Not Found)} if the lichSuKyDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the lichSuKyDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<LichSuKyDTO> partialUpdateLichSuKy(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody LichSuKyDTO lichSuKyDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update LichSuKy partially : {}, {}", id, lichSuKyDTO);
        if (lichSuKyDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, lichSuKyDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!lichSuKyRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<LichSuKyDTO> result = lichSuKyService.partialUpdate(lichSuKyDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, lichSuKyDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /lich-su-kies} : get all the Lich Su Kies.
     *
     * @param pageable the pagination information.
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Lich Su Kies in body.
     */
    @GetMapping("")
    public ResponseEntity<List<LichSuKyDTO>> getAllLichSuKies(
        LichSuKyCriteria criteria,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to get LichSuKies by criteria: {}", criteria);

        Page<LichSuKyDTO> page = lichSuKyQueryService.findByCriteria(criteria, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /lich-su-kies/count} : count all the lichSuKies.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the count in body.
     */
    @GetMapping("/count")
    public ResponseEntity<Long> countLichSuKies(LichSuKyCriteria criteria) {
        LOG.debug("REST request to count LichSuKies by criteria: {}", criteria);
        return ResponseEntity.ok().body(lichSuKyQueryService.countByCriteria(criteria));
    }

    /**
     * {@code GET  /lich-su-kies/:id} : get the "id" lichSuKy.
     *
     * @param id the id of the lichSuKyDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the lichSuKyDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<LichSuKyDTO> getLichSuKy(@PathVariable("id") Long id) {
        LOG.debug("REST request to get LichSuKy : {}", id);
        Optional<LichSuKyDTO> lichSuKyDTO = lichSuKyService.findOne(id);
        return ResponseUtil.wrapOrNotFound(lichSuKyDTO);
    }

    /**
     * {@code DELETE  /lich-su-kies/:id} : delete the "id" lichSuKy.
     *
     * @param id the id of the lichSuKyDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLichSuKy(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete LichSuKy : {}", id);
        lichSuKyService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
