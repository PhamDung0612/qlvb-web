package qlvb.service;

import jakarta.persistence.criteria.JoinType;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import qlvb.domain.*; // for static metamodels
import qlvb.domain.DonViNhan;
import qlvb.repository.DonViNhanRepository;
import qlvb.service.criteria.DonViNhanCriteria;
import qlvb.service.dto.DonViNhanDTO;
import qlvb.service.mapper.DonViNhanMapper;
import tech.jhipster.service.QueryService;

/**
 * Service for executing complex queries for {@link DonViNhan} entities in the database.
 * The main input is a {@link DonViNhanCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link List} of {@link DonViNhanDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class DonViNhanQueryService extends QueryService<DonViNhan> {

    private static final Logger LOG = LoggerFactory.getLogger(DonViNhanQueryService.class);

    private final DonViNhanRepository donViNhanRepository;

    private final DonViNhanMapper donViNhanMapper;

    public DonViNhanQueryService(DonViNhanRepository donViNhanRepository, DonViNhanMapper donViNhanMapper) {
        this.donViNhanRepository = donViNhanRepository;
        this.donViNhanMapper = donViNhanMapper;
    }

    /**
     * Return a {@link List} of {@link DonViNhanDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public List<DonViNhanDTO> findByCriteria(DonViNhanCriteria criteria) {
        LOG.debug("find by criteria : {}", criteria);
        final Specification<DonViNhan> specification = createSpecification(criteria);
        return donViNhanMapper.toDto(donViNhanRepository.findAll(specification));
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(DonViNhanCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<DonViNhan> specification = createSpecification(criteria);
        return donViNhanRepository.count(specification);
    }

    /**
     * Function to convert {@link DonViNhanCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<DonViNhan> createSpecification(DonViNhanCriteria criteria) {
        Specification<DonViNhan> specification = Specification.unrestricted();
        specification = specification.and((root, query, builder) -> {
            if (Long.class != query.getResultType()) {
                root.fetch(DonViNhan_.vanBanDi, JoinType.LEFT);
                root.fetch(DonViNhan_.donVi, JoinType.LEFT);
                root.fetch(DonViNhan_.vanBanDen, JoinType.LEFT);
            }
            return null;
        });
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = specification.and(
                Specification.allOf(
                    Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : Specification.unrestricted(),
                    buildRangeSpecification(criteria.getId(), DonViNhan_.id),
                    buildSpecification(criteria.getTrangThai(), DonViNhan_.trangThai),
                    buildRangeSpecification(criteria.getNgayGui(), DonViNhan_.ngayGui),
                    buildRangeSpecification(criteria.getNgayNhan(), DonViNhan_.ngayNhan),
                    buildSpecification(criteria.getKetQuaKiemTra(), DonViNhan_.ketQuaKiemTra),
                    buildStringSpecification(criteria.getGhiChu(), DonViNhan_.ghiChu),
                    buildSpecification(criteria.getVanBanDiId(), root -> root.join(DonViNhan_.vanBanDi, JoinType.LEFT).get(VanBan_.id)),
                    buildSpecification(criteria.getDonViId(), root -> root.join(DonViNhan_.donVi, JoinType.LEFT).get(DonVi_.id)),
                    buildSpecification(criteria.getVanBanDenId(), root -> root.join(DonViNhan_.vanBanDen, JoinType.LEFT).get(VanBan_.id))
                )
            );
        }
        return specification;
    }
}
