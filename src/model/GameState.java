package model;

import view.ViewCommand;

/** Décrit l'état de la partie qui détermine les commandes activées dans l'interface. */
public interface GameState {
	
    /** Met à jour l'activation des boutons selon cet état. */
    void updateButtons(ViewCommand view);
    
}