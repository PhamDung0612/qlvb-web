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
import qlvb.repository.LuanChuyenRepository;
import qlvb.service.LuanChuyenService;
import qlvb.service.dto.LuanChuyenDTO;
import qlvb.web.rest.errors.BadRequestAlertException;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link qlvb.domain.LuanChuyen}.
 */
@RestController
@RequestMapping("/api/luan-chuyens")
public class LuanChuyenResource {

    private static final Logger LOG = LoggerFactory.getLogger(LuanChuyenResource.class);

    private static final String ENTITY_NAME = "luanChuyen";

    @Value("${jhipster.clientApp.name:qlvb}")
    private String applicationName;

    private final LuanChuyenService luanChuyenService;

    private final LuanChuyenRepository luanChuyenRepository;

    public LuanChuyenResource(LuanChuyenService luanChuyenService, LuanChuyenRepository luanChuyenRepository) {
        this.luanChuyenService = luanChuyenService;
        this.luanChuyenRepository = luanChuyenRepository;
    }

    /**
     * {@code POST  /luan-chuyens} : Create a new luanChuyen.
     *
     * @param luanChuyenDTO the luanChuyenDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new luanChuyenDTO, or with status {@code 400 (Bad Request)} if the luanChuyen has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<LuanChuyenDTO> createLuanChuyen(@Valid @RequestBody LuanChuyenDTO luanChuyenDTO) throws URISyntaxException {
        LOG.debug("REST request to save LuanChuyen : {}", luanChuyenDTO);
        if (luanChuyenDTO.getId() != null) {
            throw new BadRequestAlertException("A new luanChuyen cannot already have an ID", ENTITY_NAME, "idexists");
        }
        luanChuyenDTO = luanChuyenService.save(luanChuyenDTO);
        return ResponseEntity.created(new URI("/api/luan-chuyens/" + luanChuyenDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, luanChuyenDTO.getId().toString()))
            .body(luanChuyenDTO);
    }

    /**
     * {@code PUT  /luan-chuyens/:id} : Updates an existing luanChuyen.
     *
     * @param id the id of the luanChuyenDTO to save.
     * @param luanChuyenDTO the luanChuyenDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated luanChuyenDTO,
     * or with status {@code 400 (Bad Request)} if the luanChuyenDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the luanChuyenDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<LuanChuyenDTO> updateLuanChuyen(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody LuanChuyenDTO luanChuyenDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update LuanChuyen : {}, {}", id, luanChuyenDTO);
        if (luanChuyenDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, luanChuyenDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!luanChuyenRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        luanChuyenDTO = luanChuyenService.update(luanChuyenDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, luanChuyenDTO.getId().toString()))
            .body(luanChuyenDTO);
    }

    /**
     * {@code PATCH  /luan-chuyens/:id} : Partial updates given fields of an existing luanChuyen, field will ignore if it is null
     *
     * @param id the id of the luanChuyenDTO to save.
     * @param luanChuyenDTO the luanChuyenDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated luanChuyenDTO,
     * or with status {@code 400 (Bad Request)} if the luanChuyenDTO is not valid,
     * or with status {@code 404 (Not Found)} if the luanChuyenDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the luanChuyenDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<LuanChuyenDTO> partialUpdateLuanChuyen(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody LuanChuyenDTO luanChuyenDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update LuanChuyen partially : {}, {}", id, luanChuyenDTO);
        if (luanChuyenDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, luanChuyenDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!luanChuyenRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<LuanChuyenDTO> result = luanChuyenService.partialUpdate(luanChuyenDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, luanChuyenDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /luan-chuyens} : get all the Luan Chuyens.
     *
     * @param eagerload flag to eager load entities from relationships (This is applicable for many-to-many).
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Luan Chuyens in body.
     */
    @GetMapping("")
    public List<LuanChuyenDTO> getAllLuanChuyens(
        @RequestParam(name = "eagerload", required = false, defaultValue = "true") boolean eagerload
    ) {
        LOG.debug("REST request to get all LuanChuyens");
        return luanChuyenService.findAll();
    }

    /**
     * {@code GET  /luan-chuyens/:id} : get the "id" luanChuyen.
     *
     * @param id the id of the luanChuyenDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the luanChuyenDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<LuanChuyenDTO> getLuanChuyen(@PathVariable("id") Long id) {
        LOG.debug("REST request to get LuanChuyen : {}", id);
        Optional<LuanChuyenDTO> luanChuyenDTO = luanChuyenService.findOne(id);
        return ResponseUtil.wrapOrNotFound(luanChuyenDTO);
    }

    /**
     * {@code DELETE  /luan-chuyens/:id} : delete the "id" luanChuyen.
     *
     * @param id the id of the luanChuyenDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLuanChuyen(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete LuanChuyen : {}", id);
        luanChuyenService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
