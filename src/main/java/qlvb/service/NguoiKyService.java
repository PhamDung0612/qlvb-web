package qlvb.service;

import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import qlvb.domain.NguoiKy;
import qlvb.repository.NguoiKyRepository;
import qlvb.service.dto.NguoiKyDTO;
import qlvb.service.mapper.NguoiKyMapper;

/**
 * Service Implementation for managing {@link qlvb.domain.NguoiKy}.
 */
@Service
@Transactional
public class NguoiKyService {

    private static final Logger LOG = LoggerFactory.getLogger(NguoiKyService.class);

    private final NguoiKyRepository nguoiKyRepository;

    private final NguoiKyMapper nguoiKyMapper;

    public NguoiKyService(NguoiKyRepository nguoiKyRepository, NguoiKyMapper nguoiKyMapper) {
        this.nguoiKyRepository = nguoiKyRepository;
        this.nguoiKyMapper = nguoiKyMapper;
    }

    /**
     * Save a nguoiKy.
     *
     * @param nguoiKyDTO the entity to save.
     * @return the persisted entity.
     */
    public NguoiKyDTO save(NguoiKyDTO nguoiKyDTO) {
        LOG.debug("Request to save NguoiKy : {}", nguoiKyDTO);
        NguoiKy nguoiKy = nguoiKyMapper.toEntity(nguoiKyDTO);
        nguoiKy = nguoiKyRepository.save(nguoiKy);
        return nguoiKyMapper.toDto(nguoiKy);
    }

    /**
     * Update a nguoiKy.
     *
     * @param nguoiKyDTO the entity to save.
     * @return the persisted entity.
     */
    public NguoiKyDTO update(NguoiKyDTO nguoiKyDTO) {
        LOG.debug("Request to update NguoiKy : {}", nguoiKyDTO);
        NguoiKy nguoiKy = nguoiKyMapper.toEntity(nguoiKyDTO);
        nguoiKy = nguoiKyRepository.save(nguoiKy);
        return nguoiKyMapper.toDto(nguoiKy);
    }

    /**
     * Partially update a nguoiKy.
     *
     * @param nguoiKyDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<NguoiKyDTO> partialUpdate(NguoiKyDTO nguoiKyDTO) {
        LOG.debug("Request to partially update NguoiKy : {}", nguoiKyDTO);

        return nguoiKyRepository
            .findById(nguoiKyDTO.getId())
            .map(existingNguoiKy -> {
                nguoiKyMapper.partialUpdate(existingNguoiKy, nguoiKyDTO);

                return existingNguoiKy;
            })
            .map(nguoiKyRepository::save)
            .map(nguoiKyMapper::toDto);
    }

    /**
     * Get all the nguoiKies with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<NguoiKyDTO> findAllWithEagerRelationships(Pageable pageable) {
        return nguoiKyRepository.findAllWithEagerRelationships(pageable).map(nguoiKyMapper::toDto);
    }

    /**
     * Get one nguoiKy by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<NguoiKyDTO> findOne(Long id) {
        LOG.debug("Request to get NguoiKy : {}", id);
        return nguoiKyRepository.findOneWithEagerRelationships(id).map(nguoiKyMapper::toDto);
    }

    /**
     * Delete the nguoiKy by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete NguoiKy : {}", id);
        nguoiKyRepository.deleteById(id);
    }
}
