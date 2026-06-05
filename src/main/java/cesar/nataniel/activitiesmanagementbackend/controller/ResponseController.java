package cesar.nataniel.activitiesmanagementbackend.controller;

import cesar.nataniel.activitiesmanagementbackend.dto.RequestResponseDTO;
import cesar.nataniel.activitiesmanagementbackend.mapper.ResponseMapper;
import cesar.nataniel.activitiesmanagementbackend.model.Response;
import cesar.nataniel.activitiesmanagementbackend.model.ResponsesStatistics;
import cesar.nataniel.activitiesmanagementbackend.model.UserStatistics;
import cesar.nataniel.activitiesmanagementbackend.service.ResponseService;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;

import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

import java.util.List;


@RestController
@RequestMapping("/response")
public class ResponseController {

    private final ResponseService responseService;
    private final ResponseMapper responseMapper;

    @Autowired
    public ResponseController(ResponseService responseService,  ResponseMapper responseMapper) {
        this.responseService = responseService;
        this.responseMapper = responseMapper;
    }

    // Endpoint to create a new response
    @PostMapping
    public Response createResponse(@Valid @RequestBody RequestResponseDTO requestResponseDTO) {
       return responseService.createResponse(this.responseMapper.toEntity(requestResponseDTO));
    }

    // Endpoint get all responses with optional filters
    @GetMapping
    public Page<Response> getAllResponse(
            @RequestParam String idApp,
            @RequestParam(required = false) String userID,
            @RequestParam(required = false) String phase,
            @RequestParam(required = false) String activity,
            @RequestParam(required = false) Boolean isCorrect,
            @RequestParam(required = false) String typeOfQuestion,
            @RequestParam(name = "startDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(name = "endDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            Pageable pageable) {
        return responseService.getFilteredResponses(idApp, userID, phase, activity, isCorrect, typeOfQuestion, startDate, endDate, pageable);
    }

    // Endpoint to search responses with phase and activity
    @GetMapping("/getSearchResponse")
    public List<Response> getSearchResponse(
            @RequestParam String idApp,
            @RequestParam String phase,
            @RequestParam String activity,
            @RequestParam(name = "startDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(name = "endDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return responseService.getSearchResponse(idApp, phase, activity, startDate, endDate);
    }

    // Endpoint get statistics for a unique question
    @GetMapping("/getStatisticsResponse")
    public ResponsesStatistics getStatisticsResponse(
            @RequestParam String idApp,
            @RequestParam String phase,
            @RequestParam String activity,
            @RequestParam(name = "startDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(name = "endDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return responseService.getStatisticsResponse(idApp, phase, activity, startDate, endDate);
    }

    // Endpoint get statistics for all response with optional filters
    @GetMapping("/getStatisticsAllResponse")
    public ResponsesStatistics getStatisticsAllResponse(
            @RequestParam String idApp,
            @RequestParam(required = false) String userID,
            @RequestParam(required = false) String phase,
            @RequestParam(required = false) String activity,
            @RequestParam(required = false) Boolean isCorrect,
            @RequestParam(required = false) String typeOfQuestion,
            @RequestParam(name = "startDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(name = "endDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return responseService.getStatisticsFiltered(idApp, userID, phase, activity, isCorrect, typeOfQuestion, startDate, endDate);
    }

    // Endpoint to get responses of a unique user
    @GetMapping("/getUniqueUser")
    public List<Response> getResponsesOfUser(
            @RequestParam String userID,
            @RequestParam String idApp,
            @RequestParam(name = "startDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(name = "endDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return responseService.getResponsesOfUser(userID, idApp, startDate, endDate);
    }

    // Endpoint to get statistics of a unique user
    @GetMapping("/getStatisticsUser")
    public UserStatistics getStatisticsUser(
            @RequestParam String userID,
            @RequestParam String idApp,
            @RequestParam(name = "startDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(name = "endDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return responseService.getStatisticsUser(userID, idApp, startDate, endDate);
    }

    // Endpoint to get all registered applications
    @GetMapping("/getApplications")
    public List<String> getApplications() {
        return responseService.getApplications();
    }

    // Endpoint to get all registered users by idApp
    @GetMapping("/getUsers")
    public List<String> getUsers(@RequestParam String idApp) {
        return responseService.getUsers(idApp);
    }

    // Endpoint to get all registered activities by idApp
    @GetMapping("/getActivity")
    public List<String> getActivity(@RequestParam String idApp, @RequestParam String phase) {
        return responseService.getActivity(idApp, phase);
    }

    // Endpoint to get all registered phases by idApp
    @GetMapping("/getPhases")
    public List<String> getPhases(@RequestParam String idApp) {
        return responseService.getPhases(idApp);
    }

    // Endpoint to get all registered question types by idApp
    @GetMapping("/getTypesOfQuestions")
    public List<String> getTypesOfQuestions(@RequestParam String idApp) {
        return responseService.getTypesOfQuestions(idApp);
    }

}
