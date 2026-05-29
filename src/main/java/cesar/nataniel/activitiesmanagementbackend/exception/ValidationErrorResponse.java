package cesar.nataniel.activitiesmanagementbackend.exception;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

@Data
public class ValidationErrorResponse {

    private LocalDateTime timestamp;
    private int status;
    private String error;
    private String path;
    private Map<String, String> validationErrors;

    public ValidationErrorResponse(
            LocalDateTime timestamp,
            int status,
            String error,
            String path,
            Map<String, String> validationErrors) {

        this.timestamp = timestamp;
        this.status = status;
        this.error = error;
        this.path = path;
        this.validationErrors = validationErrors;
    }
}
