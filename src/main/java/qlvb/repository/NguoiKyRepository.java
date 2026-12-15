package qlvb.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import qlvb.domain.NguoiKy;

/**
 * Spring Data JPA repository for the NguoiKy entity.
 */
@Repository
public interface NguoiKyRepository extends JpaRepository<NguoiKy, Long>, JpaSpecificationExecutor<NguoiKy> {
    default Optional<NguoiKy> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<NguoiKy> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<NguoiKy> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select nguoiKy from NguoiKy nguoiKy left join fetch nguoiKy.tepVanBan left join fetch nguoiKy.nguoiDung",
        countQuery = "select count(nguoiKy) from NguoiKy nguoiKy"
    )
    Page<NguoiKy> findAllWithToOneRelationships(Pageable pageable);

    @Query("select nguoiKy from NguoiKy nguoiKy left join fetch nguoiKy.tepVanBan left join fetch nguoiKy.nguoiDung")
    List<NguoiKy> findAllWithToOneRelationships();

    @Query("select nguoiKy from NguoiKy nguoiKy left join fetch nguoiKy.tepVanBan left join fetch nguoiKy.nguoiDung where nguoiKy.id =:id")
    Optional<NguoiKy> findOneWithToOneRelationships(@Param("id") Long id);
}
