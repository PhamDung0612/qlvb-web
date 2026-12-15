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
import qlvb.repository.ChungThuSoRepository;
import qlvb.service.ChungThuSoService;
import qlvb.service.dto.ChungThuSoDTO;
import qlvb.web.rest.errors.BadRequestAlertException;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link qlvb.domain.ChungThuSo}.
 */
@RestController
@RequestMapping("/api/chung-thu-sos")
public class ChungThuSoResource {

    private static final Logger LOG = LoggerFactory.getLogger(ChungThuSoResource.class);

    private static final String ENTITY_NAME = "chungThuSo";

    @Value("${jhipster.clientApp.name:qlvb}")
    private String applicationName;

    private final ChungThuSoService chungThuSoService;

    private final ChungThuSoRepository chungThuSoRepository;

    public ChungThuSoResource(ChungThuSoService chungThuSoService, ChungThuSoRepository chungThuSoRepository) {
        this.chungThuSoService = chungThuSoService;
        this.chungThuSoRepository = chungThuSoRepository;
    }

    /**
     * {@code POST  /chung-thu-sos} : Create a new chungThuSo.
     *
     * @param chungThuSoDTO the chungThuSoDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new chungThuSoDTO, or with status {@code 400 (Bad Request)} if the chungThuSo has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<ChungThuSoDTO> createChungThuSo(@Valid @RequestBody ChungThuSoDTO chungThuSoDTO) throws URISyntaxException {
        LOG.debug("REST request to save ChungThuSo : {}", chungThuSoDTO);
        if (chungThuSoDTO.getId() != null) {
            throw new BadRequestAlertException("A new chungThuSo cannot already have an ID", ENTITY_NAME, "idexists");
        }
        chungThuSoDTO = chungThuSoService.save(chungThuSoDTO);
        return ResponseEntity.created(new URI("/api/chung-thu-sos/" + chungThuSoDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, chungThuSoDTO.getId().toString()))
            .body(chungThuSoDTO);
    }

    /**
     * {@code PUT  /chung-thu-sos/:id} : Updates an existing chungThuSo.
     *
     * @param id the id of the chungThuSoDTO to save.
     * @param chungThuSoDTO the chungThuSoDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated chungThuSoDTO,
     * or with status {@code 400 (Bad Request)} if the chungThuSoDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the chungThuSoDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<ChungThuSoDTO> updateChungThuSo(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody ChungThuSoDTO chungThuSoDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update ChungThuSo : {}, {}", id, chungThuSoDTO);
        if (chungThuSoDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, chungThuSoDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!chungThuSoRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        chungThuSoDTO = chungThuSoService.update(chungThuSoDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, chungThuSoDTO.getId().toString()))
            .body(chungThuSoDTO);
    }

    /**
     * {@code PATCH  /chung-thu-sos/:id} : Partial updates given fields of an existing chungThuSo, field will ignore if it is null
     *
     * @param id the id of the chungThuSoDTO to save.
     * @param chungThuSoDTO the chungThuSoDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated chungThuSoDTO,
     * or with status {@code 400 (Bad Request)} if the chungThuSoDTO is not valid,
     * or with status {@code 404 (Not Found)} if the chungThuSoDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the chungThuSoDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<ChungThuSoDTO> partialUpdateChungThuSo(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody ChungThuSoDTO chungThuSoDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update ChungThuSo partially : {}, {}", id, chungThuSoDTO);
        if (chungThuSoDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, chungThuSoDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!chungThuSoRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<ChungThuSoDTO> result = chungThuSoService.partialUpdate(chungThuSoDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, chungThuSoDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /chung-thu-sos} : get all the Chung Thu Sos.
     *
     * @param eagerload flag to eager load entities from relationships (This is applicable for many-to-many).
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Chung Thu Sos in body.
     */
    @GetMapping("")
    public List<ChungThuSoDTO> getAllChungThuSos(
        @RequestParam(name = "eagerload", required = false, defaultValue = "true") boolean eagerload
    ) {
        LOG.debug("REST request to get all ChungThuSos");
        return chungThuSoService.findAll();
    }

    /**
     * {@code GET  /chung-thu-sos/:id} : get the "id" chungThuSo.
     *
     * @param id the id of the chungThuSoDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the chungThuSoDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ChungThuSoDTO> getChungThuSo(@PathVariable("id") Long id) {
        LOG.debug("REST request to get ChungThuSo : {}", id);
        Optional<ChungThuSoDTO> chungThuSoDTO = chungThuSoService.findOne(id);
        return ResponseUtil.wrapOrNotFound(chungThuSoDTO);
    }

    /**
     * {@code DELETE  /chung-thu-sos/:id} : delete the "id" chungThuSo.
     *
     * @param id the id of the chungThuSoDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteChungThuSo(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete ChungThuSo : {}", id);
        chungThuSoService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
