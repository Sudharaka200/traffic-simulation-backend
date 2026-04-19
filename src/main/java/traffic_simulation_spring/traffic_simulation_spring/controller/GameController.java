package traffic_simulation_spring.traffic_simulation_spring.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import traffic_simulation_spring.traffic_simulation_spring.dto.AnswerRequest;
import traffic_simulation_spring.traffic_simulation_spring.dto.AnswerResult;
import traffic_simulation_spring.traffic_simulation_spring.dto.GameStateDTO;
import traffic_simulation_spring.traffic_simulation_spring.dto.LeaderboardEntry;
import traffic_simulation_spring.traffic_simulation_spring.service.GameService;

import java.util.List;

@RestController
@RequestMapping("/api/game")
@CrossOrigin(origins = "http://localhost:3000")
@RequiredArgsConstructor
public class GameController {

    private final GameService gameService;

    @GetMapping("/new-round")
    public ResponseEntity<GameStateDTO> newRound() {
        return ResponseEntity.ok(gameService.newRound());
    }

    @PostMapping("/submit")
    public ResponseEntity<AnswerResult> submitAnswer(@Valid @RequestBody AnswerRequest request) {
        System.out.println(">>> Received: playerName=" + request.getPlayerName()
                + " roundId=" + request.getRoundId()
                + " playerAnswer=" + request.getPlayerAnswer());
        return ResponseEntity.ok(gameService.submitAnswer(request));
    }

    @GetMapping("/leaderboard")
    public ResponseEntity<List<LeaderboardEntry>> leaderboard() {
        return ResponseEntity.ok(gameService.getLeaderboard());
    }
}
