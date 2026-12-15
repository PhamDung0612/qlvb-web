package qlvb.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import qlvb.domain.DonViNhan;

/**
 * Spring Data JPA repository for the DonViNhan entity.
 */
@Repository
public interface DonViNhanRepository extends JpaRepository<DonViNhan, Long>, JpaSpecificationExecutor<DonViNhan> {
    default Optional<DonViNhan> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<DonViNhan> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<DonViNhan> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select donViNhan from DonViNhan donViNhan left join fetch donViNhan.vanBanDi left join fetch donViNhan.donVi left join fetch donViNhan.vanBanDen",
        countQuery = "select count(donViNhan) from DonViNhan donViNhan"
    )
    Page<DonViNhan> findAllWithToOneRelationships(Pageable pageable);

    @Query(
        "select donViNhan from DonViNhan donViNhan left join fetch donViNhan.vanBanDi left join fetch donViNhan.donVi left join fetch donViNhan.vanBanDen"
    )
    List<DonViNhan> findAllWithToOneRelationships();

    @Query(
        "select donViNhan from DonViNhan donViNhan left join fetch donViNhan.vanBanDi left join fetch donViNhan.donVi left join fetch donViNhan.vanBanDen where donViNhan.id =:id"
    )
    Optional<DonViNhan> findOneWithToOneRelationships(@Param("id") Long id);
}
