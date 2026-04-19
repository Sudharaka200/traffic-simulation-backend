package traffic_simulation_spring.traffic_simulation_spring.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "game_rounds")
@Data
public class GameRound {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "player_id")
    private Player player;

    private int correctMaxFlow;

    private int playerAnswer;

    private boolean correct;

    @Column(columnDefinition = "TEXT")
    private String capacitiesSnapshot;

    private long fordFulkersonTimeMs;

    private long edmondsKarpTimeMs;

    private LocalDateTime playedAt = LocalDateTime.now();
}
