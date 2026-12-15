package qlvb.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import qlvb.domain.VanBan;

/**
 * Spring Data JPA repository for the VanBan entity.
 */
@Repository
public interface VanBanRepository extends JpaRepository<VanBan, Long>, JpaSpecificationExecutor<VanBan> {
    default Optional<VanBan> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<VanBan> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<VanBan> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select vanBan from VanBan vanBan left join fetch vanBan.donVi left join fetch vanBan.soVanBan left join fetch vanBan.nguoiTao left join fetch vanBan.nguoiXuLy",
        countQuery = "select count(vanBan) from VanBan vanBan"
    )
    Page<VanBan> findAllWithToOneRelationships(Pageable pageable);

    @Query(
        "select vanBan from VanBan vanBan left join fetch vanBan.donVi left join fetch vanBan.soVanBan left join fetch vanBan.nguoiTao left join fetch vanBan.nguoiXuLy"
    )
    List<VanBan> findAllWithToOneRelationships();

    @Query(
        "select vanBan from VanBan vanBan left join fetch vanBan.donVi left join fetch vanBan.soVanBan left join fetch vanBan.nguoiTao left join fetch vanBan.nguoiXuLy where vanBan.id =:id"
    )
    Optional<VanBan> findOneWithToOneRelationships(@Param("id") Long id);
}
