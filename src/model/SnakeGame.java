package model;

import java.util.ArrayList;

import utils.AgentAction;
import utils.FeaturesItem;
import utils.FeaturesSnake;
import utils.ItemType;
import utils.Position;

/** Gère les tours, les déplacements, les collisions et les objets d'une partie de Snake. */
public class SnakeGame extends Game{

    private static final int INVINCIBILITY_DURATION = 30;
    private static final int INVINCIBILITY_ITEM_RESPAWN_DELAY = 60;
	
    private final InputMap map;
    private final AgentStrategy agentStrategy;

	// liste d'agent
    private ArrayList<Snake> snakes;
    private ArrayList<FeaturesItem> items;
    private int invincibilityItemRespawnTurns;

    /** Crée une partie de Snake utilisant la stratégie diagonale par défaut. */
    public SnakeGame(InputMap map, int maxTurn, long time) {
        this(map, maxTurn, time, new DiagonalAppleStrategy());
    }

    /** Crée une partie de Snake avec la stratégie de déplacement spécifiée. */
    public SnakeGame(InputMap map, int maxTurn, long time, AgentStrategy agentStrategy) {
        super(maxTurn, time);
        this.map = map;
        if (agentStrategy == null) {
            throw new IllegalArgumentException("agentStrategy must not be null");
        }
        this.agentStrategy = agentStrategy;
    }

	/** Initialise les serpents et les objets de la carte, en garantissant les objets requis. */
	@Override
	protected void initializeGame() {
		snakes = new ArrayList<Snake>();
		for (FeaturesSnake featuresSnake : map.getStart_snakes()) {
			snakes.add(createSnake(featuresSnake));
		}

		items = new ArrayList<FeaturesItem>(map.getStart_items());
		ensureItemExists(ItemType.APPLE);
		ensureItemExists(ItemType.INVINCIBILITY_BALL);
		invincibilityItemRespawnTurns = 0;
	}

	/** Construit un serpent à partir de ses caractéristiques initiales. */
	protected Snake createSnake(FeaturesSnake featuresSnake) {
		return new Snake(featuresSnake);
	}

	/** Met à jour les objets temporisés, choisit les actions et élimine les agents bloqués. */
	@Override
	protected void takeTurn() {
	    updateInvincibilityItemRespawn();
	    ArrayList<Snake> protectedAtStart = new ArrayList<>();
	    for (Snake snake : snakes) {
	        if (snake.isInvincible()) {
	            protectedAtStart.add(snake);
	        }
	    }

	    // La liste peut changer si un serpent est éliminé pendant le tour.
	    for (Snake snake : new ArrayList<>(snakes)) {
	        if (!snakes.contains(snake)) {
	            continue;
	        }
	        AgentAction action = agentStrategy.chooseAction(snake, this);
	        if (action != null && isLegalMove(snake, action)) {
	            moveAgent(snake, action);
	        } else if (!hasLegalMove(snake)) {
	            snakes.remove(snake);
	        }
	    }

	    for (Snake snake : protectedAtStart) {
	        snake.decrementInvincibilityTurn();
	    }
	}

	/** Indique si le serpent dispose d'au moins un déplacement légal. */
	private boolean hasLegalMove(Snake snake) {
	    for (AgentAction action : AgentAction.values()) {
	        if (isLegalMove(snake, action)) {
	            return true;
	        }
	    }
	    return false;
	}

	/** Vérifie qu'une action respecte les règles de direction, les murs et les collisions. */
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
	    if (map.get_walls()[nextX][nextY]) {
	        return false;
	    }
	    if (occupiesBody(agent, nextX, nextY)) {
	        return false;
	    }

