package cesar.nataniel.activitiesmanagementbackend.service;

import cesar.nataniel.activitiesmanagementbackend.dto.EstatisticasGeraisDTO;
import cesar.nataniel.activitiesmanagementbackend.dto.RequestResponseDTO;
import cesar.nataniel.activitiesmanagementbackend.mapper.ResponseMapper;
import cesar.nataniel.activitiesmanagementbackend.model.Response;
import cesar.nataniel.activitiesmanagementbackend.model.ResponsesStatistics;
import cesar.nataniel.activitiesmanagementbackend.model.UserStatistics;
import cesar.nataniel.activitiesmanagementbackend.repository.ResponseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ResponseService {
    private final ResponseRepository responseRepository;

    @Autowired
    public ResponseService(ResponseRepository responseRepository) {
        this.responseRepository = responseRepository;
    }

    /**
     * Returns and calculates user statistics for the given user ID and app ID within the specified date range.
     *
     * @param userID The ID of the user.
     * @param idApp The ID of the application.
     * @param startDate The start date of the date range.
     * @param endDate The end date of the date range.
     * @return Calculated user statistics.
     */
    public UserStatistics getStatisticsUser(
            String userID, String idApp,
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate  startDate,
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate  endDate) {

        List<Response> allResponses = getResponsesOfUser(userID, idApp, startDate, endDate);
        return new UserStatistics().calculateStatistics(allResponses);
    }

    /**
     * Returns responses of a user within the specified date range.
     *
     * @param userID The ID of the user.
     * @param idApp The ID of the application.
     * @param startDate The start date of the date range.
     * @param endDate The end date of the date range.
     * @return List of responses sorted by date.
     */
    public List<Response> getResponsesOfUser(
            String userID, String idApp,
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate  startDate,
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate  endDate) {

        List<Response> responses;
        if (startDate != null && endDate != null) {
            Instant startInstant = startDate.atStartOfDay(ZoneOffset.UTC).toInstant();
            Instant endInstant = endDate.atTime(LocalTime.MAX).atZone(ZoneOffset.UTC).toInstant();
            responses = responseRepository.findByUserIDAndIdAppAndDateRange(userID, idApp, startInstant, endInstant);
        } else {
            responses = responseRepository.findByUserIDAndIdApp(userID, idApp);
        }
        return sortResponseByDate(responses);
    }

    /**
     * Returns and calculates statistics for all responses within the specified date range.
     *
     * @param idApp The ID of the application.
     * @param startDate The start date of the date range.
     * @param endDate The end date of the date range.
     * @return Calculated statistics for all responses.
     */
    public ResponsesStatistics getStatisticsAllResponse(
            String idApp,
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate  startDate,
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate  endDate) {

        List<Response> responses;

        if (startDate != null && endDate != null) {
            Instant startInstant = startDate.atStartOfDay(ZoneOffset.UTC).toInstant();
            Instant endInstant = endDate.atTime(LocalTime.MAX).atZone(ZoneOffset.UTC).toInstant();
            responses = responseRepository.findAllByDateRange(idApp, startInstant, endInstant);
        } else {
            responses = responseRepository.findAllByIdApp(idApp);
        }
        return new ResponsesStatistics().calculateStatistics(responses);
    }

    /**
     * Returns and calculates statistics for responses based on phase and activity within the specified date range.
     *
     * @param idApp The ID of the application.
     * @param phase The phase of the activity.
     * @param activity The activity.
     * @param startDate The start date of the date range.
     * @param endDate The end date of the date range.
     * @return Calculated statistics for the specified phase and activity.
     */
    public ResponsesStatistics getStatisticsResponse(
            String idApp, String phase, String activity,
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate  startDate,
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate  endDate) {

        List<Response> responses = getSearchResponse(idApp, phase, activity, startDate, endDate);
        return new ResponsesStatistics().calculateStatistics(responses);
    }

    /**
     * Returns responses based on phase and activity within the specified date range.
     *
     * @param idApp The ID of the application.
     * @param phase The phase of the activity.
     * @param activity The activity.
     * @param startDate The start date of the date range.
     * @param endDate The end date of the date range.
     * @return List of responses sorted by date.
     */
    public List<Response> getSearchResponse(
            String idApp, String phase, String activity,
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate  startDate,
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate  endDate) {
        List<Response> searchResponse;
        if (startDate != null && endDate != null) {
            Instant startInstant = startDate.atStartOfDay(ZoneOffset.UTC).toInstant();
            Instant endInstant = endDate.atTime(LocalTime.MAX).atZone(ZoneOffset.UTC).toInstant();
            searchResponse = responseRepository.findByIdAppAndPhaseAndActivityAndDateRange(idApp, phase, activity, startInstant, endInstant);
        } else {
            searchResponse = responseRepository.findByIdAppAndPhaseAndActivity(idApp, phase, activity);
        }
        return sortResponseByDate(searchResponse);
    }

    /**
     * Creates a new response with the current date and saves it to the repository.
     *
     * @param response The response to be created.
     */
    public Response createResponse(Response response) {
        response.setDateResponse(Instant.now());
        return responseRepository.save(response);
    }

    /**
     * Sorts a list of responses by date.
     *
     * @param responses The list of responses to be sorted.
     * @return The sorted list of responses.
     */
    public List<Response> sortResponseByDate(List<Response> responses) {
        return responses.stream()
                .sorted(Comparator.comparing(Response::getDateResponse))
                .collect(Collectors.toList());
    }

    /**
     * Returns all responses within the specified date range.
     *
     * @param idApp The ID of the application.
     * @param startDate The start date of the date range.
     * @param endDate The end date of the date range.
     * @return List of all responses sorted by date.
     */
    public Page<Response> getAllResponse(
            String idApp,
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            Pageable pageable) {

        Page<Response> allResponses;

        if (startDate != null && endDate != null) {
            Instant startInstant = startDate.atStartOfDay(ZoneOffset.UTC).toInstant();
            Instant endInstant = endDate.atTime(LocalTime.MAX).atZone(ZoneOffset.UTC).toInstant();
            allResponses = responseRepository.findAllByDateRange(idApp, startInstant, endInstant, pageable);
        } else {
            allResponses = responseRepository.findAllByIdApp(idApp, pageable);
        }
        return allResponses;
    }

    /**
     * Filters responses dynamically based on optional criteria.
     *
     * @param idApp The ID of the application.
     * @param userID Optional ID of the user.
     * @param phase Optional phase.
     * @param activity Optional activity.
     * @param isCorrect Optional correctness flag.
     * @param typeOfQuestion Optional question type.
     * @param startDate Optional start date.
     * @param endDate Optional end date.
     * @param pageable Pagination options.
     * @return A page of responses matching the search criteria.
     */
    public Page<Response> getFilteredResponses(
            String idApp,
            String userID,
            String phase,
            String activity,
            Boolean isCorrect,
            String typeOfQuestion,
            LocalDate startDate,
            LocalDate endDate,
            Pageable pageable) {

        Specification<Response> spec = Specification.where(
                (root, query, cb) -> cb.equal(root.get("idApp"), idApp)
        );

        if (userID != null && !userID.trim().isEmpty()) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("userID"), userID));
        }
        if (phase != null && !phase.trim().isEmpty()) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("phase"), phase));
        }
        if (activity != null && !activity.trim().isEmpty()) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("activity"), activity));
        }
        if (isCorrect != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("isCorrect"), isCorrect));
        }
        if (typeOfQuestion != null && !typeOfQuestion.trim().isEmpty()) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("typeOfQuestion"), typeOfQuestion));
        }
        if (startDate != null && endDate != null) {
            Instant startInstant = startDate.atStartOfDay(ZoneOffset.UTC).toInstant();
            Instant endInstant = endDate.atTime(LocalTime.MAX).atZone(ZoneOffset.UTC).toInstant();
            spec = spec.and((root, query, cb) -> cb.between(root.get("dateResponse"), startInstant, endInstant));
        }

        return responseRepository.findAll(spec, pageable);
    }

    /**
     * Calculates statistics dynamically based on optional filter criteria.
     *
     * @param idApp The ID of the application.
     * @param userID Optional ID of the user.
     * @param phase Optional phase.
     * @param activity Optional activity.
     * @param isCorrect Optional correctness flag.
     * @param typeOfQuestion Optional question type.
     * @param startDate Optional start date.
     * @param endDate Optional end date.
     * @return Calculated response statistics.
     */
    public ResponsesStatistics getStatisticsFiltered(
            String idApp,
            String userID,
            String phase,
            String activity,
            Boolean isCorrect,
            String typeOfQuestion,
            LocalDate startDate,
            LocalDate endDate) {

        Specification<Response> spec = Specification.where(
                (root, query, cb) -> cb.equal(root.get("idApp"), idApp)
        );

        if (userID != null && !userID.trim().isEmpty()) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("userID"), userID));
        }
        if (phase != null && !phase.trim().isEmpty()) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("phase"), phase));
        }
        if (activity != null && !activity.trim().isEmpty()) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("activity"), activity));
        }
        if (isCorrect != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("isCorrect"), isCorrect));
        }
        if (typeOfQuestion != null && !typeOfQuestion.trim().isEmpty()) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("typeOfQuestion"), typeOfQuestion));
        }
        if (startDate != null && endDate != null) {
            Instant startInstant = startDate.atStartOfDay(ZoneOffset.UTC).toInstant();
            Instant endInstant = endDate.atTime(LocalTime.MAX).atZone(ZoneOffset.UTC).toInstant();
            spec = spec.and((root, query, cb) -> cb.between(root.get("dateResponse"), startInstant, endInstant));
        }

        List<Response> responses = responseRepository.findAll(spec);
        return new ResponsesStatistics().calculateStatistics(responses);
    }

    public List<String> getApplications() {
        return responseRepository.findDistinctIdApp();
    }

    public List<String> getUsers(String idApp) {
        return responseRepository.findDistinctUserIDByIdApp(idApp);
    }

    public List<String> getActivity(String idApp, String phase) {
        return responseRepository.findDistinctActivityByIdAppAndPhase(idApp, phase);
    }

    public List<String> getPhases(String idApp) {
        return responseRepository.findDistinctPhasesByIdApp(idApp);
    }

    public List<String> getTypesOfQuestions(String idApp) {
        return responseRepository.findDistinctTypeOfQuestionByIdApp(idApp);
    }

    /**
     * Retorna estatísticas gerais de desempenho (% de acertos e total de respostas)
     * para uma aplicação, agrupadas por usuário. Suporta filtro opcional de período.
     *
     * @param idApp     ID da aplicação.
     * @param startDate Data inicial (opcional).
     * @param endDate   Data final (opcional).
     * @return Lista de DTOs com usuário, porcentagemCorretas e totalRespostas.
     */
    public List<EstatisticasGeraisDTO> getEstatisticasGerais(
            String idApp,
            LocalDate startDate,
            LocalDate endDate) {

        if (startDate != null && endDate != null) {
            Instant startInstant = startDate.atStartOfDay(ZoneOffset.UTC).toInstant();
            Instant endInstant   = endDate.atTime(LocalTime.MAX).atZone(ZoneOffset.UTC).toInstant();
            return responseRepository.findEstatisticasGeraisAndDateRange(idApp, startInstant, endInstant);
        }
        return responseRepository.findEstatisticasGerais(idApp);
    }
}
