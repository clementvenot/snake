package model;

import java.util.ArrayList;

import utils.AgentAction;
import utils.FeaturesItem;
import utils.FeaturesSnake;
import utils.ItemType;
import utils.Position;

public class SnakeGame extends Game{

    private static final int INVINCIBILITY_DURATION = 30;
    private static final int INVINCIBILITY_ITEM_RESPAWN_DELAY = 60;
    private static final int SICKNESS_DURATION = 20;
    private static final int SICKNESS_ITEM_RESPAWN_DELAY = 60;
	
    private final InputMap map;
    private final AgentStrategy agentStrategy;
    private final AgentStrategy sickStrategy = new RandomAgentStrategy();

    private ArrayList<Snake> snakes;
    private ArrayList<FeaturesItem> items;
    private int invincibilityItemRespawnTurns;
    private int sicknessItemRespawnTurns;

    public SnakeGame(InputMap map, int maxTurn, long time) {
        this(map, maxTurn, time, new IASnakeStrategy());
    }

    public SnakeGame(InputMap map, int maxTurn, long time, AgentStrategy agentStrategy) {
        super(maxTurn, time);
        this.map = map;
        if (agentStrategy == null) {
            throw new IllegalArgumentException("agentStrategy must not be null");
        }
        this.agentStrategy = agentStrategy;
    }

	@Override
	protected void initializeGame() {
		snakes = new ArrayList<Snake>();
		for (FeaturesSnake featuresSnake : map.getStart_snakes()) {
			snakes.add(createSnake(featuresSnake));
		}

		items = new ArrayList<FeaturesItem>(map.getStart_items());
		ensureItemExists(ItemType.APPLE);
		ensureItemExists(ItemType.INVINCIBILITY_BALL);
		ensureItemExists(ItemType.SICK_BALL);
		invincibilityItemRespawnTurns = 0;
		sicknessItemRespawnTurns = 0;
	}

	protected Snake createSnake(FeaturesSnake featuresSnake) {
		return new Snake(featuresSnake);
	}

	@Override
	protected void takeTurn() {
	    updateInvincibilityItemRespawn();
	    updateSicknessItemRespawn();
	    ArrayList<Snake> protectedAtStart = new ArrayList<>();
	    ArrayList<Snake> sickAtStart = new ArrayList<>();
	    for (Snake snake : snakes) {
	        if (snake.isInvincible()) {
	            protectedAtStart.add(snake);
	        }
	        if (snake.isSick()) {
	            sickAtStart.add(snake);
	        }
	    }

	    // La liste peut changer si un serpent est éliminé pendant le tour.
	    for (Snake snake : new ArrayList<>(snakes)) {
	        if (!snakes.contains(snake)) {
	            continue;
	        }
	        if (!hasSafeMove(snake)) {
	            snakes.remove(snake);
	            continue;
	        }
	        AgentStrategy strategy = snake.isSick() ? sickStrategy : agentStrategy;
	        AgentAction action = strategy.chooseAction(snake, this);
	        if (action != null && isLegalMove(snake, action)) {
	            moveAgent(snake, action);
	        }
	    }

	    for (Snake snake : protectedAtStart) {
	        snake.decrementInvincibilityTurn();
	    }
	    for (Snake snake : sickAtStart) {
	        snake.decrementSicknessTurn();
	    }
	}

	private boolean hasSafeMove(Snake snake) {
	    for (AgentAction action : AgentAction.values()) {
	        if (isSafeMove(snake, action)) {
	            return true;
	        }
	    }
	    return false;
	}

	boolean isSafeMove(Snake agent, AgentAction action) {
	    if (!isLegalMove(agent, action)) {
	        return false;
	    }
	    Position next = getNextPosition(agent, action);
	    int x = next.getX();
	    int y = next.getY();
	    Snake otherSnake = findSnakeAt(x, y, agent);
	    return !map.get_walls()[x][y] && !occupiesBody(agent, x, y)
	            && (otherSnake == null || !otherSnake.isInvincible());
	}

	public boolean isLegalMove(Snake agent, AgentAction action) {
	    if (agent == null || action == null || agent.getPositions().isEmpty()) {
	        return false;
	    }
	    if (agent.getPositions().size() > 1 && isOpposite(action, agent.getLastAction())) {
	        return false;
	    }

	    Position nextPosition = getNextPosition(agent, action);
	    int nextX = nextPosition.getX();
	    int nextY = nextPosition.getY();
	    Snake otherSnake = findSnakeAt(nextX, nextY, agent);
	    return otherSnake == null
	            || otherSnake.isInvincible()
	            || agent.getPositions().size() > otherSnake.getPositions().size();
	}

	private boolean isOpposite(AgentAction action, AgentAction currentDirection) {
	    if (currentDirection == null) {
	        return false;
	    }
	    return (action == AgentAction.MOVE_UP && currentDirection == AgentAction.MOVE_DOWN)
	            || (action == AgentAction.MOVE_DOWN && currentDirection == AgentAction.MOVE_UP)
	            || (action == AgentAction.MOVE_LEFT && currentDirection == AgentAction.MOVE_RIGHT)
	            || (action == AgentAction.MOVE_RIGHT && currentDirection == AgentAction.MOVE_LEFT);
	}

