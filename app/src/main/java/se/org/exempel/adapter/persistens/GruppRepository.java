package se.org.exempel.adapter.persistens;

import org.springframework.data.jpa.repository.JpaRepository;

/** Public så att testdata-modulen kommer åt den. */
public interface GruppRepository extends JpaRepository<GruppEntitet, Long> {
}
