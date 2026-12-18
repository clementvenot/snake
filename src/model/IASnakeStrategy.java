package model;

import java.util.HashMap;
import java.util.Map;

import utils.AgentAction;

public class IASnakeStrategy implements AgentStrategy {

    public enum State {
        AGGRESSIVE,
        PASSIVE
    }

    private final Map<Snake, State> states = new HashMap<>();

    private final AStarSecondSnakeStrategy aggressiveStrategy =
            new AStarSecondSnakeStrategy();
    private final AStarAppleStrategy passiveStrategy =
            new AStarAppleStrategy();

    @Override
    public AgentAction chooseAction(Snake agent, SnakeGame game) {
        Snake opponent = findOpponent(agent, game);
        State state;
        if (opponent != null
                && agent.getPositions().size() > opponent.getPositions().size()) {
            state = State.AGGRESSIVE;
        } else {
            state = State.PASSIVE;
        }
        states.put(agent, state);

        AgentAction action = state == State.AGGRESSIVE
                ? aggressiveStrategy.chooseAction(agent, game)
                : passiveStrategy.chooseAction(agent, game);

        if (action != null) {
            return action;
        }

        return findSafeAction(agent, game);
    }

    public State getState(Snake snake) {
        return states.getOrDefault(snake, State.PASSIVE);
    }

    private Snake findOpponent(Snake agent, SnakeGame game) {
        for (Snake snake : game.getSnakes()) {
            if (snake != agent) {
                return snake;
            }
        }
        return null;
    }

    private AgentAction findSafeAction(Snake agent, SnakeGame game) {
        for (AgentAction action : AgentAction.values()) {
            if (game.isSafeMove(agent, action)) {
                return action;
            }
        }
        return null;
    }
}
