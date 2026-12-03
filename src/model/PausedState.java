package model;

import view.ViewCommand;

/** État d'une partie suspendue, qui peut être relancée ou avancée pas à pas. */
public class PausedState implements GameState{
	
    /** Active les commandes disponibles lorsque la partie est en pause. */
    @Override
    public void updateButtons(ViewCommand view) {

        view.getLaunchButton().setEnabled(true);
        view.getStepButton().setEnabled(true);
        view.getPauseButton().setEnabled(false);
        view.getRestartButton().setEnabled(true);
    }

}