	public void moveAgent(Snake agent, AgentAction action) {
	    if (!isLegalMove(agent, action)) {
	        return;
	    }

	    Position nextPosition = getNextPosition(agent, action);
	    int nextX = nextPosition.getX();
	    int nextY = nextPosition.getY();

	    if (map.get_walls()[nextX][nextY] || occupiesBody(agent, nextX, nextY)) {
	        snakes.remove(agent);
	        return;
	    }

	    Snake otherSnake = findSnakeAt(nextX, nextY, agent);
	    if (otherSnake != null) {
	        if (otherSnake.isInvincible()) {
	            snakes.remove(agent);
	            return;
	        }

	        snakes.remove(otherSnake);
	        for (int i = 0; i < otherSnake.getPositions().size(); i++) {
	            agent.grow();
	        }
	    }

	    ArrayList<Position> positions = agent.getPositions();
	    for (int i = positions.size() - 1; i > 0; i--) {
	        positions.get(i).setX(positions.get(i - 1).getX());
	        positions.get(i).setY(positions.get(i - 1).getY());
	    }

	    Position head = positions.get(0);
	    head.setX(nextX);
	    head.setY(nextY);
	    agent.setLastAction(action);

	    FeaturesItem eatenItem = findItemAt(nextX, nextY);
	    if (eatenItem != null && !agent.isSick()) {
	        items.remove(eatenItem);
	        if (eatenItem.getItemType() == ItemType.APPLE) {
	            agent.grow();
	            spawnItem(ItemType.APPLE);
	        } else if (eatenItem.getItemType() == ItemType.INVINCIBILITY_BALL) {
	            agent.activateInvincibility(INVINCIBILITY_DURATION);
	            invincibilityItemRespawnTurns = INVINCIBILITY_ITEM_RESPAWN_DELAY;
	        } else if (eatenItem.getItemType() == ItemType.SICK_BALL) {
	            agent.activateSickness(SICKNESS_DURATION);
	            sicknessItemRespawnTurns = SICKNESS_ITEM_RESPAWN_DELAY;
	        }
	    }
	}

	private Snake findSnakeAt(int x, int y, Snake excludedSnake) {
	    for (Snake snake : snakes) {
	        if (snake != excludedSnake && occupies(snake, x, y)) {
	            return snake;
	        }
	    }
	    return null;
	}

	private boolean occupies(Snake snake, int x, int y) {
	    for (Position position : snake.getPositions()) {
	        if (position.getX() == x && position.getY() == y) {
	            return true;
	        }
	    }
	    return false;
	}

	private boolean occupiesBody(Snake snake, int x, int y) {
	    for (int i = 1; i < snake.getPositions().size(); i++) {
	        Position position = snake.getPositions().get(i);
	        if (position.getX() == x && position.getY() == y) {
	            return true;
	        }
	    }
	    return false;
	}

	private FeaturesItem findItemAt(int x, int y) {
	    for (FeaturesItem item : items) {
	        if (item.getX() == x && item.getY() == y) {
	            return item;
	        }
	    }
	    return null;
	}

	private void ensureItemExists(ItemType itemType) {
	    for (FeaturesItem item : items) {
	        if (item.getItemType() == itemType) {
	            return;
	        }
	    }
	    spawnItem(itemType);
	}

	private void updateInvincibilityItemRespawn() {
	    if (invincibilityItemRespawnTurns == 0) {
	        return;
	    }

	    invincibilityItemRespawnTurns--;
	    if (invincibilityItemRespawnTurns == 0
	            && !spawnItem(ItemType.INVINCIBILITY_BALL)) {
	        invincibilityItemRespawnTurns = 1;
	    }
	}

	private void updateSicknessItemRespawn() {
	    if (sicknessItemRespawnTurns == 0) {
	        return;
	    }

	    sicknessItemRespawnTurns--;
	    if (sicknessItemRespawnTurns == 0 && !spawnItem(ItemType.SICK_BALL)) {
	        sicknessItemRespawnTurns = 1;
	    }
	}

	private boolean spawnItem(ItemType itemType) {
	    ArrayList<Position> availablePositions = new ArrayList<>();
	    for (int x = 0; x < map.getSizeX(); x++) {
	        for (int y = 0; y < map.getSizeY(); y++) {
	            if (map.get_walls()[x][y] || isOccupiedBySnake(x, y)
	                    || findItemAt(x, y) != null) {
	                continue;
	            }
	            availablePositions.add(new Position(x, y));
	        }
	    }

	    if (!availablePositions.isEmpty()) {
	        int randomIndex = (int) (Math.random() * availablePositions.size());
	        Position position = availablePositions.get(randomIndex);
	        items.add(new FeaturesItem(position.getX(), position.getY(), itemType));
	        return true;
	    }
	    return false;
	}

	private boolean isOccupiedBySnake(int x, int y) {
	    return findSnakeAt(x, y, null) != null;
	}

	/** Calcule la case suivante en appliquant le retour aux bords de la carte. */
	public Position getNextPosition(Snake snake, AgentAction action) {
	    Position head = snake.getPositions().get(0);
	    int x = head.getX();
	    int y = head.getY();

	    switch (action) {
	    case MOVE_UP:
	        y--;
	        break;
	    case MOVE_DOWN:
	        y++;
	        break;
	    case MOVE_LEFT:
	        x--;
	        break;
	    case MOVE_RIGHT:
	        x++;
	        break;
	    }

	    x = (x + map.getSizeX()) % map.getSizeX();
	    y = (y + map.getSizeY()) % map.getSizeY();
	    return new Position(x, y);
	}

	public ArrayList<Snake> getSnakes() {
	    return snakes;
	}

	public int getSizeX() {
	    return map.getSizeX();
	}

	public int getSizeY() {
	    return map.getSizeY();
	}

	public boolean isWall(int x, int y) {
	    return map.get_walls()[x][y];
	}

	public ArrayList<FeaturesItem> getItems() {
	    return items;
	}

	@Override
	protected boolean isGameOver() {
		return snakes == null || snakes.isEmpty();
	}

	@Override
	protected void gameOver() {
		System.out.println("Fin du jeu : tous les serpents ont été éliminés.");
	}

}
