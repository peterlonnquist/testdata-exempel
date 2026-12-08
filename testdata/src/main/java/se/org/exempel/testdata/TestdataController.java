package se.org.exempel.testdata;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import se.org.exempel.doman.Grupp;

@RestController
@RequestMapping("/testdata")
class TestdataController {

    private final TestdataService testdataService;

    TestdataController(TestdataService testdataService) {
        this.testdataService = testdataService;
    }

    @PostMapping("/grupper")
    @ResponseStatus(HttpStatus.CREATED)
    List<Grupp> skapaGrupper(@RequestParam(defaultValue = "3") int antal) {
        return testdataService.skapaGrupper(antal);
    }
}
