package qlvb.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import qlvb.domain.NguoiDung;

/**
 * Spring Data JPA repository for the NguoiDung entity.
 */
@Repository
public interface NguoiDungRepository extends JpaRepository<NguoiDung, Long> {
    default Optional<NguoiDung> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<NguoiDung> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<NguoiDung> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select nguoiDung from NguoiDung nguoiDung left join fetch nguoiDung.user left join fetch nguoiDung.donVi left join fetch nguoiDung.chucVu",
        countQuery = "select count(nguoiDung) from NguoiDung nguoiDung"
    )
    Page<NguoiDung> findAllWithToOneRelationships(Pageable pageable);

    @Query(
        "select nguoiDung from NguoiDung nguoiDung left join fetch nguoiDung.user left join fetch nguoiDung.donVi left join fetch nguoiDung.chucVu"
    )
    List<NguoiDung> findAllWithToOneRelationships();

    @Query(
        "select nguoiDung from NguoiDung nguoiDung left join fetch nguoiDung.user left join fetch nguoiDung.donVi left join fetch nguoiDung.chucVu where nguoiDung.id =:id"
    )
    Optional<NguoiDung> findOneWithToOneRelationships(@Param("id") Long id);
}
