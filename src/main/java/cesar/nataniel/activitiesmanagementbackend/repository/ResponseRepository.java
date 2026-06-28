package cesar.nataniel.activitiesmanagementbackend.repository;

import cesar.nataniel.activitiesmanagementbackend.dto.EstatisticasGeraisDTO;
import cesar.nataniel.activitiesmanagementbackend.model.Response;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

@Repository
public interface ResponseRepository extends JpaRepository<Response, Long>, JpaSpecificationExecutor<Response> {

    List<Response> findByUserIDAndIdApp(String userID, String idApp);

    @Query("SELECT r FROM Response r WHERE r.userID = :userID AND r.idApp = :idApp AND r.dateResponse BETWEEN :startDate AND :endDate")
    List<Response> findByUserIDAndIdAppAndDateRange(@Param("userID") String userID, @Param("idApp") String idApp, @Param("startDate") Instant startDate, @Param("endDate") Instant endDate);

    @Query("SELECT r FROM Response r WHERE r.idApp = :idApp AND r.dateResponse BETWEEN :startDate AND :endDate ORDER BY r.dateResponse DESC")
    Page<Response> findAllByDateRange(@Param("idApp") String idApp, @Param("startDate") Instant startDate, @Param("endDate") Instant endDate, Pageable pageable);

    @Query("SELECT r FROM Response r WHERE r.idApp = :idApp AND r.dateResponse BETWEEN :startDate AND :endDate")
    List<Response> findAllByDateRange(@Param("idApp") String idApp, @Param("startDate") Instant startDate, @Param("endDate") Instant endDate);

    @Query("SELECT r FROM Response r WHERE r.idApp = :idApp AND r.phase = :phase AND r.activity = :activity AND r.dateResponse BETWEEN :startDate AND :endDate")
    List<Response> findByIdAppAndPhaseAndActivityAndDateRange(@Param("idApp") String idApp, @Param("phase") String phase, @Param("activity") String activity, @Param("startDate") Instant startDate, @Param("endDate") Instant endDate);

    List<Response> findByIdAppAndPhaseAndActivity(String idApp, String phase, String activity);

    @Query("SELECT r FROM Response r WHERE r.idApp = :idApp ORDER BY r.dateResponse DESC")
    Page<Response> findAllByIdApp(String idApp, Pageable pageable);

    List<Response> findAllByIdApp(String idApp);

    @Query("SELECT DISTINCT idApp FROM Response ORDER BY idApp")
    List<String> findDistinctIdApp();

    @Query("SELECT DISTINCT r.userID FROM Response r WHERE r.idApp = :idApp ORDER BY r.userID")
    List<String> findDistinctUserIDByIdApp(@Param("idApp") String idApp);

    @Query("SELECT DISTINCT r.activity FROM Response r WHERE r.idApp = :idApp AND r.phase = :phase ORDER BY r.activity")
    List<String> findDistinctActivityByIdAppAndPhase(@Param("idApp") String idApp, @Param("phase") String phase);

    @Query("SELECT DISTINCT r.phase FROM Response r WHERE r.idApp = :idApp ORDER BY r.phase")
    List<String> findDistinctPhasesByIdApp(@Param("idApp") String idApp);

    @Query("SELECT DISTINCT r.typeOfQuestion FROM Response r WHERE r.idApp = :idApp ORDER BY r.typeOfQuestion")
    List<String> findDistinctTypeOfQuestionByIdApp(@Param("idApp") String idApp);

    /**
     * Agrega estatísticas gerais de desempenho por usuário para uma aplicação.
     * Retorna: usuário, total de respostas e total de corretas.
     */
    @Query("""
            SELECT new cesar.nataniel.activitiesmanagementbackend.dto.EstatisticasGeraisDTO(
                r.userID,
                COUNT(r),
                SUM(CASE WHEN r.isCorrect = true THEN 1 ELSE 0 END)
            )
            FROM Response r
            WHERE r.idApp = :idApp
            GROUP BY r.userID
            ORDER BY r.userID
            """)
    List<EstatisticasGeraisDTO> findEstatisticasGerais(@Param("idApp") String idApp);

    @Query("""
            SELECT new cesar.nataniel.activitiesmanagementbackend.dto.EstatisticasGeraisDTO(
                r.userID,
                COUNT(r),
                SUM(CASE WHEN r.isCorrect = true THEN 1 ELSE 0 END)
            )
            FROM Response r
            WHERE r.idApp = :idApp
              AND r.dateResponse BETWEEN :startDate AND :endDate
            GROUP BY r.userID
            ORDER BY r.userID
            """)
    List<EstatisticasGeraisDTO> findEstatisticasGeraisAndDateRange(
            @Param("idApp") String idApp,
            @Param("startDate") Instant startDate,
            @Param("endDate") Instant endDate);

}
