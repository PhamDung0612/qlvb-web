package qlvb.service;

import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import qlvb.domain.ChucVu;
import qlvb.repository.ChucVuRepository;
import qlvb.service.dto.ChucVuDTO;
import qlvb.service.mapper.ChucVuMapper;

/**
 * Service Implementation for managing {@link qlvb.domain.ChucVu}.
 */
@Service
@Transactional
public class ChucVuService {

    private static final Logger LOG = LoggerFactory.getLogger(ChucVuService.class);

    private final ChucVuRepository chucVuRepository;

    private final ChucVuMapper chucVuMapper;

    public ChucVuService(ChucVuRepository chucVuRepository, ChucVuMapper chucVuMapper) {
        this.chucVuRepository = chucVuRepository;
        this.chucVuMapper = chucVuMapper;
    }

    /**
     * Save a chucVu.
     *
     * @param chucVuDTO the entity to save.
     * @return the persisted entity.
     */
    public ChucVuDTO save(ChucVuDTO chucVuDTO) {
        LOG.debug("Request to save ChucVu : {}", chucVuDTO);
        ChucVu chucVu = chucVuMapper.toEntity(chucVuDTO);
        chucVu = chucVuRepository.save(chucVu);
        return chucVuMapper.toDto(chucVu);
    }

    /**
     * Update a chucVu.
     *
     * @param chucVuDTO the entity to save.
     * @return the persisted entity.
     */
    public ChucVuDTO update(ChucVuDTO chucVuDTO) {
        LOG.debug("Request to update ChucVu : {}", chucVuDTO);
        ChucVu chucVu = chucVuMapper.toEntity(chucVuDTO);
        chucVu = chucVuRepository.save(chucVu);
        return chucVuMapper.toDto(chucVu);
    }

    /**
     * Partially update a chucVu.
     *
     * @param chucVuDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<ChucVuDTO> partialUpdate(ChucVuDTO chucVuDTO) {
        LOG.debug("Request to partially update ChucVu : {}", chucVuDTO);

        return chucVuRepository
            .findById(chucVuDTO.getId())
            .map(existingChucVu -> {
                chucVuMapper.partialUpdate(existingChucVu, chucVuDTO);

                return existingChucVu;
            })
            .map(chucVuRepository::save)
            .map(chucVuMapper::toDto);
    }

    /**
     * Get all the chucVus.
     *
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<ChucVuDTO> findAll() {
        LOG.debug("Request to get all ChucVus");
        return chucVuRepository.findAll().stream().map(chucVuMapper::toDto).collect(Collectors.toCollection(LinkedList::new));
    }

    /**
     * Get one chucVu by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<ChucVuDTO> findOne(Long id) {
        LOG.debug("Request to get ChucVu : {}", id);
        return chucVuRepository.findById(id).map(chucVuMapper::toDto);
    }

    /**
     * Delete the chucVu by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete ChucVu : {}", id);
        chucVuRepository.deleteById(id);
    }
}
