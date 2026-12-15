package qlvb.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import qlvb.domain.DonVi;

/**
 * Spring Data JPA repository for the DonVi entity.
 */
@Repository
public interface DonViRepository extends JpaRepository<DonVi, Long> {
    default Optional<DonVi> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<DonVi> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<DonVi> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(value = "select donVi from DonVi donVi left join fetch donVi.parent", countQuery = "select count(donVi) from DonVi donVi")
    Page<DonVi> findAllWithToOneRelationships(Pageable pageable);

    @Query("select donVi from DonVi donVi left join fetch donVi.parent")
    List<DonVi> findAllWithToOneRelationships();

    @Query("select donVi from DonVi donVi left join fetch donVi.parent where donVi.id =:id")
    Optional<DonVi> findOneWithToOneRelationships(@Param("id") Long id);
}
