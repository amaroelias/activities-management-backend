package cesar.nataniel.activitiesmanagementbackend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RequestUserDTO {
    @NotBlank
    private String userID;
}
