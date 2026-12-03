package model;

import view.ViewCommand;

/** État initial d'une partie avant son premier lancement. */
public class InitialState implements GameState{
	
    /** Active les commandes de démarrage et de progression pas à pas. */
    @Override
    public void updateButtons(ViewCommand view) {

        view.getLaunchButton().setEnabled(true);
        view.getStepButton().setEnabled(true);
        view.getPauseButton().setEnabled(false);
        view.getRestartButton().setEnabled(false);
    }

}
