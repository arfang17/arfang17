package sn.btplocation.catalog;

import org.springframework.data.jpa.domain.Specification;

final class EquipmentSpecifications {

    private EquipmentSpecifications() {
    }

    static Specification<Equipment> enabled() {
        return (root, q, cb) -> cb.equal(root.get("status"), EquipmentStatus.ENABLED);
    }

    static Specification<Equipment> inCategory(Long categoryId) {
        return categoryId == null ? null
                : (root, q, cb) -> cb.equal(root.get("category").get("id"), categoryId);
    }

    static Specification<Equipment> inRegion(String region) {
        return isBlank(region) ? null
                : (root, q, cb) -> cb.equal(cb.lower(root.get("region")), region.trim().toLowerCase());
    }

    static Specification<Equipment> matches(String text) {
        if (isBlank(text)) {
            return null;
        }
        String like = "%" + text.trim().toLowerCase().replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%";
        return (root, q, cb) -> cb.or(
                cb.like(cb.lower(root.get("name")), like, '\\'),
                cb.like(cb.lower(root.get("brand")), like, '\\'),
                cb.like(cb.lower(root.get("model")), like, '\\'));
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
