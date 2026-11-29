package sn.btplocation.catalog;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.domain.Specification;

public interface EquipmentRepository extends JpaRepository<Equipment, Long>, JpaSpecificationExecutor<Equipment> {

    @Override
    @EntityGraph(attributePaths = "category")
    Page<Equipment> findAll(Specification<Equipment> spec, Pageable pageable);

    @EntityGraph(attributePaths = "category")
    Page<Equipment> findByOwnerId(Long ownerId, Pageable pageable);
}
