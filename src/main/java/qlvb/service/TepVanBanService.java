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
import qlvb.domain.TepVanBan;
import qlvb.repository.TepVanBanRepository;
import qlvb.service.dto.TepVanBanDTO;
import qlvb.service.mapper.TepVanBanMapper;

/**
 * Service Implementation for managing {@link qlvb.domain.TepVanBan}.
 */
@Service
@Transactional
public class TepVanBanService {

    private static final Logger LOG = LoggerFactory.getLogger(TepVanBanService.class);

    private final TepVanBanRepository tepVanBanRepository;

    private final TepVanBanMapper tepVanBanMapper;

    public TepVanBanService(TepVanBanRepository tepVanBanRepository, TepVanBanMapper tepVanBanMapper) {
        this.tepVanBanRepository = tepVanBanRepository;
        this.tepVanBanMapper = tepVanBanMapper;
    }

    /**
     * Save a tepVanBan.
     *
     * @param tepVanBanDTO the entity to save.
     * @return the persisted entity.
     */
    public TepVanBanDTO save(TepVanBanDTO tepVanBanDTO) {
        LOG.debug("Request to save TepVanBan : {}", tepVanBanDTO);
        TepVanBan tepVanBan = tepVanBanMapper.toEntity(tepVanBanDTO);
        tepVanBan = tepVanBanRepository.save(tepVanBan);
        return tepVanBanMapper.toDto(tepVanBan);
    }

    /**
     * Update a tepVanBan.
     *
     * @param tepVanBanDTO the entity to save.
     * @return the persisted entity.
     */
    public TepVanBanDTO update(TepVanBanDTO tepVanBanDTO) {
        LOG.debug("Request to update TepVanBan : {}", tepVanBanDTO);
        TepVanBan tepVanBan = tepVanBanMapper.toEntity(tepVanBanDTO);
        tepVanBan = tepVanBanRepository.save(tepVanBan);
        return tepVanBanMapper.toDto(tepVanBan);
    }

    /**
     * Partially update a tepVanBan.
     *
     * @param tepVanBanDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<TepVanBanDTO> partialUpdate(TepVanBanDTO tepVanBanDTO) {
        LOG.debug("Request to partially update TepVanBan : {}", tepVanBanDTO);

        return tepVanBanRepository
            .findById(tepVanBanDTO.getId())
            .map(existingTepVanBan -> {
                tepVanBanMapper.partialUpdate(existingTepVanBan, tepVanBanDTO);

                return existingTepVanBan;
            })
            .map(tepVanBanRepository::save)
            .map(tepVanBanMapper::toDto);
    }

    /**
     * Get all the tepVanBans.
     *
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<TepVanBanDTO> findAll() {
        LOG.debug("Request to get all TepVanBans");
        return tepVanBanRepository.findAll().stream().map(tepVanBanMapper::toDto).collect(Collectors.toCollection(LinkedList::new));
    }

    /**
     * Get all the tepVanBans with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<TepVanBanDTO> findAllWithEagerRelationships(Pageable pageable) {
        return tepVanBanRepository.findAllWithEagerRelationships(pageable).map(tepVanBanMapper::toDto);
    }

    /**
     * Get one tepVanBan by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<TepVanBanDTO> findOne(Long id) {
        LOG.debug("Request to get TepVanBan : {}", id);
        return tepVanBanRepository.findOneWithEagerRelationships(id).map(tepVanBanMapper::toDto);
    }

    /**
     * Delete the tepVanBan by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete TepVanBan : {}", id);
        tepVanBanRepository.deleteById(id);
    }
}
