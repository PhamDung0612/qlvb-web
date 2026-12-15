package qlvb.service;

import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import qlvb.domain.NguoiDung;
import qlvb.repository.NguoiDungRepository;
import qlvb.service.dto.NguoiDungDTO;
import qlvb.service.mapper.NguoiDungMapper;

/**
 * Service Implementation for managing {@link qlvb.domain.NguoiDung}.
 */
@Service
@Transactional
public class NguoiDungService {

    private static final Logger LOG = LoggerFactory.getLogger(NguoiDungService.class);

    private final NguoiDungRepository nguoiDungRepository;

    private final NguoiDungMapper nguoiDungMapper;

    public NguoiDungService(NguoiDungRepository nguoiDungRepository, NguoiDungMapper nguoiDungMapper) {
        this.nguoiDungRepository = nguoiDungRepository;
        this.nguoiDungMapper = nguoiDungMapper;
    }

    /**
     * Save a nguoiDung.
     *
     * @param nguoiDungDTO the entity to save.
     * @return the persisted entity.
     */
    public NguoiDungDTO save(NguoiDungDTO nguoiDungDTO) {
        LOG.debug("Request to save NguoiDung : {}", nguoiDungDTO);
        NguoiDung nguoiDung = nguoiDungMapper.toEntity(nguoiDungDTO);
        nguoiDung = nguoiDungRepository.save(nguoiDung);
        return nguoiDungMapper.toDto(nguoiDung);
    }

    /**
     * Update a nguoiDung.
     *
     * @param nguoiDungDTO the entity to save.
     * @return the persisted entity.
     */
    public NguoiDungDTO update(NguoiDungDTO nguoiDungDTO) {
        LOG.debug("Request to update NguoiDung : {}", nguoiDungDTO);
        NguoiDung nguoiDung = nguoiDungMapper.toEntity(nguoiDungDTO);
        nguoiDung = nguoiDungRepository.save(nguoiDung);
        return nguoiDungMapper.toDto(nguoiDung);
    }

    /**
     * Partially update a nguoiDung.
     *
     * @param nguoiDungDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<NguoiDungDTO> partialUpdate(NguoiDungDTO nguoiDungDTO) {
        LOG.debug("Request to partially update NguoiDung : {}", nguoiDungDTO);

        return nguoiDungRepository
            .findById(nguoiDungDTO.getId())
            .map(existingNguoiDung -> {
                nguoiDungMapper.partialUpdate(existingNguoiDung, nguoiDungDTO);

                return existingNguoiDung;
            })
            .map(nguoiDungRepository::save)
            .map(nguoiDungMapper::toDto);
    }

    /**
     * Get all the nguoiDungs.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<NguoiDungDTO> findAll(Pageable pageable) {
        LOG.debug("Request to get all NguoiDungs");
        return nguoiDungRepository.findAll(pageable).map(nguoiDungMapper::toDto);
    }

    /**
     * Get all the nguoiDungs with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<NguoiDungDTO> findAllWithEagerRelationships(Pageable pageable) {
        return nguoiDungRepository.findAllWithEagerRelationships(pageable).map(nguoiDungMapper::toDto);
    }

    /**
     * Get one nguoiDung by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<NguoiDungDTO> findOne(Long id) {
        LOG.debug("Request to get NguoiDung : {}", id);
        return nguoiDungRepository.findOneWithEagerRelationships(id).map(nguoiDungMapper::toDto);
    }

    /**
     * Delete the nguoiDung by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete NguoiDung : {}", id);
        nguoiDungRepository.deleteById(id);
    }
}
