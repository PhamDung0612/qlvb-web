package qlvb.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import qlvb.domain.PhienBanTep;

/**
 * Spring Data JPA repository for the PhienBanTep entity.
 */
@Repository
public interface PhienBanTepRepository extends JpaRepository<PhienBanTep, Long> {
    default Optional<PhienBanTep> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<PhienBanTep> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<PhienBanTep> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select phienBanTep from PhienBanTep phienBanTep left join fetch phienBanTep.tepVanBan left join fetch phienBanTep.nguoiTao",
        countQuery = "select count(phienBanTep) from PhienBanTep phienBanTep"
    )
    Page<PhienBanTep> findAllWithToOneRelationships(Pageable pageable);

    @Query("select phienBanTep from PhienBanTep phienBanTep left join fetch phienBanTep.tepVanBan left join fetch phienBanTep.nguoiTao")
    List<PhienBanTep> findAllWithToOneRelationships();

    @Query(
        "select phienBanTep from PhienBanTep phienBanTep left join fetch phienBanTep.tepVanBan left join fetch phienBanTep.nguoiTao where phienBanTep.id =:id"
    )
    Optional<PhienBanTep> findOneWithToOneRelationships(@Param("id") Long id);
}
