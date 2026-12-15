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
import qlvb.domain.LuanChuyen;
import qlvb.repository.LuanChuyenRepository;
import qlvb.service.dto.LuanChuyenDTO;
import qlvb.service.mapper.LuanChuyenMapper;

/**
 * Service Implementation for managing {@link qlvb.domain.LuanChuyen}.
 */
@Service
@Transactional
public class LuanChuyenService {

    private static final Logger LOG = LoggerFactory.getLogger(LuanChuyenService.class);

    private final LuanChuyenRepository luanChuyenRepository;

    private final LuanChuyenMapper luanChuyenMapper;

    public LuanChuyenService(LuanChuyenRepository luanChuyenRepository, LuanChuyenMapper luanChuyenMapper) {
        this.luanChuyenRepository = luanChuyenRepository;
        this.luanChuyenMapper = luanChuyenMapper;
    }

    /**
     * Save a luanChuyen.
     *
     * @param luanChuyenDTO the entity to save.
     * @return the persisted entity.
     */
    public LuanChuyenDTO save(LuanChuyenDTO luanChuyenDTO) {
        LOG.debug("Request to save LuanChuyen : {}", luanChuyenDTO);
        LuanChuyen luanChuyen = luanChuyenMapper.toEntity(luanChuyenDTO);
        luanChuyen = luanChuyenRepository.save(luanChuyen);
        return luanChuyenMapper.toDto(luanChuyen);
    }

    /**
     * Update a luanChuyen.
     *
     * @param luanChuyenDTO the entity to save.
     * @return the persisted entity.
     */
    public LuanChuyenDTO update(LuanChuyenDTO luanChuyenDTO) {
        LOG.debug("Request to update LuanChuyen : {}", luanChuyenDTO);
        LuanChuyen luanChuyen = luanChuyenMapper.toEntity(luanChuyenDTO);
        luanChuyen = luanChuyenRepository.save(luanChuyen);
        return luanChuyenMapper.toDto(luanChuyen);
    }

    /**
     * Partially update a luanChuyen.
     *
     * @param luanChuyenDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<LuanChuyenDTO> partialUpdate(LuanChuyenDTO luanChuyenDTO) {
        LOG.debug("Request to partially update LuanChuyen : {}", luanChuyenDTO);

        return luanChuyenRepository
            .findById(luanChuyenDTO.getId())
            .map(existingLuanChuyen -> {
                luanChuyenMapper.partialUpdate(existingLuanChuyen, luanChuyenDTO);

                return existingLuanChuyen;
            })
            .map(luanChuyenRepository::save)
            .map(luanChuyenMapper::toDto);
    }

    /**
     * Get all the luanChuyens.
     *
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<LuanChuyenDTO> findAll() {
        LOG.debug("Request to get all LuanChuyens");
        return luanChuyenRepository.findAll().stream().map(luanChuyenMapper::toDto).collect(Collectors.toCollection(LinkedList::new));
    }

    /**
     * Get all the luanChuyens with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<LuanChuyenDTO> findAllWithEagerRelationships(Pageable pageable) {
        return luanChuyenRepository.findAllWithEagerRelationships(pageable).map(luanChuyenMapper::toDto);
    }

    /**
     * Get one luanChuyen by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<LuanChuyenDTO> findOne(Long id) {
        LOG.debug("Request to get LuanChuyen : {}", id);
        return luanChuyenRepository.findOneWithEagerRelationships(id).map(luanChuyenMapper::toDto);
    }

    /**
     * Delete the luanChuyen by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete LuanChuyen : {}", id);
        luanChuyenRepository.deleteById(id);
    }
}
