package qlvb.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import qlvb.domain.LichSuKy;

/**
 * Spring Data JPA repository for the LichSuKy entity.
 */
@Repository
public interface LichSuKyRepository extends JpaRepository<LichSuKy, Long>, JpaSpecificationExecutor<LichSuKy> {
    default Optional<LichSuKy> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<LichSuKy> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<LichSuKy> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select lichSuKy from LichSuKy lichSuKy left join fetch lichSuKy.tepVanBan left join fetch lichSuKy.nguoiDung left join fetch lichSuKy.chungThuSo",
        countQuery = "select count(lichSuKy) from LichSuKy lichSuKy"
    )
    Page<LichSuKy> findAllWithToOneRelationships(Pageable pageable);

    @Query(
        "select lichSuKy from LichSuKy lichSuKy left join fetch lichSuKy.tepVanBan left join fetch lichSuKy.nguoiDung left join fetch lichSuKy.chungThuSo"
    )
    List<LichSuKy> findAllWithToOneRelationships();

    @Query(
        "select lichSuKy from LichSuKy lichSuKy left join fetch lichSuKy.tepVanBan left join fetch lichSuKy.nguoiDung left join fetch lichSuKy.chungThuSo where lichSuKy.id =:id"
    )
    Optional<LichSuKy> findOneWithToOneRelationships(@Param("id") Long id);
}
