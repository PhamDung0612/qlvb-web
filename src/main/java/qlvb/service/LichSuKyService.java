package qlvb.service;

import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import qlvb.domain.LichSuKy;
import qlvb.repository.LichSuKyRepository;
import qlvb.service.dto.LichSuKyDTO;
import qlvb.service.mapper.LichSuKyMapper;

/**
 * Service Implementation for managing {@link qlvb.domain.LichSuKy}.
 */
@Service
@Transactional
public class LichSuKyService {

    private static final Logger LOG = LoggerFactory.getLogger(LichSuKyService.class);

    private final LichSuKyRepository lichSuKyRepository;

    private final LichSuKyMapper lichSuKyMapper;

    public LichSuKyService(LichSuKyRepository lichSuKyRepository, LichSuKyMapper lichSuKyMapper) {
        this.lichSuKyRepository = lichSuKyRepository;
        this.lichSuKyMapper = lichSuKyMapper;
    }

    /**
     * Save a lichSuKy.
     *
     * @param lichSuKyDTO the entity to save.
     * @return the persisted entity.
     */
    public LichSuKyDTO save(LichSuKyDTO lichSuKyDTO) {
        LOG.debug("Request to save LichSuKy : {}", lichSuKyDTO);
        LichSuKy lichSuKy = lichSuKyMapper.toEntity(lichSuKyDTO);
        lichSuKy = lichSuKyRepository.save(lichSuKy);
        return lichSuKyMapper.toDto(lichSuKy);
    }

    /**
     * Update a lichSuKy.
     *
     * @param lichSuKyDTO the entity to save.
     * @return the persisted entity.
     */
    public LichSuKyDTO update(LichSuKyDTO lichSuKyDTO) {
        LOG.debug("Request to update LichSuKy : {}", lichSuKyDTO);
        LichSuKy lichSuKy = lichSuKyMapper.toEntity(lichSuKyDTO);
        lichSuKy = lichSuKyRepository.save(lichSuKy);
        return lichSuKyMapper.toDto(lichSuKy);
    }

    /**
     * Partially update a lichSuKy.
     *
     * @param lichSuKyDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<LichSuKyDTO> partialUpdate(LichSuKyDTO lichSuKyDTO) {
        LOG.debug("Request to partially update LichSuKy : {}", lichSuKyDTO);

        return lichSuKyRepository
            .findById(lichSuKyDTO.getId())
            .map(existingLichSuKy -> {
                lichSuKyMapper.partialUpdate(existingLichSuKy, lichSuKyDTO);

                return existingLichSuKy;
            })
            .map(lichSuKyRepository::save)
            .map(lichSuKyMapper::toDto);
    }

    /**
     * Get all the lichSuKies with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<LichSuKyDTO> findAllWithEagerRelationships(Pageable pageable) {
        return lichSuKyRepository.findAllWithEagerRelationships(pageable).map(lichSuKyMapper::toDto);
    }

    /**
     * Get one lichSuKy by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<LichSuKyDTO> findOne(Long id) {
        LOG.debug("Request to get LichSuKy : {}", id);
        return lichSuKyRepository.findOneWithEagerRelationships(id).map(lichSuKyMapper::toDto);
    }

    /**
     * Delete the lichSuKy by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete LichSuKy : {}", id);
        lichSuKyRepository.deleteById(id);
    }
}
