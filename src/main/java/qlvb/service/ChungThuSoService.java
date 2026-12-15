package qlvb.service;

import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import qlvb.domain.ChungThuSo;
import qlvb.repository.ChungThuSoRepository;
import qlvb.service.dto.ChungThuSoDTO;
import qlvb.service.mapper.ChungThuSoMapper;

/**
 * Service Implementation for managing {@link qlvb.domain.ChungThuSo}.
 */
@Service
@Transactional
public class ChungThuSoService {

    private static final Logger LOG = LoggerFactory.getLogger(ChungThuSoService.class);

    private final ChungThuSoRepository chungThuSoRepository;

    private final ChungThuSoMapper chungThuSoMapper;

    public ChungThuSoService(ChungThuSoRepository chungThuSoRepository, ChungThuSoMapper chungThuSoMapper) {
        this.chungThuSoRepository = chungThuSoRepository;
        this.chungThuSoMapper = chungThuSoMapper;
    }

    /**
     * Save a chungThuSo.
     *
     * @param chungThuSoDTO the entity to save.
     * @return the persisted entity.
     */
    public ChungThuSoDTO save(ChungThuSoDTO chungThuSoDTO) {
        LOG.debug("Request to save ChungThuSo : {}", chungThuSoDTO);
        ChungThuSo chungThuSo = chungThuSoMapper.toEntity(chungThuSoDTO);
        chungThuSo = chungThuSoRepository.save(chungThuSo);
        return chungThuSoMapper.toDto(chungThuSo);
    }

    /**
     * Update a chungThuSo.
     *
     * @param chungThuSoDTO the entity to save.
     * @return the persisted entity.
     */
    public ChungThuSoDTO update(ChungThuSoDTO chungThuSoDTO) {
        LOG.debug("Request to update ChungThuSo : {}", chungThuSoDTO);
        ChungThuSo chungThuSo = chungThuSoMapper.toEntity(chungThuSoDTO);
        chungThuSo = chungThuSoRepository.save(chungThuSo);
        return chungThuSoMapper.toDto(chungThuSo);
    }

    /**
     * Partially update a chungThuSo.
     *
     * @param chungThuSoDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<ChungThuSoDTO> partialUpdate(ChungThuSoDTO chungThuSoDTO) {
        LOG.debug("Request to partially update ChungThuSo : {}", chungThuSoDTO);

        return chungThuSoRepository
            .findById(chungThuSoDTO.getId())
            .map(existingChungThuSo -> {
                chungThuSoMapper.partialUpdate(existingChungThuSo, chungThuSoDTO);

                return existingChungThuSo;
            })
            .map(chungThuSoRepository::save)
            .map(chungThuSoMapper::toDto);
    }

    /**
     * Get all the chungThuSos.
     *
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<ChungThuSoDTO> findAll() {
        LOG.debug("Request to get all ChungThuSos");
        return chungThuSoRepository.findAll().stream().map(chungThuSoMapper::toDto).collect(Collectors.toCollection(LinkedList::new));
    }

    /**
     * Get all the chungThuSos with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<ChungThuSoDTO> findAllWithEagerRelationships(Pageable pageable) {
        return chungThuSoRepository.findAllWithEagerRelationships(pageable).map(chungThuSoMapper::toDto);
    }

    /**
     * Get one chungThuSo by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<ChungThuSoDTO> findOne(Long id) {
        LOG.debug("Request to get ChungThuSo : {}", id);
        return chungThuSoRepository.findOneWithEagerRelationships(id).map(chungThuSoMapper::toDto);
    }

    /**
     * Delete the chungThuSo by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete ChungThuSo : {}", id);
        chungThuSoRepository.deleteById(id);
    }
}
