package ma.uca.ebank.transferservice.query.entities;

import ma.uca.ebank.transferservice.enums.TransferStatus;
import ma.uca.ebank.transferservice.enums.TransferType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;

import java.math.BigDecimal;
import java.time.Instant;

/** Modele de lecture, alimente par les evenements. */
@Entity
public class Transfer {

    @Id
    private String id;
    private String beneficiaryId;
    private String ribSource;
    private BigDecimal montant;
    private String description;
    private Instant date;
    @Enumerated(EnumType.STRING)
    private TransferType type;
    @Enumerated(EnumType.STRING)
    private TransferStatus status;

    protected Transfer() {
        // requis par JPA
    }

    public Transfer(String id, String beneficiaryId, String ribSource, BigDecimal montant, String description,
            Instant date, TransferType type, TransferStatus status) {
        this.id = id;
        this.beneficiaryId = beneficiaryId;
        this.ribSource = ribSource;
        this.montant = montant;
        this.description = description;
        this.date = date;
        this.type = type;
        this.status = status;
    }

    public String getId() {
        return id;
    }

    public String getBeneficiaryId() {
        return beneficiaryId;
    }

    public String getRibSource() {
        return ribSource;
    }

    public BigDecimal getMontant() {
        return montant;
    }

    public String getDescription() {
        return description;
    }

    public Instant getDate() {
        return date;
    }

    public TransferType getType() {
        return type;
    }

    public TransferStatus getStatus() {
        return status;
    }

    public void setStatus(TransferStatus status) {
        this.status = status;
    }
}
