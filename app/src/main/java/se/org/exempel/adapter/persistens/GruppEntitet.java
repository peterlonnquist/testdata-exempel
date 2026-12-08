package se.org.exempel.adapter.persistens;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Public så att testdata-modulen kommer åt den. */
@Entity
@Table(name = "grupp")
public class GruppEntitet {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @Column(nullable = false)
    private String namn;

    protected GruppEntitet() {
        // för JPA
    }

    public GruppEntitet(String namn) {
        this.namn = namn;
    }

    public Long getId() {
        return id;
    }

    public String getNamn() {
        return namn;
    }
}
