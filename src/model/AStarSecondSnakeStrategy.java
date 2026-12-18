package model;

import utils.AgentAction;
import utils.Position;

public class AStarSecondSnakeStrategy extends AStarStrategy {

    @Override
    public AgentAction chooseAction(Snake agent, SnakeGame game) {
        Snake target = null;
        for (Snake snake : game.getSnakes()) {
            if (snake != agent) {
                target = snake;
                break;
            }
        }
        if (target == null || target.getPositions().isEmpty()) {
            return null;
        }

        Position nearestPosition = null;
        int nearestDistance = Integer.MAX_VALUE;
        Position head = agent.getPositions().get(0);

        for (Position position : target.getPositions()) {
            int dx = Math.abs(head.getX() - position.getX());
            int dy = Math.abs(head.getY() - position.getY());
            dx = Math.min(dx, game.getSizeX() - dx);
            dy = Math.min(dy, game.getSizeY() - dy);
            int distance = dx + dy;
            if (distance < nearestDistance) {
                nearestDistance = distance;
                nearestPosition = position;
            }
        }

        if (nearestPosition == null) {
            return null;
        }
        return findNextAction(agent, game, nearestPosition);
    }
}
