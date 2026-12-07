package ma.uca.ebank.beneficiaryservice.query.entities;

import ma.uca.ebank.beneficiaryservice.enums.PersonType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;

/** Modele de lecture, alimente par les evenements. */
@Entity
public class Beneficiary {

    @Id
    private String id;
    private String nom;
    private String prenom;
    private String rib;
    @Enumerated(EnumType.STRING)
    private PersonType type;

    protected Beneficiary() {
        // requis par JPA
    }

    public Beneficiary(String id, String nom, String prenom, String rib, PersonType type) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.rib = rib;
        this.type = type;
    }

    public String getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public String getRib() {
        return rib;
    }

    public PersonType getType() {
        return type;
    }
}
