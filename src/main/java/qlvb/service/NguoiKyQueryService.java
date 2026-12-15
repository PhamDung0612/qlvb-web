package qlvb.service;

import jakarta.persistence.criteria.JoinType;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import qlvb.domain.*; // for static metamodels
import qlvb.domain.NguoiKy;
import qlvb.repository.NguoiKyRepository;
import qlvb.service.criteria.NguoiKyCriteria;
import qlvb.service.dto.NguoiKyDTO;
import qlvb.service.mapper.NguoiKyMapper;
import tech.jhipster.service.QueryService;

/**
 * Service for executing complex queries for {@link NguoiKy} entities in the database.
 * The main input is a {@link NguoiKyCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link List} of {@link NguoiKyDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class NguoiKyQueryService extends QueryService<NguoiKy> {

    private static final Logger LOG = LoggerFactory.getLogger(NguoiKyQueryService.class);

    private final NguoiKyRepository nguoiKyRepository;

    private final NguoiKyMapper nguoiKyMapper;

    public NguoiKyQueryService(NguoiKyRepository nguoiKyRepository, NguoiKyMapper nguoiKyMapper) {
        this.nguoiKyRepository = nguoiKyRepository;
        this.nguoiKyMapper = nguoiKyMapper;
    }

    /**
     * Return a {@link List} of {@link NguoiKyDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public List<NguoiKyDTO> findByCriteria(NguoiKyCriteria criteria) {
        LOG.debug("find by criteria : {}", criteria);
        final Specification<NguoiKy> specification = createSpecification(criteria);
        return nguoiKyMapper.toDto(nguoiKyRepository.findAll(specification));
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(NguoiKyCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<NguoiKy> specification = createSpecification(criteria);
        return nguoiKyRepository.count(specification);
    }

    /**
     * Function to convert {@link NguoiKyCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<NguoiKy> createSpecification(NguoiKyCriteria criteria) {
        Specification<NguoiKy> specification = Specification.unrestricted();
        specification = specification.and((root, query, builder) -> {
            if (Long.class != query.getResultType()) {
                root.fetch(NguoiKy_.tepVanBan, JoinType.LEFT);
                root.fetch(NguoiKy_.nguoiDung, JoinType.LEFT);
            }
            return null;
        });
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = specification.and(
                Specification.allOf(
                    Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : Specification.unrestricted(),
                    buildRangeSpecification(criteria.getId(), NguoiKy_.id),
                    buildSpecification(criteria.getLoaiKy(), NguoiKy_.loaiKy),
                    buildRangeSpecification(criteria.getThuTu(), NguoiKy_.thuTu),
                    buildSpecification(criteria.getDaKy(), NguoiKy_.daKy),
                    buildRangeSpecification(criteria.getThoiGianThietLap(), NguoiKy_.thoiGianThietLap),
                    buildRangeSpecification(criteria.getThoiGianKy(), NguoiKy_.thoiGianKy),
                    buildSpecification(criteria.getTepVanBanId(), root -> root.join(NguoiKy_.tepVanBan, JoinType.LEFT).get(TepVanBan_.id)),
                    buildSpecification(criteria.getNguoiDungId(), root -> root.join(NguoiKy_.nguoiDung, JoinType.LEFT).get(NguoiDung_.id))
                )
            );
        }
        return specification;
    }
}
