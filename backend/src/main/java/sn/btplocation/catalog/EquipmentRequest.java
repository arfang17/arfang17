package sn.btplocation.catalog;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record EquipmentRequest(
        @NotNull Long categoryId,
        @NotBlank @Size(max = 150) String name,
        String description,
        @Size(max = 100) String brand,
        @Size(max = 100) String model,
        String technicalSpecs,
        @NotNull EquipmentCondition condition,
        String knownDefects,
        String ownerNotes,
        @NotNull @PositiveOrZero @Digits(integer = 10, fraction = 2) BigDecimal rentalPrice,
        @NotNull PriceUnit priceUnit,
        @NotBlank @Size(max = 100) String region,
        @NotBlank @Size(max = 100) String commune,
        @Size(max = 100) String neighborhood,
        @DecimalMin("-90") @DecimalMax("90") BigDecimal latitude,
        @DecimalMin("-180") @DecimalMax("180") BigDecimal longitude) {
}
