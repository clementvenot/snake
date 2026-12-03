package model;

import utils.AgentAction;
import utils.FeaturesItem;
import utils.ItemType;
import utils.Position;

/** Oriente le serpent vers la pomme en alternant les axes de déplacement. */
public class DiagonalAppleStrategy implements AgentStrategy {

    /** Choisit un déplacement légal vers la pomme, ou une solution de repli. */
    @Override
    public AgentAction chooseAction(Snake snake, SnakeGame game) {
        if (snake.getPositions().isEmpty()) {
            return null;
        }

        FeaturesItem apple = null;
        for (FeaturesItem item : game.getItems()) {
            if (item.getItemType() == ItemType.APPLE) {
                apple = item;
                break;
            }
        }
        if (apple == null) {
            return null;
        }

        Position head = snake.getPositions().get(0);
        if (head.getX() == apple.getX() && head.getY() == apple.getY()) {
            return fallback(snake, game);
        }
        if (head.getY() == apple.getY()) {
            AgentAction straight = head.getX() < apple.getX()
                    ? AgentAction.MOVE_RIGHT : AgentAction.MOVE_LEFT;
            if (game.isLegalMove(snake, straight)) {
                return straight;
            }
            return fallback(snake, game);
        }

        AgentAction horizontal = head.getX() < apple.getX()
                ? AgentAction.MOVE_RIGHT : AgentAction.MOVE_LEFT;
        AgentAction vertical = head.getY() < apple.getY()
                ? AgentAction.MOVE_DOWN : AgentAction.MOVE_UP;
        AgentAction first = (head.getX() + head.getY()) % 2 == 0 ? horizontal : vertical;
        AgentAction second = first == horizontal ? vertical : horizontal;

        if (game.isLegalMove(snake, first)) {
            return first;
        }
        if (game.isLegalMove(snake, second)) {
            return second;
        }
        return fallback(snake, game);
    }

    /** Retourne le dernier déplacement légal, puis le premier déplacement légal disponible. */
    private AgentAction fallback(Snake snake, SnakeGame game) {
        AgentAction direction = snake.getLastAction();
        if (direction != null && game.isLegalMove(snake, direction)) {
            return direction;
        }
        for (AgentAction action : AgentAction.values()) {
            if (game.isLegalMove(snake, action)) {
                return action;
            }
        }
        return null;
    }
}