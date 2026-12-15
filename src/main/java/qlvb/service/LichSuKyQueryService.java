package qlvb.service;

import jakarta.persistence.criteria.JoinType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import qlvb.domain.*; // for static metamodels
import qlvb.domain.LichSuKy;
import qlvb.repository.LichSuKyRepository;
import qlvb.service.criteria.LichSuKyCriteria;
import qlvb.service.dto.LichSuKyDTO;
import qlvb.service.mapper.LichSuKyMapper;
import tech.jhipster.service.QueryService;

/**
 * Service for executing complex queries for {@link LichSuKy} entities in the database.
 * The main input is a {@link LichSuKyCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link LichSuKyDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class LichSuKyQueryService extends QueryService<LichSuKy> {

    private static final Logger LOG = LoggerFactory.getLogger(LichSuKyQueryService.class);

    private final LichSuKyRepository lichSuKyRepository;

    private final LichSuKyMapper lichSuKyMapper;

    public LichSuKyQueryService(LichSuKyRepository lichSuKyRepository, LichSuKyMapper lichSuKyMapper) {
        this.lichSuKyRepository = lichSuKyRepository;
        this.lichSuKyMapper = lichSuKyMapper;
    }

    /**
     * Return a {@link Page} of {@link LichSuKyDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<LichSuKyDTO> findByCriteria(LichSuKyCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<LichSuKy> specification = createSpecification(criteria);
        return lichSuKyRepository.findAll(specification, page).map(lichSuKyMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(LichSuKyCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<LichSuKy> specification = createSpecification(criteria);
        return lichSuKyRepository.count(specification);
    }

    /**
     * Function to convert {@link LichSuKyCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<LichSuKy> createSpecification(LichSuKyCriteria criteria) {
        Specification<LichSuKy> specification = Specification.unrestricted();
        specification = specification.and((root, query, builder) -> {
            if (Long.class != query.getResultType()) {
                root.fetch(LichSuKy_.tepVanBan, JoinType.LEFT);
                root.fetch(LichSuKy_.nguoiDung, JoinType.LEFT);
                root.fetch(LichSuKy_.chungThuSo, JoinType.LEFT);
            }
            return null;
        });
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = specification.and(
                Specification.allOf(
                    Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : Specification.unrestricted(),
                    buildRangeSpecification(criteria.getId(), LichSuKy_.id),
                    buildSpecification(criteria.getLoaiKy(), LichSuKy_.loaiKy),
                    buildRangeSpecification(criteria.getThoiGian(), LichSuKy_.thoiGian),
                    buildStringSpecification(criteria.getMaBamTruoc(), LichSuKy_.maBamTruoc),
                    buildStringSpecification(criteria.getMaBamSau(), LichSuKy_.maBamSau),
                    buildSpecification(criteria.getKetQua(), LichSuKy_.ketQua),
                    buildStringSpecification(criteria.getThongBao(), LichSuKy_.thongBao),
                    buildSpecification(criteria.getTepVanBanId(), root -> root.join(LichSuKy_.tepVanBan, JoinType.LEFT).get(TepVanBan_.id)),
                    buildSpecification(criteria.getNguoiDungId(), root -> root.join(LichSuKy_.nguoiDung, JoinType.LEFT).get(NguoiDung_.id)),
                    buildSpecification(criteria.getChungThuSoId(), root ->
                        root.join(LichSuKy_.chungThuSo, JoinType.LEFT).get(ChungThuSo_.id)
                    )
                )
            );
        }
        return specification;
    }
}
