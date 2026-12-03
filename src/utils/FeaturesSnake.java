package utils;

import java.util.ArrayList;


/** Regroupe les caractéristiques initiales ou affichables d'un serpent. */
public class FeaturesSnake {



	ArrayList<Position> positions;
	
	private AgentAction lastAction;
	
	ColorSnake colorSnake;
	
	boolean isInvincible;
	boolean isSick;
	
	/** Crée les caractéristiques du serpent avec sa position, sa direction et ses états. */
	public FeaturesSnake(ArrayList<Position> positions, AgentAction lastAction, ColorSnake colorSnake, boolean isInvincible, boolean isSick) {
		
		this.positions = positions;
		this.colorSnake = colorSnake;
		this.lastAction = lastAction;
		
		this.isInvincible = isInvincible;
		
		this.isSick = isSick;
		
	}
		
	
	/** Retourne les positions des segments du serpent, tête en premier. */
	public ArrayList<Position> getPositions() {
		return positions;
	}

	/** Définit les positions des segments du serpent. */
	public void setPositions(ArrayList<Position> positions) {
		this.positions = positions;
	}




	/** Retourne la couleur du serpent. */
	public ColorSnake getColorSnake() {
		return colorSnake;
	}

	/** Définit la couleur du serpent. */
	public void setColorSnake(ColorSnake colorSnake) {
		this.colorSnake = colorSnake;
	}
	/** Indique si le serpent est invincible. */
	public boolean isInvincible() {
		return isInvincible;
	}

	/** Définit l'état d'invincibilité du serpent. */
	public void setInvincible(boolean isInvincible) {
		this.isInvincible = isInvincible;
	}
	/** Indique si le serpent est malade. */
	public boolean isSick() {
		return isSick;
	}

	/** Définit l'état de maladie du serpent. */
	public void setSick(boolean isSick) {
		this.isSick = isSick;
	}
	/** Retourne la dernière action effectuée par le serpent. */
	public AgentAction getLastAction() {
		return lastAction;
	}

	/** Définit la dernière action effectuée par le serpent. */
	public void setLastAction(AgentAction lastAction) {
		this.lastAction = lastAction;
	}

}
