package qlvb.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import qlvb.domain.TepVanBan;

/**
 * Spring Data JPA repository for the TepVanBan entity.
 */
@Repository
public interface TepVanBanRepository extends JpaRepository<TepVanBan, Long> {
    default Optional<TepVanBan> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<TepVanBan> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<TepVanBan> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select tepVanBan from TepVanBan tepVanBan left join fetch tepVanBan.vanBan",
        countQuery = "select count(tepVanBan) from TepVanBan tepVanBan"
    )
    Page<TepVanBan> findAllWithToOneRelationships(Pageable pageable);

    @Query("select tepVanBan from TepVanBan tepVanBan left join fetch tepVanBan.vanBan")
    List<TepVanBan> findAllWithToOneRelationships();

    @Query("select tepVanBan from TepVanBan tepVanBan left join fetch tepVanBan.vanBan where tepVanBan.id =:id")
    Optional<TepVanBan> findOneWithToOneRelationships(@Param("id") Long id);
}
