package traffic_simulation_spring.traffic_simulation_spring.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import traffic_simulation_spring.traffic_simulation_spring.dto.*;
import traffic_simulation_spring.traffic_simulation_spring.model.GameRound;
import traffic_simulation_spring.traffic_simulation_spring.model.Player;
import traffic_simulation_spring.traffic_simulation_spring.repository.GameRoundRepository;
import traffic_simulation_spring.traffic_simulation_spring.repository.PlayerRepository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GameService {

    private final MaxFlowService maxFlowService;
    private final PlayerRepository playerRepository;
    private final GameRoundRepository gameRoundRepository;

    // roundId → GameStateDTO
    private final Map<String, GameStateDTO> activeRounds = new ConcurrentHashMap<>();

    private static final int CAP_MIN = 5;
    private static final int CAP_MAX = 15;

    @Transactional
    public GameStateDTO newRound() {
        Map<String, Integer> capacities = generateRandomCapacities();
        String roundId = UUID.randomUUID().toString();

        GameStateDTO state = new GameStateDTO();
        state.setRoundId(roundId);
        state.setCapacities(capacities);
        state.setNodes(Arrays.asList(MaxFlowService.NODES));
        state.setEdges(buildEdgeDTOs(capacities));

        activeRounds.put(roundId, state);
        return state;
    }

    @Transactional
    public AnswerResult submitAnswer(AnswerRequest request) {
        // Validate inputs
        if (request.getPlayerName() == null || request.getPlayerName().isBlank()) {
            throw new IllegalArgumentException("Player name is required");
        }
        if (request.getRoundId() == null || request.getRoundId().isBlank()) {
            throw new IllegalArgumentException("Round ID is required");
        }
        if (request.getPlayerAnswer() < 0) {
            throw new IllegalArgumentException("Answer must be a non-negative integer");
        }

        GameStateDTO state = activeRounds.get(request.getRoundId());
        if (state == null) {
            throw new IllegalArgumentException("Round not found or expired: " + request.getRoundId());
        }

        int[][] graph = maxFlowService.buildGraph(state.getCapacities());

        MaxFlowService.AlgorithmResult ffResult = maxFlowService.runFordFulkerson(graph);
        MaxFlowService.AlgorithmResult ekResult = maxFlowService.runEdmondsKarp(graph);

        // algorithms agree
        if (ffResult.maxFlow() != ekResult.maxFlow()) {
            throw new IllegalStateException("Algorithm results disagree — internal error");
        }

        int correctAnswer = ffResult.maxFlow();
        boolean correct = request.getPlayerAnswer() == correctAnswer;

        // Persist player
        Player player = playerRepository.findByName(request.getPlayerName())
                .orElseGet(() -> {
                    Player p = new Player();
                    p.setName(request.getPlayerName());
                    return playerRepository.save(p);
                });

        player.setTotalRounds(player.getTotalRounds() + 1);
        if (correct) {
            player.setCorrectAnswers(player.getCorrectAnswers() + 1);
        }
        playerRepository.save(player);

        // Persist round
        GameRound round = new GameRound();
        round.setPlayer(player);
        round.setCorrectMaxFlow(correctAnswer);
        round.setPlayerAnswer(request.getPlayerAnswer());
        round.setCorrect(correct);
        round.setCapacitiesSnapshot(serializeCapacities(state.getCapacities()));
        round.setFordFulkersonTimeMs(ffResult.timeMs());
        round.setEdmondsKarpTimeMs(ekResult.timeMs());
        gameRoundRepository.save(round);

        // Remove active round
        activeRounds.remove(request.getRoundId());

        // Build result
        AnswerResult result = new AnswerResult();
        result.setCorrect(correct);
        result.setCorrectAnswer(correctAnswer);
        result.setPlayerAnswer(request.getPlayerAnswer());
        result.setFordFulkersonTimeMs(ffResult.timeMs());
        result.setEdmondsKarpTimeMs(ekResult.timeMs());
        result.setOutcome(correct ? "WIN" : "LOSE");
        result.setPlayerName(request.getPlayerName());
        return result;
    }

    public List<LeaderboardEntry> getLeaderboard() {
        return playerRepository.findAll().stream()
                .map(p -> new LeaderboardEntry(p.getName(), p.getCorrectAnswers(), p.getTotalRounds()))
                .sorted(Comparator.comparingInt(LeaderboardEntry::correctAnswers).reversed())
                .collect(Collectors.toList());
    }

    private Map<String, Integer> generateRandomCapacities() {
        Random rng = new Random();
        Map<String, Integer> caps = new LinkedHashMap<>();
        for (int[] edge : MaxFlowService.EDGES) {
            String key = MaxFlowService.NODES[edge[0]] + "->" + MaxFlowService.NODES[edge[1]];
            caps.put(key, rng.nextInt(CAP_MAX - CAP_MIN + 1) + CAP_MIN);
        }
        return caps;
    }

    private List<EdgeDTO> buildEdgeDTOs(Map<String, Integer> caps) {
        return caps.entrySet().stream()
                .map(e -> {
                    String[] parts = e.getKey().split("->");
                    return new EdgeDTO(parts[0], parts[1], e.getValue());
                })
                .collect(Collectors.toList());
    }

    private String serializeCapacities(Map<String, Integer> caps) {
        return caps.entrySet().stream()
                .map(e -> e.getKey() + ":" + e.getValue())
                .collect(Collectors.joining(","));
    }
}