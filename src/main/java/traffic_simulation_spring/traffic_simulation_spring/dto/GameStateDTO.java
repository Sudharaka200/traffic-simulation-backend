package traffic_simulation_spring.traffic_simulation_spring.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class GameStateDTO {
    private String roundId;
    private List<String> nodes;
    private List<EdgeDTO> edges;
    private Map<String, Integer> capacities;
}
