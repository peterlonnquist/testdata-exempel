package se.org.exempel.adapter.web;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import se.org.exempel.applikation.GruppService;
import se.org.exempel.doman.Grupp;

@RestController
@RequestMapping("/grupper")
class GruppController {

    private final GruppService gruppService;

    GruppController(GruppService gruppService) {
        this.gruppService = gruppService;
    }

    @GetMapping
    List<Grupp> listaGrupper() {
        return gruppService.listaGrupper();
    }
}
