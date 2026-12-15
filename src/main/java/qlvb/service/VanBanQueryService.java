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
import qlvb.domain.VanBan;
import qlvb.repository.VanBanRepository;
import qlvb.service.criteria.VanBanCriteria;
import qlvb.service.dto.VanBanDTO;
import qlvb.service.mapper.VanBanMapper;
import tech.jhipster.service.QueryService;

/**
 * Service for executing complex queries for {@link VanBan} entities in the database.
 * The main input is a {@link VanBanCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link VanBanDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class VanBanQueryService extends QueryService<VanBan> {

    private static final Logger LOG = LoggerFactory.getLogger(VanBanQueryService.class);

    private final VanBanRepository vanBanRepository;

    private final VanBanMapper vanBanMapper;

    public VanBanQueryService(VanBanRepository vanBanRepository, VanBanMapper vanBanMapper) {
        this.vanBanRepository = vanBanRepository;
        this.vanBanMapper = vanBanMapper;
    }

    /**
     * Return a {@link Page} of {@link VanBanDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<VanBanDTO> findByCriteria(VanBanCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<VanBan> specification = createSpecification(criteria);
        return vanBanRepository.findAll(specification, page).map(vanBanMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(VanBanCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<VanBan> specification = createSpecification(criteria);
        return vanBanRepository.count(specification);
    }

    /**
     * Function to convert {@link VanBanCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<VanBan> createSpecification(VanBanCriteria criteria) {
        Specification<VanBan> specification = Specification.unrestricted();
        specification = specification.and((root, query, builder) -> {
            if (Long.class != query.getResultType()) {
                root.fetch(VanBan_.donVi, JoinType.LEFT);
                root.fetch(VanBan_.soVanBan, JoinType.LEFT);
                root.fetch(VanBan_.nguoiTao, JoinType.LEFT);
                root.fetch(VanBan_.nguoiXuLy, JoinType.LEFT);
            }
            return null;
        });
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = specification.and(
                Specification.allOf(
                    Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : Specification.unrestricted(),
                    buildRangeSpecification(criteria.getId(), VanBan_.id),
                    buildSpecification(criteria.getHuong(), VanBan_.huong),
                    buildStringSpecification(criteria.getTrichYeu(), VanBan_.trichYeu),
                    buildStringSpecification(criteria.getHinhThuc(), VanBan_.hinhThuc),
                    buildSpecification(criteria.getDoKhan(), VanBan_.doKhan),
                    buildSpecification(criteria.getDoMat(), VanBan_.doMat),
                    buildStringSpecification(criteria.getLinhVuc(), VanBan_.linhVuc),
                    buildRangeSpecification(criteria.getHanXuLy(), VanBan_.hanXuLy),
                    buildRangeSpecification(criteria.getNgayTao(), VanBan_.ngayTao),
                    buildRangeSpecification(criteria.getSo(), VanBan_.so),
                    buildStringSpecification(criteria.getSoKyHieu(), VanBan_.soKyHieu),
                    buildRangeSpecification(criteria.getNgayVanBan(), VanBan_.ngayVanBan),
                    buildSpecification(criteria.getTrangThai(), VanBan_.trangThai),
                    buildStringSpecification(criteria.getLyDoTraLai(), VanBan_.lyDoTraLai),
                    buildStringSpecification(criteria.getCoQuanBanHanh(), VanBan_.coQuanBanHanh),
                    buildRangeSpecification(criteria.getNgayDen(), VanBan_.ngayDen),
                    buildSpecification(criteria.getDonViId(), root -> root.join(VanBan_.donVi, JoinType.LEFT).get(DonVi_.id)),
                    buildSpecification(criteria.getSoVanBanId(), root -> root.join(VanBan_.soVanBan, JoinType.LEFT).get(SoVanBan_.id)),
                    buildSpecification(criteria.getNguoiTaoId(), root -> root.join(VanBan_.nguoiTao, JoinType.LEFT).get(NguoiDung_.id)),
                    buildSpecification(criteria.getNguoiXuLyId(), root -> root.join(VanBan_.nguoiXuLy, JoinType.LEFT).get(NguoiDung_.id))
                )
            );
        }
        return specification;
    }
}
