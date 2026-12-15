package qlvb.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import qlvb.domain.ChungThuSo;

/**
 * Spring Data JPA repository for the ChungThuSo entity.
 */
@Repository
public interface ChungThuSoRepository extends JpaRepository<ChungThuSo, Long> {
    default Optional<ChungThuSo> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<ChungThuSo> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<ChungThuSo> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select chungThuSo from ChungThuSo chungThuSo left join fetch chungThuSo.nguoiDung",
        countQuery = "select count(chungThuSo) from ChungThuSo chungThuSo"
    )
    Page<ChungThuSo> findAllWithToOneRelationships(Pageable pageable);

    @Query("select chungThuSo from ChungThuSo chungThuSo left join fetch chungThuSo.nguoiDung")
    List<ChungThuSo> findAllWithToOneRelationships();

    @Query("select chungThuSo from ChungThuSo chungThuSo left join fetch chungThuSo.nguoiDung where chungThuSo.id =:id")
    Optional<ChungThuSo> findOneWithToOneRelationships(@Param("id") Long id);
}
