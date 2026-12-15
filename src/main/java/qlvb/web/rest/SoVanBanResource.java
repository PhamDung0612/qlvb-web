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
import qlvb.repository.SoVanBanRepository;
import qlvb.service.SoVanBanService;
import qlvb.service.dto.SoVanBanDTO;
import qlvb.web.rest.errors.BadRequestAlertException;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link qlvb.domain.SoVanBan}.
 */
@RestController
@RequestMapping("/api/so-van-bans")
public class SoVanBanResource {

    private static final Logger LOG = LoggerFactory.getLogger(SoVanBanResource.class);

    private static final String ENTITY_NAME = "soVanBan";

    @Value("${jhipster.clientApp.name:qlvb}")
    private String applicationName;

    private final SoVanBanService soVanBanService;

    private final SoVanBanRepository soVanBanRepository;

    public SoVanBanResource(SoVanBanService soVanBanService, SoVanBanRepository soVanBanRepository) {
        this.soVanBanService = soVanBanService;
        this.soVanBanRepository = soVanBanRepository;
    }

    /**
     * {@code POST  /so-van-bans} : Create a new soVanBan.
     *
     * @param soVanBanDTO the soVanBanDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new soVanBanDTO, or with status {@code 400 (Bad Request)} if the soVanBan has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<SoVanBanDTO> createSoVanBan(@Valid @RequestBody SoVanBanDTO soVanBanDTO) throws URISyntaxException {
        LOG.debug("REST request to save SoVanBan : {}", soVanBanDTO);
        if (soVanBanDTO.getId() != null) {
            throw new BadRequestAlertException("A new soVanBan cannot already have an ID", ENTITY_NAME, "idexists");
        }
        soVanBanDTO = soVanBanService.save(soVanBanDTO);
        return ResponseEntity.created(new URI("/api/so-van-bans/" + soVanBanDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, soVanBanDTO.getId().toString()))
            .body(soVanBanDTO);
    }

    /**
     * {@code PUT  /so-van-bans/:id} : Updates an existing soVanBan.
     *
     * @param id the id of the soVanBanDTO to save.
     * @param soVanBanDTO the soVanBanDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated soVanBanDTO,
     * or with status {@code 400 (Bad Request)} if the soVanBanDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the soVanBanDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<SoVanBanDTO> updateSoVanBan(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody SoVanBanDTO soVanBanDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update SoVanBan : {}, {}", id, soVanBanDTO);
        if (soVanBanDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, soVanBanDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!soVanBanRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        soVanBanDTO = soVanBanService.update(soVanBanDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, soVanBanDTO.getId().toString()))
            .body(soVanBanDTO);
    }

    /**
     * {@code PATCH  /so-van-bans/:id} : Partial updates given fields of an existing soVanBan, field will ignore if it is null
     *
     * @param id the id of the soVanBanDTO to save.
     * @param soVanBanDTO the soVanBanDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated soVanBanDTO,
     * or with status {@code 400 (Bad Request)} if the soVanBanDTO is not valid,
     * or with status {@code 404 (Not Found)} if the soVanBanDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the soVanBanDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<SoVanBanDTO> partialUpdateSoVanBan(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody SoVanBanDTO soVanBanDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update SoVanBan partially : {}, {}", id, soVanBanDTO);
        if (soVanBanDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, soVanBanDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!soVanBanRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<SoVanBanDTO> result = soVanBanService.partialUpdate(soVanBanDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, soVanBanDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /so-van-bans} : get all the So Van Bans.
     *
     * @param eagerload flag to eager load entities from relationships (This is applicable for many-to-many).
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of So Van Bans in body.
     */
    @GetMapping("")
    public List<SoVanBanDTO> getAllSoVanBans(@RequestParam(name = "eagerload", required = false, defaultValue = "true") boolean eagerload) {
        LOG.debug("REST request to get all SoVanBans");
        return soVanBanService.findAll();
    }

    /**
     * {@code GET  /so-van-bans/:id} : get the "id" soVanBan.
     *
     * @param id the id of the soVanBanDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the soVanBanDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<SoVanBanDTO> getSoVanBan(@PathVariable("id") Long id) {
        LOG.debug("REST request to get SoVanBan : {}", id);
        Optional<SoVanBanDTO> soVanBanDTO = soVanBanService.findOne(id);
        return ResponseUtil.wrapOrNotFound(soVanBanDTO);
    }

    /**
     * {@code DELETE  /so-van-bans/:id} : delete the "id" soVanBan.
     *
     * @param id the id of the soVanBanDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSoVanBan(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete SoVanBan : {}", id);
        soVanBanService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
