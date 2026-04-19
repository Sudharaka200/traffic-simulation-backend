package traffic_simulation_spring.traffic_simulation_spring.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EdgeDTO {
    private String from;
    private String to;
    private int capacity;
}
