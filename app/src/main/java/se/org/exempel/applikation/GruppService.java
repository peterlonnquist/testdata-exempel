package se.org.exempel.applikation;

import java.util.List;
import org.springframework.stereotype.Service;
import se.org.exempel.applikation.port.ListaGrupperPort;
import se.org.exempel.doman.Grupp;

@Service
public class GruppService {

    private final ListaGrupperPort listaGrupperPort;

    public GruppService(ListaGrupperPort listaGrupperPort) {
        this.listaGrupperPort = listaGrupperPort;
    }

    public List<Grupp> listaGrupper() {
        return listaGrupperPort.listaGrupper();
    }
}
