package sn.btplocation.catalog;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

/**
 * Un équipement physique (RG01). Le propriétaire est référencé par son identifiant
 * pour ne pas coupler le module catalogue à l'entité User du module user.
 */
@Entity
@Table(name = "equipments")
public class Equipment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "owner_id", nullable = false, updatable = false)
    private Long ownerId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id")
    private EquipmentCategory category;

    @Column(nullable = false)
    private String name;
    private String description;
    private String brand;
    private String model;
    private String technicalSpecs;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EquipmentCondition condition;

    private String knownDefects;
    private String ownerNotes;

    @Column(nullable = false)
    private BigDecimal rentalPrice;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PriceUnit priceUnit;

    @Column(nullable = false, length = 3)
    private String currency = "XOF";

    @Column(nullable = false)
    private String region;
    @Column(nullable = false)
    private String commune;
    private String neighborhood;
    private BigDecimal latitude;
    private BigDecimal longitude;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EquipmentStatus status = EquipmentStatus.ENABLED;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private Instant updatedAt;

    protected Equipment() {
    }

    public Equipment(Long ownerId) {
        this.ownerId = ownerId;
    }

    public boolean isOwnedBy(Long userId) {
        return ownerId.equals(userId);
    }

    void apply(EquipmentRequest r, EquipmentCategory category) {
        this.category = category;
        this.name = r.name().trim();
        this.description = r.description();
        this.brand = r.brand();
        this.model = r.model();
        this.technicalSpecs = r.technicalSpecs();
        this.condition = r.condition();
        this.knownDefects = r.knownDefects();
        this.ownerNotes = r.ownerNotes();
        this.rentalPrice = r.rentalPrice();
        this.priceUnit = r.priceUnit();
        this.region = r.region().trim();
        this.commune = r.commune().trim();
        this.neighborhood = r.neighborhood();
        this.latitude = r.latitude();
        this.longitude = r.longitude();
    }

    void setStatus(EquipmentStatus status) {
        this.status = status;
    }

    public Long getId() { return id; }
    public Long getOwnerId() { return ownerId; }
    public EquipmentCategory getCategory() { return category; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getBrand() { return brand; }
    public String getModel() { return model; }
    public String getTechnicalSpecs() { return technicalSpecs; }
    public EquipmentCondition getCondition() { return condition; }
    public String getKnownDefects() { return knownDefects; }
    public String getOwnerNotes() { return ownerNotes; }
    public BigDecimal getRentalPrice() { return rentalPrice; }
    public PriceUnit getPriceUnit() { return priceUnit; }
    public String getCurrency() { return currency; }
    public String getRegion() { return region; }
    public String getCommune() { return commune; }
    public String getNeighborhood() { return neighborhood; }
    public BigDecimal getLatitude() { return latitude; }
    public BigDecimal getLongitude() { return longitude; }
    public EquipmentStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
