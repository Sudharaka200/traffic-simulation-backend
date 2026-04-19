package traffic_simulation_spring.traffic_simulation_spring.dto;

import lombok.Data;

@Data
public class AnswerResult {
    private boolean correct;
    private int correctAnswer;
    private int playerAnswer;
    private long fordFulkersonTimeMs;
    private long edmondsKarpTimeMs;
    private String outcome;
    private String playerName;
}
