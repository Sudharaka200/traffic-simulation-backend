package traffic_simulation_spring.traffic_simulation_spring.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "players")
@Data
public class Player {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private  Long id;

    @NotBlank(message = "Player Name Cannot be Blank")
    @Column(nullable = false, unique = true)
    private String name;

    private int correctAnswers = 0;
    private int totalRounds = 0;

    private LocalDateTime creditAt = LocalDateTime.now();

    @OneToMany(mappedBy = "player", cascade = CascadeType.ALL)
    private List<GameRound> rounds;
}
