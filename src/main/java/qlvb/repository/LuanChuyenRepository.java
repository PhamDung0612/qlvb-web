package qlvb.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import qlvb.domain.LuanChuyen;

/**
 * Spring Data JPA repository for the LuanChuyen entity.
 */
@Repository
public interface LuanChuyenRepository extends JpaRepository<LuanChuyen, Long> {
    default Optional<LuanChuyen> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<LuanChuyen> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<LuanChuyen> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select luanChuyen from LuanChuyen luanChuyen left join fetch luanChuyen.vanBan left join fetch luanChuyen.nguoiGui left join fetch luanChuyen.nguoiNhan",
        countQuery = "select count(luanChuyen) from LuanChuyen luanChuyen"
    )
    Page<LuanChuyen> findAllWithToOneRelationships(Pageable pageable);

    @Query(
        "select luanChuyen from LuanChuyen luanChuyen left join fetch luanChuyen.vanBan left join fetch luanChuyen.nguoiGui left join fetch luanChuyen.nguoiNhan"
    )
    List<LuanChuyen> findAllWithToOneRelationships();

    @Query(
        "select luanChuyen from LuanChuyen luanChuyen left join fetch luanChuyen.vanBan left join fetch luanChuyen.nguoiGui left join fetch luanChuyen.nguoiNhan where luanChuyen.id =:id"
    )
    Optional<LuanChuyen> findOneWithToOneRelationships(@Param("id") Long id);
}
