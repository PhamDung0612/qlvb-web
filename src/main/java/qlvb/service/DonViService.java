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
import qlvb.domain.DonVi;
import qlvb.repository.DonViRepository;
import qlvb.service.dto.DonViDTO;
import qlvb.service.mapper.DonViMapper;

/**
 * Service Implementation for managing {@link qlvb.domain.DonVi}.
 */
@Service
@Transactional
public class DonViService {

    private static final Logger LOG = LoggerFactory.getLogger(DonViService.class);

    private final DonViRepository donViRepository;

    private final DonViMapper donViMapper;

    public DonViService(DonViRepository donViRepository, DonViMapper donViMapper) {
        this.donViRepository = donViRepository;
        this.donViMapper = donViMapper;
    }

    /**
     * Save a donVi.
     *
     * @param donViDTO the entity to save.
     * @return the persisted entity.
     */
    public DonViDTO save(DonViDTO donViDTO) {
        LOG.debug("Request to save DonVi : {}", donViDTO);
        DonVi donVi = donViMapper.toEntity(donViDTO);
        donVi = donViRepository.save(donVi);
        return donViMapper.toDto(donVi);
    }

    /**
     * Update a donVi.
     *
     * @param donViDTO the entity to save.
     * @return the persisted entity.
     */
    public DonViDTO update(DonViDTO donViDTO) {
        LOG.debug("Request to update DonVi : {}", donViDTO);
        DonVi donVi = donViMapper.toEntity(donViDTO);
        donVi = donViRepository.save(donVi);
        return donViMapper.toDto(donVi);
    }

    /**
     * Partially update a donVi.
     *
     * @param donViDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<DonViDTO> partialUpdate(DonViDTO donViDTO) {
        LOG.debug("Request to partially update DonVi : {}", donViDTO);

        return donViRepository
            .findById(donViDTO.getId())
            .map(existingDonVi -> {
                donViMapper.partialUpdate(existingDonVi, donViDTO);

                return existingDonVi;
            })
            .map(donViRepository::save)
            .map(donViMapper::toDto);
    }

    /**
     * Get all the donVis.
     *
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<DonViDTO> findAll() {
        LOG.debug("Request to get all DonVis");
        return donViRepository.findAll().stream().map(donViMapper::toDto).collect(Collectors.toCollection(LinkedList::new));
    }

    /**
     * Get all the donVis with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<DonViDTO> findAllWithEagerRelationships(Pageable pageable) {
        return donViRepository.findAllWithEagerRelationships(pageable).map(donViMapper::toDto);
    }

    /**
     * Get one donVi by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<DonViDTO> findOne(Long id) {
        LOG.debug("Request to get DonVi : {}", id);
        return donViRepository.findOneWithEagerRelationships(id).map(donViMapper::toDto);
    }

    /**
     * Delete the donVi by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete DonVi : {}", id);
        donViRepository.deleteById(id);
    }
}
