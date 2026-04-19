package traffic_simulation_spring.traffic_simulation_spring.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AnswerRequest {
    @NotBlank(message = "Player name is required")
    @JsonProperty("playerName")
    private String playerName;

    @NotBlank(message = "Round ID is required")
    @JsonProperty("roundId")
    private String roundId;

    @Min(value = 0, message = "Answer must be 0 or greater")
    @JsonProperty("playerAnswer")
    private int playerAnswer;
}
