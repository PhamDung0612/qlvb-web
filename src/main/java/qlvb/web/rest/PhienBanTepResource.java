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
import qlvb.repository.PhienBanTepRepository;
import qlvb.service.PhienBanTepService;
import qlvb.service.dto.PhienBanTepDTO;
import qlvb.web.rest.errors.BadRequestAlertException;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link qlvb.domain.PhienBanTep}.
 */
@RestController
@RequestMapping("/api/phien-ban-teps")
public class PhienBanTepResource {

    private static final Logger LOG = LoggerFactory.getLogger(PhienBanTepResource.class);

    private static final String ENTITY_NAME = "phienBanTep";

    @Value("${jhipster.clientApp.name:qlvb}")
    private String applicationName;

    private final PhienBanTepService phienBanTepService;

    private final PhienBanTepRepository phienBanTepRepository;

    public PhienBanTepResource(PhienBanTepService phienBanTepService, PhienBanTepRepository phienBanTepRepository) {
        this.phienBanTepService = phienBanTepService;
        this.phienBanTepRepository = phienBanTepRepository;
    }

    /**
     * {@code POST  /phien-ban-teps} : Create a new phienBanTep.
     *
     * @param phienBanTepDTO the phienBanTepDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new phienBanTepDTO, or with status {@code 400 (Bad Request)} if the phienBanTep has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<PhienBanTepDTO> createPhienBanTep(@Valid @RequestBody PhienBanTepDTO phienBanTepDTO) throws URISyntaxException {
        LOG.debug("REST request to save PhienBanTep : {}", phienBanTepDTO);
        if (phienBanTepDTO.getId() != null) {
            throw new BadRequestAlertException("A new phienBanTep cannot already have an ID", ENTITY_NAME, "idexists");
        }
        phienBanTepDTO = phienBanTepService.save(phienBanTepDTO);
        return ResponseEntity.created(new URI("/api/phien-ban-teps/" + phienBanTepDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, phienBanTepDTO.getId().toString()))
            .body(phienBanTepDTO);
    }

    /**
     * {@code PUT  /phien-ban-teps/:id} : Updates an existing phienBanTep.
     *
     * @param id the id of the phienBanTepDTO to save.
     * @param phienBanTepDTO the phienBanTepDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated phienBanTepDTO,
     * or with status {@code 400 (Bad Request)} if the phienBanTepDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the phienBanTepDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<PhienBanTepDTO> updatePhienBanTep(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody PhienBanTepDTO phienBanTepDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update PhienBanTep : {}, {}", id, phienBanTepDTO);
        if (phienBanTepDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, phienBanTepDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!phienBanTepRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        phienBanTepDTO = phienBanTepService.update(phienBanTepDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, phienBanTepDTO.getId().toString()))
            .body(phienBanTepDTO);
    }

    /**
     * {@code PATCH  /phien-ban-teps/:id} : Partial updates given fields of an existing phienBanTep, field will ignore if it is null
     *
     * @param id the id of the phienBanTepDTO to save.
     * @param phienBanTepDTO the phienBanTepDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated phienBanTepDTO,
     * or with status {@code 400 (Bad Request)} if the phienBanTepDTO is not valid,
     * or with status {@code 404 (Not Found)} if the phienBanTepDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the phienBanTepDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<PhienBanTepDTO> partialUpdatePhienBanTep(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody PhienBanTepDTO phienBanTepDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update PhienBanTep partially : {}, {}", id, phienBanTepDTO);
        if (phienBanTepDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, phienBanTepDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!phienBanTepRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<PhienBanTepDTO> result = phienBanTepService.partialUpdate(phienBanTepDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, phienBanTepDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /phien-ban-teps} : get all the Phien Ban Teps.
     *
     * @param eagerload flag to eager load entities from relationships (This is applicable for many-to-many).
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Phien Ban Teps in body.
     */
    @GetMapping("")
    public List<PhienBanTepDTO> getAllPhienBanTeps(
        @RequestParam(name = "eagerload", required = false, defaultValue = "true") boolean eagerload
    ) {
        LOG.debug("REST request to get all PhienBanTeps");
        return phienBanTepService.findAll();
    }

    /**
     * {@code GET  /phien-ban-teps/:id} : get the "id" phienBanTep.
     *
     * @param id the id of the phienBanTepDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the phienBanTepDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<PhienBanTepDTO> getPhienBanTep(@PathVariable("id") Long id) {
        LOG.debug("REST request to get PhienBanTep : {}", id);
        Optional<PhienBanTepDTO> phienBanTepDTO = phienBanTepService.findOne(id);
        return ResponseUtil.wrapOrNotFound(phienBanTepDTO);
    }

    /**
     * {@code DELETE  /phien-ban-teps/:id} : delete the "id" phienBanTep.
     *
     * @param id the id of the phienBanTepDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePhienBanTep(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete PhienBanTep : {}", id);
        phienBanTepService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
