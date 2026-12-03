package model;

import view.ViewCommand;

/** État d'une partie en cours d'exécution automatique. */
public class PlayingState implements GameState{
	
    /** Active les commandes disponibles pendant le déroulement de la partie. */
    @Override
    public void updateButtons(ViewCommand view) {

        view.getLaunchButton().setEnabled(false);
        view.getStepButton().setEnabled(false);
        view.getPauseButton().setEnabled(true);
        view.getRestartButton().setEnabled(true);
    }

}
