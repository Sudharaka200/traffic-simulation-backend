package traffic_simulation_spring.traffic_simulation_spring.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import traffic_simulation_spring.traffic_simulation_spring.model.Player;

import java.util.Optional;

public interface PlayerRepository extends JpaRepository<Player, Long> {
    Optional<Player> findByName(String name);
}
