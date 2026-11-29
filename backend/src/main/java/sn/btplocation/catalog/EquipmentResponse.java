package sn.btplocation.catalog;

import java.math.BigDecimal;
import java.time.Instant;

public record EquipmentResponse(
        Long id, Long ownerId, Long categoryId, String categoryName,
        String name, String description, String brand, String model, String technicalSpecs,
        EquipmentCondition condition, String knownDefects, String ownerNotes,
        BigDecimal rentalPrice, PriceUnit priceUnit, String currency,
        String region, String commune, String neighborhood, BigDecimal latitude, BigDecimal longitude,
        EquipmentStatus status, Instant createdAt, Instant updatedAt) {

    static EquipmentResponse from(Equipment e) {
        return new EquipmentResponse(
                e.getId(), e.getOwnerId(), e.getCategory().getId(), e.getCategory().getName(),
                e.getName(), e.getDescription(), e.getBrand(), e.getModel(), e.getTechnicalSpecs(),
                e.getCondition(), e.getKnownDefects(), e.getOwnerNotes(),
                e.getRentalPrice(), e.getPriceUnit(), e.getCurrency(),
                e.getRegion(), e.getCommune(), e.getNeighborhood(), e.getLatitude(), e.getLongitude(),
                e.getStatus(), e.getCreatedAt(), e.getUpdatedAt());
    }
}