	    Snake otherSnake = findSnakeAt(nextX, nextY, agent);
	    return otherSnake == null
	            || otherSnake.isInvincible()
	            || agent.getPositions().size() > otherSnake.getPositions().size();
	}

	/** Indique si l'action inverse la direction actuellement suivie. */
	private boolean isOpposite(AgentAction action, AgentAction currentDirection) {
	    if (currentDirection == null) {
	        return false;
	    }
	    return (action == AgentAction.MOVE_UP && currentDirection == AgentAction.MOVE_DOWN)
	            || (action == AgentAction.MOVE_DOWN && currentDirection == AgentAction.MOVE_UP)
	            || (action == AgentAction.MOVE_LEFT && currentDirection == AgentAction.MOVE_RIGHT)
	            || (action == AgentAction.MOVE_RIGHT && currentDirection == AgentAction.MOVE_LEFT);
	}

	/** Déplace un serpent, applique les collisions et traite l'objet éventuellement ramassé. */
	public void moveAgent(Snake agent, AgentAction action) {
	    if (!isLegalMove(agent, action)) {
	        return;
	    }

	    Position nextPosition = getNextPosition(agent, action);
	    int nextX = nextPosition.getX();
	    int nextY = nextPosition.getY();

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
	    if (eatenItem != null) {
	        items.remove(eatenItem);
	        if (eatenItem.getItemType() == ItemType.APPLE) {
	            agent.grow();
	            spawnItem(ItemType.APPLE);
	        } else if (eatenItem.getItemType() == ItemType.INVINCIBILITY_BALL) {
	            agent.activateInvincibility(INVINCIBILITY_DURATION);
	            invincibilityItemRespawnTurns = INVINCIBILITY_ITEM_RESPAWN_DELAY;
	        }
	    }
	}

	/** Recherche un serpent occupant la case, en ignorant éventuellement un serpent donné. */
	private Snake findSnakeAt(int x, int y, Snake excludedSnake) {
	    for (Snake snake : snakes) {
	        if (snake != excludedSnake && occupies(snake, x, y)) {
	            return snake;
	        }
	    }
	    return null;
	}

	/** Indique si une partie quelconque du serpent occupe la case indiquée. */
	private boolean occupies(Snake snake, int x, int y) {
	    for (Position position : snake.getPositions()) {
	        if (position.getX() == x && position.getY() == y) {
	            return true;
	        }
	    }
	    return false;
	}

	/** Indique si le corps du serpent, sans sa tête, occupe la case indiquée. */
	private boolean occupiesBody(Snake snake, int x, int y) {
	    for (int i = 1; i < snake.getPositions().size(); i++) {
	        Position position = snake.getPositions().get(i);
	        if (position.getX() == x && position.getY() == y) {
	            return true;
	        }
	    }
	    return false;
	}

	/** Recherche un objet placé sur la case indiquée. */
	private FeaturesItem findItemAt(int x, int y) {
	    for (FeaturesItem item : items) {
	        if (item.getX() == x && item.getY() == y) {
	            return item;
	        }
	    }
	    return null;
	}

	/** Crée un objet du type indiqué si aucun exemplaire n'est présent. */
	private void ensureItemExists(ItemType itemType) {
	    for (FeaturesItem item : items) {
	        if (item.getItemType() == itemType) {
	            return;
	        }
	    }
	    spawnItem(itemType);
	}

	/** Décompte le délai de réapparition de l'objet d'invincibilité et le fait réapparaître. */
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

	/** Place un objet sur une case libre et indique si le placement a réussi. */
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

	/** Indique si une case est occupée par un serpent. */
	private boolean isOccupiedBySnake(int x, int y) {
	    return findSnakeAt(x, y, null) != null;
	}

	/** Calcule la case suivante en appliquant le retour aux bords de la carte. */
	private Position getNextPosition(Snake snake, AgentAction action) {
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

	/** Retourne les serpents encore présents dans la partie. */
	public ArrayList<Snake> getSnakes() {
	    return snakes;
	}

	/** Retourne les objets encore présents sur la carte. */
	public ArrayList<FeaturesItem> getItems() {
	    return items;
	}

	/** Indique si la partie de Snake est terminée. */
	@Override
	protected boolean isGameOver() {
		return false;
	}

	/** Exécute les traitements de fin propres à la partie de Snake. */
	@Override
	protected void gameOver() {
	}

}
