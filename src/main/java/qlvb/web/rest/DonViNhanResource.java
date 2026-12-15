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
import qlvb.repository.DonViNhanRepository;
import qlvb.service.DonViNhanQueryService;
import qlvb.service.DonViNhanService;
import qlvb.service.criteria.DonViNhanCriteria;
import qlvb.service.dto.DonViNhanDTO;
import qlvb.web.rest.errors.BadRequestAlertException;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link qlvb.domain.DonViNhan}.
 */
@RestController
@RequestMapping("/api/don-vi-nhans")
public class DonViNhanResource {

    private static final Logger LOG = LoggerFactory.getLogger(DonViNhanResource.class);

    private static final String ENTITY_NAME = "donViNhan";

    @Value("${jhipster.clientApp.name:qlvb}")
    private String applicationName;

    private final DonViNhanService donViNhanService;

    private final DonViNhanRepository donViNhanRepository;

    private final DonViNhanQueryService donViNhanQueryService;

    public DonViNhanResource(
        DonViNhanService donViNhanService,
        DonViNhanRepository donViNhanRepository,
        DonViNhanQueryService donViNhanQueryService
    ) {
        this.donViNhanService = donViNhanService;
        this.donViNhanRepository = donViNhanRepository;
        this.donViNhanQueryService = donViNhanQueryService;
    }

    /**
     * {@code POST  /don-vi-nhans} : Create a new donViNhan.
     *
     * @param donViNhanDTO the donViNhanDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new donViNhanDTO, or with status {@code 400 (Bad Request)} if the donViNhan has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<DonViNhanDTO> createDonViNhan(@Valid @RequestBody DonViNhanDTO donViNhanDTO) throws URISyntaxException {
        LOG.debug("REST request to save DonViNhan : {}", donViNhanDTO);
        if (donViNhanDTO.getId() != null) {
            throw new BadRequestAlertException("A new donViNhan cannot already have an ID", ENTITY_NAME, "idexists");
        }
        donViNhanDTO = donViNhanService.save(donViNhanDTO);
        return ResponseEntity.created(new URI("/api/don-vi-nhans/" + donViNhanDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, donViNhanDTO.getId().toString()))
            .body(donViNhanDTO);
    }

    /**
     * {@code PUT  /don-vi-nhans/:id} : Updates an existing donViNhan.
     *
     * @param id the id of the donViNhanDTO to save.
     * @param donViNhanDTO the donViNhanDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated donViNhanDTO,
     * or with status {@code 400 (Bad Request)} if the donViNhanDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the donViNhanDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<DonViNhanDTO> updateDonViNhan(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody DonViNhanDTO donViNhanDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update DonViNhan : {}, {}", id, donViNhanDTO);
        if (donViNhanDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, donViNhanDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!donViNhanRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        donViNhanDTO = donViNhanService.update(donViNhanDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, donViNhanDTO.getId().toString()))
            .body(donViNhanDTO);
    }

    /**
     * {@code PATCH  /don-vi-nhans/:id} : Partial updates given fields of an existing donViNhan, field will ignore if it is null
     *
     * @param id the id of the donViNhanDTO to save.
     * @param donViNhanDTO the donViNhanDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated donViNhanDTO,
     * or with status {@code 400 (Bad Request)} if the donViNhanDTO is not valid,
     * or with status {@code 404 (Not Found)} if the donViNhanDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the donViNhanDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<DonViNhanDTO> partialUpdateDonViNhan(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody DonViNhanDTO donViNhanDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update DonViNhan partially : {}, {}", id, donViNhanDTO);
        if (donViNhanDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, donViNhanDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!donViNhanRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<DonViNhanDTO> result = donViNhanService.partialUpdate(donViNhanDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, donViNhanDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /don-vi-nhans} : get all the Don Vi Nhans.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Don Vi Nhans in body.
     */
    @GetMapping("")
    public ResponseEntity<List<DonViNhanDTO>> getAllDonViNhans(DonViNhanCriteria criteria) {
        LOG.debug("REST request to get DonViNhans by criteria: {}", criteria);

        List<DonViNhanDTO> entityList = donViNhanQueryService.findByCriteria(criteria);
        return ResponseEntity.ok().body(entityList);
    }

    /**
     * {@code GET  /don-vi-nhans/count} : count all the donViNhans.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the count in body.
     */
    @GetMapping("/count")
    public ResponseEntity<Long> countDonViNhans(DonViNhanCriteria criteria) {
        LOG.debug("REST request to count DonViNhans by criteria: {}", criteria);
        return ResponseEntity.ok().body(donViNhanQueryService.countByCriteria(criteria));
    }

    /**
     * {@code GET  /don-vi-nhans/:id} : get the "id" donViNhan.
     *
     * @param id the id of the donViNhanDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the donViNhanDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<DonViNhanDTO> getDonViNhan(@PathVariable("id") Long id) {
        LOG.debug("REST request to get DonViNhan : {}", id);
        Optional<DonViNhanDTO> donViNhanDTO = donViNhanService.findOne(id);
        return ResponseUtil.wrapOrNotFound(donViNhanDTO);
    }

    /**
     * {@code DELETE  /don-vi-nhans/:id} : delete the "id" donViNhan.
     *
     * @param id the id of the donViNhanDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDonViNhan(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete DonViNhan : {}", id);
        donViNhanService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
