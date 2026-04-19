package traffic_simulation_spring.traffic_simulation_spring.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import traffic_simulation_spring.traffic_simulation_spring.model.GameRound;

public interface GameRoundRepository extends JpaRepository<GameRound, Long> {
}
