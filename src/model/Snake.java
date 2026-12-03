package model;

import java.util.ArrayList;
import utils.AgentAction;
import utils.ColorSnake;
import utils.FeaturesSnake;
import utils.Position;

/** Représente un serpent et son état courant sur la carte. */
public class Snake {
	
	private ArrayList<Position> positions;
	private AgentAction lastAction;
	private ColorSnake colorSnake;
	private boolean isInvincible;
	private boolean isSick;
	private int invincibilityTurnsRemaining;
	
	/** Crée un serpent à partir de ses caractéristiques de départ. */
	public Snake (FeaturesSnake feature) {
		
		this.positions = new ArrayList<Position>();
		for (Position position : feature.getPositions()) {
			this.positions.add(new Position(position.getX(), position.getY()));
		}
		
		this.lastAction = feature.getLastAction();
		this.colorSnake = feature.getColorSnake();
		this.isInvincible = feature.isInvincible();
		this.isSick = feature.isSick();
		this.invincibilityTurnsRemaining = 0;
	}

	/** Retourne la liste des positions du serpent, tête en première position. */
	public ArrayList<Position> getPositions() {
		return positions;
	}
	/** Remplace la liste des positions du serpent. */
	public void setPositions(ArrayList<Position> positions) {
		this.positions = positions;
	}
	/** Retourne la dernière direction suivie par le serpent. */
	public AgentAction getLastAction() {
		return lastAction;
	}
	/** Définit la dernière direction suivie par le serpent. */
	public void setLastAction(AgentAction lastAction) {
		this.lastAction = lastAction;
	}
	/** Retourne la couleur associée au serpent. */
	public ColorSnake getColorSnake() {
		return colorSnake;
	}
	/** Définit la couleur associée au serpent. */
	public void setColorSnake(ColorSnake colorSnake) {
		this.colorSnake = colorSnake;
	}
	/** Indique si le serpent est actuellement invincible. */
	public boolean isInvincible() {
		return isInvincible;
	}
	/** Définit directement l'état d'invincibilité du serpent. */
	public void setInvincible(boolean isInvincible) {
		this.isInvincible = isInvincible;
	}
	/** Active l'invincibilité du serpent pour le nombre de tours indiqué. */
	public void activateInvincibility(int turns) {
		this.isInvincible = true;
		this.invincibilityTurnsRemaining = turns;
	}
	/** Décrémente la durée restante d'invincibilité et la désactive à son terme. */
	public void decrementInvincibilityTurn() {
		if (invincibilityTurnsRemaining > 0 && --invincibilityTurnsRemaining == 0) {
			isInvincible = false;
		}
	}
	/** Indique si le serpent est malade. */
	public boolean isSick() {
		return isSick;
	}
	/** Définit l'état de maladie du serpent. */
	public void setSick(boolean isSick) {
		this.isSick = isSick;
	}

	/** Déplace le serpent d'une case dans la direction de sa dernière action. */
	public void move() {
		if (positions.isEmpty()) { // si le serpent est vide
			return;
		}

		for (int i = positions.size() - 1; i > 0; i--) {
			Position previous = positions.get(i - 1);
			positions.get(i).setX(previous.getX());
			positions.get(i).setY(previous.getY());
		}

		Position head = positions.get(0);

		switch (lastAction) {
		case MOVE_UP:
			head.setY(head.getY() - 1);
			break;
		case MOVE_DOWN:
			head.setY(head.getY()+ 1);
			break;
		case MOVE_LEFT:
			head.setX(head.getX() - 1);
			break;
		case MOVE_RIGHT:
			head.setX(head.getX() + 1);
			break;
		default:
			break;
		}
	}

	/** Ajoute un segment à la queue du serpent. */
	public void grow() {
		if (positions.isEmpty()) {
			return;
		}

		Position tail = positions.get(positions.size() - 1);
		positions.add(new Position(tail.getX(), tail.getY()));
	}

}