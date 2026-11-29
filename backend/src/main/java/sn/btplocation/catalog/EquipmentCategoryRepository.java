package sn.btplocation.catalog;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EquipmentCategoryRepository extends JpaRepository<EquipmentCategory, Long> {

    List<EquipmentCategory> findByStatusOrderByNameAsc(CategoryStatus status);

    boolean existsByNameIgnoreCase(String name);
}
