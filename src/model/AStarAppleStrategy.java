package model;

import utils.AgentAction;
import utils.FeaturesItem;
import utils.ItemType;
import utils.Position;

public class AStarAppleStrategy extends AStarStrategy {

    @Override
    public AgentAction chooseAction(Snake agent, SnakeGame game) {
        FeaturesItem target = null;
        for (FeaturesItem item : game.getItems()) {
            if (item.getItemType() == ItemType.APPLE) {
                target = item;
                break;
            }
        }
        if (target == null) {
            return null;
        }

        return findNextAction(
                agent,
                game,
                new Position(target.getX(), target.getY()));
    }
}
