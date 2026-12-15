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
import qlvb.repository.DonViRepository;
import qlvb.service.DonViService;
import qlvb.service.dto.DonViDTO;
import qlvb.web.rest.errors.BadRequestAlertException;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link qlvb.domain.DonVi}.
 */
@RestController
@RequestMapping("/api/don-vis")
public class DonViResource {

    private static final Logger LOG = LoggerFactory.getLogger(DonViResource.class);

    private static final String ENTITY_NAME = "donVi";

    @Value("${jhipster.clientApp.name:qlvb}")
    private String applicationName;

    private final DonViService donViService;

    private final DonViRepository donViRepository;

    public DonViResource(DonViService donViService, DonViRepository donViRepository) {
        this.donViService = donViService;
        this.donViRepository = donViRepository;
    }

    /**
     * {@code POST  /don-vis} : Create a new donVi.
     *
     * @param donViDTO the donViDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new donViDTO, or with status {@code 400 (Bad Request)} if the donVi has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<DonViDTO> createDonVi(@Valid @RequestBody DonViDTO donViDTO) throws URISyntaxException {
        LOG.debug("REST request to save DonVi : {}", donViDTO);
        if (donViDTO.getId() != null) {
            throw new BadRequestAlertException("A new donVi cannot already have an ID", ENTITY_NAME, "idexists");
        }
        donViDTO = donViService.save(donViDTO);
        return ResponseEntity.created(new URI("/api/don-vis/" + donViDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, donViDTO.getId().toString()))
            .body(donViDTO);
    }

    /**
     * {@code PUT  /don-vis/:id} : Updates an existing donVi.
     *
     * @param id the id of the donViDTO to save.
     * @param donViDTO the donViDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated donViDTO,
     * or with status {@code 400 (Bad Request)} if the donViDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the donViDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<DonViDTO> updateDonVi(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody DonViDTO donViDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update DonVi : {}, {}", id, donViDTO);
        if (donViDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, donViDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!donViRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        donViDTO = donViService.update(donViDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, donViDTO.getId().toString()))
            .body(donViDTO);
    }

    /**
     * {@code PATCH  /don-vis/:id} : Partial updates given fields of an existing donVi, field will ignore if it is null
     *
     * @param id the id of the donViDTO to save.
     * @param donViDTO the donViDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated donViDTO,
     * or with status {@code 400 (Bad Request)} if the donViDTO is not valid,
     * or with status {@code 404 (Not Found)} if the donViDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the donViDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<DonViDTO> partialUpdateDonVi(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody DonViDTO donViDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update DonVi partially : {}, {}", id, donViDTO);
        if (donViDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, donViDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!donViRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<DonViDTO> result = donViService.partialUpdate(donViDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, donViDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /don-vis} : get all the Don Vis.
     *
     * @param eagerload flag to eager load entities from relationships (This is applicable for many-to-many).
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Don Vis in body.
     */
    @GetMapping("")
    public List<DonViDTO> getAllDonVis(@RequestParam(name = "eagerload", required = false, defaultValue = "true") boolean eagerload) {
        LOG.debug("REST request to get all DonVis");
        return donViService.findAll();
    }

    /**
     * {@code GET  /don-vis/:id} : get the "id" donVi.
     *
     * @param id the id of the donViDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the donViDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<DonViDTO> getDonVi(@PathVariable("id") Long id) {
        LOG.debug("REST request to get DonVi : {}", id);
        Optional<DonViDTO> donViDTO = donViService.findOne(id);
        return ResponseUtil.wrapOrNotFound(donViDTO);
    }

    /**
     * {@code DELETE  /don-vis/:id} : delete the "id" donVi.
     *
     * @param id the id of the donViDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDonVi(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete DonVi : {}", id);
        donViService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
