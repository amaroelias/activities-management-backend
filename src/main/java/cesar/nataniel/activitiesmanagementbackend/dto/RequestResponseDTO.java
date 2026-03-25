package cesar.nataniel.activitiesmanagementbackend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RequestResponseDTO {

    @NotBlank
    private String userID;
    @NotBlank
    private String idApp;
    @NotBlank
    private String phase;
    @NotBlank
    private String activity;
    @NotBlank
    private String userResponse;
    @NotBlank
    private String expectedResponse;
    @NotNull
    private Boolean isCorrect;
    @NotBlank
    private String typeOfQuestion;

}