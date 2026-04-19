package traffic_simulation_spring.traffic_simulation_spring.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import traffic_simulation_spring.traffic_simulation_spring.dto.*;
import traffic_simulation_spring.traffic_simulation_spring.model.GameRound;
import traffic_simulation_spring.traffic_simulation_spring.model.Player;
import traffic_simulation_spring.traffic_simulation_spring.repository.GameRoundRepository;
import traffic_simulation_spring.traffic_simulation_spring.repository.PlayerRepository;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GameServiceTest {

    @Mock
    private MaxFlowService maxFlowService;

    @Mock
    private PlayerRepository playerRepository;

    @Mock
    private GameRoundRepository gameRoundRepository;

    @InjectMocks
    private GameService gameService;

    private AnswerRequest buildRequest(String playerName, String roundId, int answer) {
        AnswerRequest req = new AnswerRequest();
        req.setPlayerName(playerName);
        req.setRoundId(roundId);
        req.setPlayerAnswer(answer);
        return req;
    }

    private Player buildPlayer(String name, int correct, int total) {
        Player p = new Player();
        p.setId(1L);
        p.setName(name);
        p.setCorrectAnswers(correct);
        p.setTotalRounds(total);
        return p;
    }

    private void setupMaxFlowMocks(int flowValue, long ffTime, long ekTime) {
        MaxFlowService.AlgorithmResult ffResult =
                new MaxFlowService.AlgorithmResult(flowValue, ffTime);
        MaxFlowService.AlgorithmResult ekResult =
                new MaxFlowService.AlgorithmResult(flowValue, ekTime);

        when(maxFlowService.buildGraph(any())).thenReturn(new int[9][9]);
        when(maxFlowService.runFordFulkerson(any())).thenReturn(ffResult);
        when(maxFlowService.runEdmondsKarp(any())).thenReturn(ekResult);
    }

    // newRound
    @Test
    @DisplayName("newRound() returns a state with a non-null roundId")
    void newRound_returnsNonNullRoundId() {
        GameStateDTO state = gameService.newRound();
        assertNotNull(state.getRoundId());
        assertFalse(state.getRoundId().isBlank());
    }

    @Test
    @DisplayName("newRound() returns all 9 nodes")
    void newRound_returnsAllNineNodes() {
        GameStateDTO state = gameService.newRound();
        assertEquals(9, state.getNodes().size());
        assertTrue(state.getNodes().containsAll(Arrays.asList("A","B","C","D","E","F","G","H","T")));
    }

    @Test
    @DisplayName("newRound() returns 13 edges")
    void newRound_returnsThirteenEdges() {
        GameStateDTO state = gameService.newRound();
        assertEquals(13, state.getEdges().size());
    }

    @Test
    @DisplayName("newRound() edge capacities are between 5 and 15")
    void newRound_capacitiesInRange() {
        for (int i = 0; i < 20; i++) {
            GameStateDTO state = gameService.newRound();
            for (EdgeDTO edge : state.getEdges()) {
                assertTrue(edge.getCapacity() >= 5,
                        "Capacity should be >= 5 but was " + edge.getCapacity());
                assertTrue(edge.getCapacity() <= 15,
                        "Capacity should be <= 15 but was " + edge.getCapacity());
            }
        }
    }

    @Test
    @DisplayName("newRound() generates different roundIds each time")
    void newRound_generatesUniqueRoundIds() {
        GameStateDTO state1 = gameService.newRound();
        GameStateDTO state2 = gameService.newRound();
        assertNotEquals(state1.getRoundId(), state2.getRoundId());
    }

    @Test
    @DisplayName("newRound() capacities map contains all 13 edge keys")
    void newRound_capacitiesMapHasAllEdgeKeys() {
        GameStateDTO state = gameService.newRound();
        Map<String, Integer> caps = state.getCapacities();

        List<String> expectedKeys = Arrays.asList(
                "A->B","A->C","A->D",
                "B->E","B->F",
                "C->E","C->F",
                "D->F",
                "E->G","E->H",
                "F->H",
                "G->T","H->T"
        );
        for (String key : expectedKeys) {
            assertTrue(caps.containsKey(key), "Missing capacity key: " + key);
        }
    }

    @Test
    @DisplayName("newRound() edges have valid from/to node names")
    void newRound_edgesHaveValidNodeNames() {
        Set<String> validNodes = new HashSet<>(Arrays.asList("A","B","C","D","E","F","G","H","T"));
        GameStateDTO state = gameService.newRound();

        for (EdgeDTO edge : state.getEdges()) {
            assertTrue(validNodes.contains(edge.getFrom()),
                    "Invalid 'from' node: " + edge.getFrom());
            assertTrue(validNodes.contains(edge.getTo()),
                    "Invalid 'to' node: " + edge.getTo());
        }
    }

    // validation tests answer
    @Test
    @DisplayName("submitAnswer() throws when playerName is null")
    void submitAnswer_throwsOnNullPlayerName() {
        AnswerRequest req = buildRequest(null, "some-round-id", 10);
        assertThrows(IllegalArgumentException.class,
                () -> gameService.submitAnswer(req));
    }

    @Test
    @DisplayName("submitAnswer() throws when playerName is blank")
    void submitAnswer_throwsOnBlankPlayerName() {
        AnswerRequest req = buildRequest("   ", "some-round-id", 10);
        assertThrows(IllegalArgumentException.class,
                () -> gameService.submitAnswer(req));
    }

    @Test
    @DisplayName("submitAnswer() throws when roundId is null")
    void submitAnswer_throwsOnNullRoundId() {
        AnswerRequest req = buildRequest("Alice", null, 10);
        assertThrows(IllegalArgumentException.class,
                () -> gameService.submitAnswer(req));
    }

    @Test
    @DisplayName("submitAnswer() throws when roundId is blank")
    void submitAnswer_throwsOnBlankRoundId() {
        AnswerRequest req = buildRequest("Alice", "  ", 10);
        assertThrows(IllegalArgumentException.class,
                () -> gameService.submitAnswer(req));
    }

    @Test
    @DisplayName("submitAnswer() throws when playerAnswer is negative")
    void submitAnswer_throwsOnNegativeAnswer() {
        AnswerRequest req = buildRequest("Alice", "some-round-id", -5);
        assertThrows(IllegalArgumentException.class,
                () -> gameService.submitAnswer(req));
    }

    @Test
    @DisplayName("submitAnswer() throws when roundId does not exist")
    void submitAnswer_throwsOnUnknownRoundId() {
        AnswerRequest req = buildRequest("Alice", "non-existent-id", 10);
        assertThrows(IllegalArgumentException.class,
                () -> gameService.submitAnswer(req));
    }


    // correct answer tests
    @Test
    @DisplayName("submitAnswer() returns WIN outcome when answer is correct")
    void submitAnswer_returnsWinWhenCorrect() {
        GameStateDTO state = gameService.newRound();
        setupMaxFlowMocks(20, 1L, 1L);

        Player player = buildPlayer("Alice", 0, 0);
        when(playerRepository.findByName("Alice")).thenReturn(Optional.of(player));
        when(playerRepository.save(any())).thenReturn(player);
        when(gameRoundRepository.save(any())).thenReturn(new GameRound());

        AnswerRequest req = buildRequest("Alice", state.getRoundId(), 20);
        AnswerResult result = gameService.submitAnswer(req);

        assertEquals("WIN", result.getOutcome());
        assertTrue(result.isCorrect());
        assertEquals(20, result.getCorrectAnswer());
        assertEquals(20, result.getPlayerAnswer());
    }

    @Test
    @DisplayName("submitAnswer() returns LOSE outcome when answer is wrong")
    void submitAnswer_returnsLoseWhenWrong() {
        GameStateDTO state = gameService.newRound();
        setupMaxFlowMocks(20, 1L, 1L);

        Player player = buildPlayer("Bob", 0, 0);
        when(playerRepository.findByName("Bob")).thenReturn(Optional.of(player));
        when(playerRepository.save(any())).thenReturn(player);
        when(gameRoundRepository.save(any())).thenReturn(new GameRound());

        AnswerRequest req = buildRequest("Bob", state.getRoundId(), 99);
        AnswerResult result = gameService.submitAnswer(req);

        assertEquals("LOSE", result.getOutcome());
        assertFalse(result.isCorrect());
        assertEquals(20, result.getCorrectAnswer());
        assertEquals(99, result.getPlayerAnswer());
    }

    @Test
    @DisplayName("submitAnswer() answer of 0 is accepted as valid")
    void submitAnswer_zeroAnswerIsValid() {
        GameStateDTO state = gameService.newRound();
        setupMaxFlowMocks(15, 1L, 1L);

        Player player = buildPlayer("Carol", 0, 0);
        when(playerRepository.findByName("Carol")).thenReturn(Optional.of(player));
        when(playerRepository.save(any())).thenReturn(player);
        when(gameRoundRepository.save(any())).thenReturn(new GameRound());

        AnswerRequest req = buildRequest("Carol", state.getRoundId(), 0);
        AnswerResult result = gameService.submitAnswer(req);

        assertNotNull(result);
        assertEquals("LOSE", result.getOutcome());
        assertEquals(0, result.getPlayerAnswer());
    }

    // player persistence tests
    @Test
    @DisplayName("submitAnswer() creates a new player if one does not exist")
    void submitAnswer_createsNewPlayerWhenNotFound() {
        GameStateDTO state = gameService.newRound();
        setupMaxFlowMocks(10, 1L, 1L);

        when(playerRepository.findByName("NewPlayer")).thenReturn(Optional.empty());
        when(playerRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(gameRoundRepository.save(any())).thenReturn(new GameRound());

        AnswerRequest req = buildRequest("NewPlayer", state.getRoundId(), 5);
        gameService.submitAnswer(req);

        verify(playerRepository, times(2)).save(any(Player.class));
    }

    @Test
    @DisplayName("submitAnswer() reuses existing player")
    void submitAnswer_reusesExistingPlayer() {
        GameStateDTO state = gameService.newRound();
        setupMaxFlowMocks(10, 1L, 1L);

        Player existing = buildPlayer("Alice", 3, 5);
        when(playerRepository.findByName("Alice")).thenReturn(Optional.of(existing));
        when(playerRepository.save(any())).thenReturn(existing);
        when(gameRoundRepository.save(any())).thenReturn(new GameRound());

        AnswerRequest req = buildRequest("Alice", state.getRoundId(), 10);
        gameService.submitAnswer(req);

        verify(playerRepository, times(1)).save(any(Player.class));
    }

    @Test
    @DisplayName("submitAnswer() increments correctAnswers when answer is right")
    void submitAnswer_incrementsCorrectAnswers() {
        GameStateDTO state = gameService.newRound();
        setupMaxFlowMocks(10, 1L, 1L);

        Player player = buildPlayer("Alice", 2, 4);
        when(playerRepository.findByName("Alice")).thenReturn(Optional.of(player));
        when(playerRepository.save(any())).thenReturn(player);
        when(gameRoundRepository.save(any())).thenReturn(new GameRound());

        AnswerRequest req = buildRequest("Alice", state.getRoundId(), 10);
        gameService.submitAnswer(req);

        assertEquals(3, player.getCorrectAnswers());
        assertEquals(5, player.getTotalRounds());
    }

    @Test
    @DisplayName("submitAnswer() does NOT increment correctAnswers when answer is wrong")
    void submitAnswer_doesNotIncrementCorrectAnswersOnWrongAnswer() {
        GameStateDTO state = gameService.newRound();
        setupMaxFlowMocks(10, 1L, 1L);

        Player player = buildPlayer("Alice", 2, 4);
        when(playerRepository.findByName("Alice")).thenReturn(Optional.of(player));
        when(playerRepository.save(any())).thenReturn(player);
        when(gameRoundRepository.save(any())).thenReturn(new GameRound());

        AnswerRequest req = buildRequest("Alice", state.getRoundId(), 99);
        gameService.submitAnswer(req);

        assertEquals(2, player.getCorrectAnswers());
        assertEquals(5, player.getTotalRounds());
    }

    @Test
    @DisplayName("submitAnswer() always increments totalRounds regardless of correctness")
    void submitAnswer_alwaysIncrementsTotalRounds() {
        // Wrong answer
        GameStateDTO state1 = gameService.newRound();
        setupMaxFlowMocks(10, 1L, 1L);
        Player player1 = buildPlayer("Dave", 0, 0);
        when(playerRepository.findByName("Dave")).thenReturn(Optional.of(player1));
        when(playerRepository.save(any())).thenReturn(player1);
        when(gameRoundRepository.save(any())).thenReturn(new GameRound());
        gameService.submitAnswer(buildRequest("Dave", state1.getRoundId(), 999));
        assertEquals(1, player1.getTotalRounds());

        // Correct answer
        GameStateDTO state2 = gameService.newRound();
        when(playerRepository.findByName("Dave")).thenReturn(Optional.of(player1));
        gameService.submitAnswer(buildRequest("Dave", state2.getRoundId(), 10));
        assertEquals(2, player1.getTotalRounds());
    }


    //  round persistence tests
    @Test
    @DisplayName("submitAnswer() saves a GameRound to the repository")
    void submitAnswer_savesGameRound() {
        GameStateDTO state = gameService.newRound();
        setupMaxFlowMocks(10, 2L, 3L);

        Player player = buildPlayer("Alice", 0, 0);
        when(playerRepository.findByName("Alice")).thenReturn(Optional.of(player));
        when(playerRepository.save(any())).thenReturn(player);
        when(gameRoundRepository.save(any())).thenReturn(new GameRound());

        gameService.submitAnswer(buildRequest("Alice", state.getRoundId(), 10));

        verify(gameRoundRepository, times(1)).save(any(GameRound.class));
    }

    @Test
    @DisplayName("submitAnswer() records algorithm timing in result")
    void submitAnswer_recordsAlgorithmTiming() {
        GameStateDTO state = gameService.newRound();
        setupMaxFlowMocks(10, 5L, 8L);

        Player player = buildPlayer("Alice", 0, 0);
        when(playerRepository.findByName("Alice")).thenReturn(Optional.of(player));
        when(playerRepository.save(any())).thenReturn(player);
        when(gameRoundRepository.save(any())).thenReturn(new GameRound());

        AnswerResult result = gameService.submitAnswer(
                buildRequest("Alice", state.getRoundId(), 10));

        assertEquals(5L, result.getFordFulkersonTimeMs());
        assertEquals(8L, result.getEdmondsKarpTimeMs());
    }

    @Test
    @DisplayName("submitAnswer() removes round from active rounds after submission")
    void submitAnswer_removesRoundAfterSubmission() {
        GameStateDTO state = gameService.newRound();
        setupMaxFlowMocks(10, 1L, 1L);

        Player player = buildPlayer("Alice", 0, 0);
        when(playerRepository.findByName("Alice")).thenReturn(Optional.of(player));
        when(playerRepository.save(any())).thenReturn(player);
        when(gameRoundRepository.save(any())).thenReturn(new GameRound());

        gameService.submitAnswer(buildRequest("Alice", state.getRoundId(), 10));

        assertThrows(IllegalArgumentException.class,
                () -> gameService.submitAnswer(
                        buildRequest("Alice", state.getRoundId(), 10)));
    }

    @Test
    @DisplayName("submitAnswer() result contains correct playerName")
    void submitAnswer_resultContainsPlayerName() {
        GameStateDTO state = gameService.newRound();
        setupMaxFlowMocks(10, 1L, 1L);

        Player player = buildPlayer("Alice", 0, 0);
        when(playerRepository.findByName("Alice")).thenReturn(Optional.of(player));
        when(playerRepository.save(any())).thenReturn(player);
        when(gameRoundRepository.save(any())).thenReturn(new GameRound());

        AnswerResult result = gameService.submitAnswer(
                buildRequest("Alice", state.getRoundId(), 10));

        assertEquals("Alice", result.getPlayerName());
    }

    // algorithm disagreement test
    @Test
    @DisplayName("submitAnswer() throws when algorithms disagree on max flow")
    void submitAnswer_throwsWhenAlgorithmsDisagree() {
        GameStateDTO state = gameService.newRound();

        when(maxFlowService.buildGraph(any())).thenReturn(new int[9][9]);
        when(maxFlowService.runFordFulkerson(any()))
                .thenReturn(new MaxFlowService.AlgorithmResult(10, 1L));
        when(maxFlowService.runEdmondsKarp(any()))
                .thenReturn(new MaxFlowService.AlgorithmResult(15, 1L));

        assertThrows(IllegalStateException.class,
                () -> gameService.submitAnswer(
                        buildRequest("Alice", state.getRoundId(), 10)));
    }

    // getLeaderboard
    @Test
    @DisplayName("getLeaderboard() returns empty list when no players exist")
    void getLeaderboard_returnsEmptyWhenNoPlayers() {
        when(playerRepository.findAll()).thenReturn(Collections.emptyList());
        List<LeaderboardEntry> board = gameService.getLeaderboard();
        assertNotNull(board);
        assertTrue(board.isEmpty());
    }

    @Test
    @DisplayName("getLeaderboard() returns entries sorted by correctAnswers descending")
    void getLeaderboard_sortedByCorrectAnswersDescending() {
        Player p1 = buildPlayer("Alice", 5, 10);
        Player p2 = buildPlayer("Bob",   2, 10);
        Player p3 = buildPlayer("Carol", 8, 10);

        when(playerRepository.findAll()).thenReturn(Arrays.asList(p1, p2, p3));

        List<LeaderboardEntry> board = gameService.getLeaderboard();

        assertEquals(3, board.size());
        assertEquals("Carol", board.get(0).name());
        assertEquals("Alice", board.get(1).name());
        assertEquals("Bob",   board.get(2).name());
    }

    @Test
    @DisplayName("getLeaderboard() maps player fields correctly")
    void getLeaderboard_mapsFieldsCorrectly() {
        Player p = buildPlayer("Alice", 7, 12);
        when(playerRepository.findAll()).thenReturn(List.of(p));

        List<LeaderboardEntry> board = gameService.getLeaderboard();

        assertEquals(1, board.size());
        assertEquals("Alice", board.get(0).name());
        assertEquals(7,       board.get(0).correctAnswers());
        assertEquals(12,      board.get(0).totalRounds());
    }

    @Test
    @DisplayName("getLeaderboard() handles single player correctly")
    void getLeaderboard_singlePlayer() {
        Player p = buildPlayer("Solo", 3, 3);
        when(playerRepository.findAll()).thenReturn(List.of(p));

        List<LeaderboardEntry> board = gameService.getLeaderboard();

        assertEquals(1, board.size());
        assertEquals("Solo", board.get(0).name());
    }
}
