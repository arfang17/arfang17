package sn.btplocation.catalog;

import java.util.Objects;
import java.util.stream.Stream;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.btplocation.shared.security.AuthenticatedUser;
import sn.btplocation.shared.web.ForbiddenException;
import sn.btplocation.shared.web.NotFoundException;

@Service
public class EquipmentService {

    private final EquipmentRepository equipments;
    private final EquipmentCategoryRepository categories;

    public EquipmentService(EquipmentRepository equipments, EquipmentCategoryRepository categories) {
        this.equipments = equipments;
        this.categories = categories;
    }

    /**
     * Recherche publique. Tant que le module « publication » n'existe pas, on expose les
     * équipements activés ; il faudra ensuite filtrer sur une publication ACTIVE (RG04).
     */
    @Transactional(readOnly = true)
    public Page<Equipment> search(Long categoryId, String region, String text, Pageable pageable) {
        // Les filtres non renseignés renvoient null et sont ignorés.
        Specification<Equipment> spec = Specification.allOf(Stream.of(
                        EquipmentSpecifications.enabled(),
                        EquipmentSpecifications.inCategory(categoryId),
                        EquipmentSpecifications.inRegion(region),
                        EquipmentSpecifications.matches(text))
                .filter(Objects::nonNull)
                .toList());
        return equipments.findAll(spec, pageable);
    }

    @Transactional(readOnly = true)
    public Equipment get(Long id) {
        return equipments.findById(id)
                .filter(e -> e.getStatus() == EquipmentStatus.ENABLED)
                .orElseThrow(() -> new NotFoundException("Équipement introuvable"));
    }

    @Transactional(readOnly = true)
    public Page<Equipment> mine(AuthenticatedUser user, Pageable pageable) {
        return equipments.findByOwnerId(user.id(), pageable);
    }

    @Transactional
    public Equipment create(AuthenticatedUser user, EquipmentRequest req) {
        Equipment equipment = new Equipment(user.id());
        equipment.apply(req, activeCategory(req.categoryId()));
        return equipments.save(equipment);
    }

    @Transactional
    public Equipment update(AuthenticatedUser user, Long id, EquipmentRequest req) {
        Equipment equipment = owned(user, id);
        equipment.apply(req, activeCategory(req.categoryId()));
        return equipment;
    }

    @Transactional
    public Equipment setEnabled(AuthenticatedUser user, Long id, boolean enabled) {
        Equipment equipment = owned(user, id);
        equipment.setStatus(enabled ? EquipmentStatus.ENABLED : EquipmentStatus.DISABLED);
        return equipment;
    }

    /** RG08 : seul le propriétaire gère son équipement. */
    private Equipment owned(AuthenticatedUser user, Long id) {
        Equipment equipment = equipments.findById(id)
                .orElseThrow(() -> new NotFoundException("Équipement introuvable"));
        if (!equipment.isOwnedBy(user.id())) {
            throw new ForbiddenException("Vous n'êtes pas propriétaire de cet équipement");
        }
        return equipment;
    }

    private EquipmentCategory activeCategory(Long categoryId) {
        return categories.findById(categoryId)
                .filter(c -> c.getStatus() == CategoryStatus.ACTIVE)
                .orElseThrow(() -> new NotFoundException("Catégorie introuvable"));
    }
}
