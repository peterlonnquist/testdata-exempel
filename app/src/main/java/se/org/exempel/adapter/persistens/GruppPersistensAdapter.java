package se.org.exempel.adapter.persistens;

import java.util.List;
import org.springframework.stereotype.Component;
import se.org.exempel.applikation.port.ListaGrupperPort;
import se.org.exempel.doman.Grupp;

@Component
class GruppPersistensAdapter implements ListaGrupperPort {

    private final GruppRepository gruppRepository;

    GruppPersistensAdapter(GruppRepository gruppRepository) {
        this.gruppRepository = gruppRepository;
    }

    @Override
    public List<Grupp> listaGrupper() {
        return gruppRepository.findAll().stream()
                .map(entitet -> new Grupp(entitet.getId(), entitet.getNamn()))
                .toList();
    }
}
