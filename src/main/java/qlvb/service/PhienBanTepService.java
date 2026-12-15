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
import qlvb.domain.PhienBanTep;
import qlvb.repository.PhienBanTepRepository;
import qlvb.service.dto.PhienBanTepDTO;
import qlvb.service.mapper.PhienBanTepMapper;

/**
 * Service Implementation for managing {@link qlvb.domain.PhienBanTep}.
 */
@Service
@Transactional
public class PhienBanTepService {

    private static final Logger LOG = LoggerFactory.getLogger(PhienBanTepService.class);

    private final PhienBanTepRepository phienBanTepRepository;

    private final PhienBanTepMapper phienBanTepMapper;

    public PhienBanTepService(PhienBanTepRepository phienBanTepRepository, PhienBanTepMapper phienBanTepMapper) {
        this.phienBanTepRepository = phienBanTepRepository;
        this.phienBanTepMapper = phienBanTepMapper;
    }

    /**
     * Save a phienBanTep.
     *
     * @param phienBanTepDTO the entity to save.
     * @return the persisted entity.
     */
    public PhienBanTepDTO save(PhienBanTepDTO phienBanTepDTO) {
        LOG.debug("Request to save PhienBanTep : {}", phienBanTepDTO);
        PhienBanTep phienBanTep = phienBanTepMapper.toEntity(phienBanTepDTO);
        phienBanTep = phienBanTepRepository.save(phienBanTep);
        return phienBanTepMapper.toDto(phienBanTep);
    }

    /**
     * Update a phienBanTep.
     *
     * @param phienBanTepDTO the entity to save.
     * @return the persisted entity.
     */
    public PhienBanTepDTO update(PhienBanTepDTO phienBanTepDTO) {
        LOG.debug("Request to update PhienBanTep : {}", phienBanTepDTO);
        PhienBanTep phienBanTep = phienBanTepMapper.toEntity(phienBanTepDTO);
        phienBanTep = phienBanTepRepository.save(phienBanTep);
        return phienBanTepMapper.toDto(phienBanTep);
    }

    /**
     * Partially update a phienBanTep.
     *
     * @param phienBanTepDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<PhienBanTepDTO> partialUpdate(PhienBanTepDTO phienBanTepDTO) {
        LOG.debug("Request to partially update PhienBanTep : {}", phienBanTepDTO);

        return phienBanTepRepository
            .findById(phienBanTepDTO.getId())
            .map(existingPhienBanTep -> {
                phienBanTepMapper.partialUpdate(existingPhienBanTep, phienBanTepDTO);

                return existingPhienBanTep;
            })
            .map(phienBanTepRepository::save)
            .map(phienBanTepMapper::toDto);
    }

    /**
     * Get all the phienBanTeps.
     *
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<PhienBanTepDTO> findAll() {
        LOG.debug("Request to get all PhienBanTeps");
        return phienBanTepRepository.findAll().stream().map(phienBanTepMapper::toDto).collect(Collectors.toCollection(LinkedList::new));
    }

    /**
     * Get all the phienBanTeps with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<PhienBanTepDTO> findAllWithEagerRelationships(Pageable pageable) {
        return phienBanTepRepository.findAllWithEagerRelationships(pageable).map(phienBanTepMapper::toDto);
    }

    /**
     * Get one phienBanTep by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<PhienBanTepDTO> findOne(Long id) {
        LOG.debug("Request to get PhienBanTep : {}", id);
        return phienBanTepRepository.findOneWithEagerRelationships(id).map(phienBanTepMapper::toDto);
    }

    /**
     * Delete the phienBanTep by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete PhienBanTep : {}", id);
        phienBanTepRepository.deleteById(id);
    }
}
