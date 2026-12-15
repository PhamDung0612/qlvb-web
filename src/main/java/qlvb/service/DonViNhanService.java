package qlvb.service;

import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import qlvb.domain.DonViNhan;
import qlvb.repository.DonViNhanRepository;
import qlvb.service.dto.DonViNhanDTO;
import qlvb.service.mapper.DonViNhanMapper;

/**
 * Service Implementation for managing {@link qlvb.domain.DonViNhan}.
 */
@Service
@Transactional
public class DonViNhanService {

    private static final Logger LOG = LoggerFactory.getLogger(DonViNhanService.class);

    private final DonViNhanRepository donViNhanRepository;

    private final DonViNhanMapper donViNhanMapper;

    public DonViNhanService(DonViNhanRepository donViNhanRepository, DonViNhanMapper donViNhanMapper) {
        this.donViNhanRepository = donViNhanRepository;
        this.donViNhanMapper = donViNhanMapper;
    }

    /**
     * Save a donViNhan.
     *
     * @param donViNhanDTO the entity to save.
     * @return the persisted entity.
     */
    public DonViNhanDTO save(DonViNhanDTO donViNhanDTO) {
        LOG.debug("Request to save DonViNhan : {}", donViNhanDTO);
        DonViNhan donViNhan = donViNhanMapper.toEntity(donViNhanDTO);
        donViNhan = donViNhanRepository.save(donViNhan);
        return donViNhanMapper.toDto(donViNhan);
    }

    /**
     * Update a donViNhan.
     *
     * @param donViNhanDTO the entity to save.
     * @return the persisted entity.
     */
    public DonViNhanDTO update(DonViNhanDTO donViNhanDTO) {
        LOG.debug("Request to update DonViNhan : {}", donViNhanDTO);
        DonViNhan donViNhan = donViNhanMapper.toEntity(donViNhanDTO);
        donViNhan = donViNhanRepository.save(donViNhan);
        return donViNhanMapper.toDto(donViNhan);
    }

    /**
     * Partially update a donViNhan.
     *
     * @param donViNhanDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<DonViNhanDTO> partialUpdate(DonViNhanDTO donViNhanDTO) {
        LOG.debug("Request to partially update DonViNhan : {}", donViNhanDTO);

        return donViNhanRepository
            .findById(donViNhanDTO.getId())
            .map(existingDonViNhan -> {
                donViNhanMapper.partialUpdate(existingDonViNhan, donViNhanDTO);

                return existingDonViNhan;
            })
            .map(donViNhanRepository::save)
            .map(donViNhanMapper::toDto);
    }

    /**
     * Get all the donViNhans with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<DonViNhanDTO> findAllWithEagerRelationships(Pageable pageable) {
        return donViNhanRepository.findAllWithEagerRelationships(pageable).map(donViNhanMapper::toDto);
    }

    /**
     * Get one donViNhan by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<DonViNhanDTO> findOne(Long id) {
        LOG.debug("Request to get DonViNhan : {}", id);
        return donViNhanRepository.findOneWithEagerRelationships(id).map(donViNhanMapper::toDto);
    }

    /**
     * Delete the donViNhan by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete DonViNhan : {}", id);
        donViNhanRepository.deleteById(id);
    }
}
