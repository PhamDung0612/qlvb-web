package qlvb.service;

import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import qlvb.domain.VanBan;
import qlvb.repository.VanBanRepository;
import qlvb.service.dto.VanBanDTO;
import qlvb.service.mapper.VanBanMapper;

/**
 * Service Implementation for managing {@link qlvb.domain.VanBan}.
 */
@Service
@Transactional
public class VanBanService {

    private static final Logger LOG = LoggerFactory.getLogger(VanBanService.class);

    private final VanBanRepository vanBanRepository;

    private final VanBanMapper vanBanMapper;

    public VanBanService(VanBanRepository vanBanRepository, VanBanMapper vanBanMapper) {
        this.vanBanRepository = vanBanRepository;
        this.vanBanMapper = vanBanMapper;
    }

    /**
     * Save a vanBan.
     *
     * @param vanBanDTO the entity to save.
     * @return the persisted entity.
     */
    public VanBanDTO save(VanBanDTO vanBanDTO) {
        LOG.debug("Request to save VanBan : {}", vanBanDTO);
        VanBan vanBan = vanBanMapper.toEntity(vanBanDTO);
        vanBan = vanBanRepository.save(vanBan);
        return vanBanMapper.toDto(vanBan);
    }

    /**
     * Update a vanBan.
     *
     * @param vanBanDTO the entity to save.
     * @return the persisted entity.
     */
    public VanBanDTO update(VanBanDTO vanBanDTO) {
        LOG.debug("Request to update VanBan : {}", vanBanDTO);
        VanBan vanBan = vanBanMapper.toEntity(vanBanDTO);
        vanBan = vanBanRepository.save(vanBan);
        return vanBanMapper.toDto(vanBan);
    }

    /**
     * Partially update a vanBan.
     *
     * @param vanBanDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<VanBanDTO> partialUpdate(VanBanDTO vanBanDTO) {
        LOG.debug("Request to partially update VanBan : {}", vanBanDTO);

        return vanBanRepository
            .findById(vanBanDTO.getId())
            .map(existingVanBan -> {
                vanBanMapper.partialUpdate(existingVanBan, vanBanDTO);

                return existingVanBan;
            })
            .map(vanBanRepository::save)
            .map(vanBanMapper::toDto);
    }

    /**
     * Get all the vanBans with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<VanBanDTO> findAllWithEagerRelationships(Pageable pageable) {
        return vanBanRepository.findAllWithEagerRelationships(pageable).map(vanBanMapper::toDto);
    }

    /**
     * Get one vanBan by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<VanBanDTO> findOne(Long id) {
        LOG.debug("Request to get VanBan : {}", id);
        return vanBanRepository.findOneWithEagerRelationships(id).map(vanBanMapper::toDto);
    }

    /**
     * Delete the vanBan by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete VanBan : {}", id);
        vanBanRepository.deleteById(id);
    }
}
