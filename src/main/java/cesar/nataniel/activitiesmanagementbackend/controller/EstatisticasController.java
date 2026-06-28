package cesar.nataniel.activitiesmanagementbackend.controller;

import cesar.nataniel.activitiesmanagementbackend.model.ResponsesStatistics;
import cesar.nataniel.activitiesmanagementbackend.service.ResponseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;


@RestController
@RequestMapping("/api/estatisticas")
public class EstatisticasController {

    private final ResponseService responseService;

    @Autowired
    public EstatisticasController(ResponseService responseService) {
        this.responseService = responseService;
    }

    @GetMapping("/gerais")
    public ResponsesStatistics getEstatisticasGerais(
            @RequestParam String idApp,
            @RequestParam(required = false) String userID,
            @RequestParam(required = false) String phase,
            @RequestParam(required = false) String activity,
            @RequestParam(required = false) String typeOfQuestion,
            @RequestParam(name = "startDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(name = "endDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        return responseService.getStatisticsFiltered(
                idApp, userID, phase, activity, null, typeOfQuestion, startDate, endDate);
    }
}
