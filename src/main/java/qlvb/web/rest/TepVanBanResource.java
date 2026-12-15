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
import qlvb.repository.TepVanBanRepository;
import qlvb.service.TepVanBanService;
import qlvb.service.dto.TepVanBanDTO;
import qlvb.web.rest.errors.BadRequestAlertException;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link qlvb.domain.TepVanBan}.
 */
@RestController
@RequestMapping("/api/tep-van-bans")
public class TepVanBanResource {

    private static final Logger LOG = LoggerFactory.getLogger(TepVanBanResource.class);

    private static final String ENTITY_NAME = "tepVanBan";

    @Value("${jhipster.clientApp.name:qlvb}")
    private String applicationName;

    private final TepVanBanService tepVanBanService;

    private final TepVanBanRepository tepVanBanRepository;

    public TepVanBanResource(TepVanBanService tepVanBanService, TepVanBanRepository tepVanBanRepository) {
        this.tepVanBanService = tepVanBanService;
        this.tepVanBanRepository = tepVanBanRepository;
    }

    /**
     * {@code POST  /tep-van-bans} : Create a new tepVanBan.
     *
     * @param tepVanBanDTO the tepVanBanDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new tepVanBanDTO, or with status {@code 400 (Bad Request)} if the tepVanBan has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<TepVanBanDTO> createTepVanBan(@Valid @RequestBody TepVanBanDTO tepVanBanDTO) throws URISyntaxException {
        LOG.debug("REST request to save TepVanBan : {}", tepVanBanDTO);
        if (tepVanBanDTO.getId() != null) {
            throw new BadRequestAlertException("A new tepVanBan cannot already have an ID", ENTITY_NAME, "idexists");
        }
        tepVanBanDTO = tepVanBanService.save(tepVanBanDTO);
        return ResponseEntity.created(new URI("/api/tep-van-bans/" + tepVanBanDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, tepVanBanDTO.getId().toString()))
            .body(tepVanBanDTO);
    }

    /**
     * {@code PUT  /tep-van-bans/:id} : Updates an existing tepVanBan.
     *
     * @param id the id of the tepVanBanDTO to save.
     * @param tepVanBanDTO the tepVanBanDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated tepVanBanDTO,
     * or with status {@code 400 (Bad Request)} if the tepVanBanDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the tepVanBanDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<TepVanBanDTO> updateTepVanBan(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody TepVanBanDTO tepVanBanDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update TepVanBan : {}, {}", id, tepVanBanDTO);
        if (tepVanBanDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, tepVanBanDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!tepVanBanRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        tepVanBanDTO = tepVanBanService.update(tepVanBanDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, tepVanBanDTO.getId().toString()))
            .body(tepVanBanDTO);
    }

    /**
     * {@code PATCH  /tep-van-bans/:id} : Partial updates given fields of an existing tepVanBan, field will ignore if it is null
     *
     * @param id the id of the tepVanBanDTO to save.
     * @param tepVanBanDTO the tepVanBanDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated tepVanBanDTO,
     * or with status {@code 400 (Bad Request)} if the tepVanBanDTO is not valid,
     * or with status {@code 404 (Not Found)} if the tepVanBanDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the tepVanBanDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<TepVanBanDTO> partialUpdateTepVanBan(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody TepVanBanDTO tepVanBanDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update TepVanBan partially : {}, {}", id, tepVanBanDTO);
        if (tepVanBanDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, tepVanBanDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!tepVanBanRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<TepVanBanDTO> result = tepVanBanService.partialUpdate(tepVanBanDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, tepVanBanDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /tep-van-bans} : get all the Tep Van Bans.
     *
     * @param eagerload flag to eager load entities from relationships (This is applicable for many-to-many).
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Tep Van Bans in body.
     */
    @GetMapping("")
    public List<TepVanBanDTO> getAllTepVanBans(
        @RequestParam(name = "eagerload", required = false, defaultValue = "true") boolean eagerload
    ) {
        LOG.debug("REST request to get all TepVanBans");
        return tepVanBanService.findAll();
    }

    /**
     * {@code GET  /tep-van-bans/:id} : get the "id" tepVanBan.
     *
     * @param id the id of the tepVanBanDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the tepVanBanDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<TepVanBanDTO> getTepVanBan(@PathVariable("id") Long id) {
        LOG.debug("REST request to get TepVanBan : {}", id);
        Optional<TepVanBanDTO> tepVanBanDTO = tepVanBanService.findOne(id);
        return ResponseUtil.wrapOrNotFound(tepVanBanDTO);
    }

    /**
     * {@code DELETE  /tep-van-bans/:id} : delete the "id" tepVanBan.
     *
     * @param id the id of the tepVanBanDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTepVanBan(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete TepVanBan : {}", id);
        tepVanBanService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
