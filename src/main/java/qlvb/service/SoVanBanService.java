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
import qlvb.domain.SoVanBan;
import qlvb.repository.SoVanBanRepository;
import qlvb.service.dto.SoVanBanDTO;
import qlvb.service.mapper.SoVanBanMapper;

/**
 * Service Implementation for managing {@link qlvb.domain.SoVanBan}.
 */
@Service
@Transactional
public class SoVanBanService {

    private static final Logger LOG = LoggerFactory.getLogger(SoVanBanService.class);

    private final SoVanBanRepository soVanBanRepository;

    private final SoVanBanMapper soVanBanMapper;

    public SoVanBanService(SoVanBanRepository soVanBanRepository, SoVanBanMapper soVanBanMapper) {
        this.soVanBanRepository = soVanBanRepository;
        this.soVanBanMapper = soVanBanMapper;
    }

    /**
     * Save a soVanBan.
     *
     * @param soVanBanDTO the entity to save.
     * @return the persisted entity.
     */
    public SoVanBanDTO save(SoVanBanDTO soVanBanDTO) {
        LOG.debug("Request to save SoVanBan : {}", soVanBanDTO);
        SoVanBan soVanBan = soVanBanMapper.toEntity(soVanBanDTO);
        soVanBan = soVanBanRepository.save(soVanBan);
        return soVanBanMapper.toDto(soVanBan);
    }

    /**
     * Update a soVanBan.
     *
     * @param soVanBanDTO the entity to save.
     * @return the persisted entity.
     */
    public SoVanBanDTO update(SoVanBanDTO soVanBanDTO) {
        LOG.debug("Request to update SoVanBan : {}", soVanBanDTO);
        SoVanBan soVanBan = soVanBanMapper.toEntity(soVanBanDTO);
        soVanBan = soVanBanRepository.save(soVanBan);
        return soVanBanMapper.toDto(soVanBan);
    }

    /**
     * Partially update a soVanBan.
     *
     * @param soVanBanDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<SoVanBanDTO> partialUpdate(SoVanBanDTO soVanBanDTO) {
        LOG.debug("Request to partially update SoVanBan : {}", soVanBanDTO);

        return soVanBanRepository
            .findById(soVanBanDTO.getId())
            .map(existingSoVanBan -> {
                soVanBanMapper.partialUpdate(existingSoVanBan, soVanBanDTO);

                return existingSoVanBan;
            })
            .map(soVanBanRepository::save)
            .map(soVanBanMapper::toDto);
    }

    /**
     * Get all the soVanBans.
     *
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<SoVanBanDTO> findAll() {
        LOG.debug("Request to get all SoVanBans");
        return soVanBanRepository.findAll().stream().map(soVanBanMapper::toDto).collect(Collectors.toCollection(LinkedList::new));
    }

    /**
     * Get all the soVanBans with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<SoVanBanDTO> findAllWithEagerRelationships(Pageable pageable) {
        return soVanBanRepository.findAllWithEagerRelationships(pageable).map(soVanBanMapper::toDto);
    }

    /**
     * Get one soVanBan by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<SoVanBanDTO> findOne(Long id) {
        LOG.debug("Request to get SoVanBan : {}", id);
        return soVanBanRepository.findOneWithEagerRelationships(id).map(soVanBanMapper::toDto);
    }

    /**
     * Delete the soVanBan by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete SoVanBan : {}", id);
        soVanBanRepository.deleteById(id);
    }
}
