package qlvb.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import qlvb.domain.SoVanBan;

/**
 * Spring Data JPA repository for the SoVanBan entity.
 */
@Repository
public interface SoVanBanRepository extends JpaRepository<SoVanBan, Long> {
    default Optional<SoVanBan> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<SoVanBan> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<SoVanBan> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select soVanBan from SoVanBan soVanBan left join fetch soVanBan.donVi",
        countQuery = "select count(soVanBan) from SoVanBan soVanBan"
    )
    Page<SoVanBan> findAllWithToOneRelationships(Pageable pageable);

    @Query("select soVanBan from SoVanBan soVanBan left join fetch soVanBan.donVi")
    List<SoVanBan> findAllWithToOneRelationships();

    @Query("select soVanBan from SoVanBan soVanBan left join fetch soVanBan.donVi where soVanBan.id =:id")
    Optional<SoVanBan> findOneWithToOneRelationships(@Param("id") Long id);
}
