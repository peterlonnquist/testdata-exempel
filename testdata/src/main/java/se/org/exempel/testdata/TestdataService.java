package se.org.exempel.testdata;

import java.util.List;
import java.util.stream.IntStream;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import se.org.exempel.adapter.persistens.GruppEntitet;
import se.org.exempel.adapter.persistens.GruppRepository;
import se.org.exempel.doman.Grupp;

/** Ligger under appens baspaket och hittas därför av komponentskanningen. */
@Service
public class TestdataService {

    private final GruppRepository gruppRepository; // böna från app

    public TestdataService(GruppRepository gruppRepository) {
        this.gruppRepository = gruppRepository;
    }

    @Transactional
    public List<Grupp> skapaGrupper(int antal) {
        var entiteter = IntStream.rangeClosed(1, antal)
                .mapToObj(nummer -> new GruppEntitet("Testgrupp " + nummer))
                .toList();

        return gruppRepository.saveAll(entiteter).stream()
                .map(entitet -> new Grupp(entitet.getId(), entitet.getNamn()))
                .toList();
    }
}
