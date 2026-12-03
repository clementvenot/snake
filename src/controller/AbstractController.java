package controller;

import model.Game;
import model.GameState;
import model.PausedState;
import model.PlayingState;
import view.ViewCommand;

/** Centralise les commandes communes qui pilotent une partie depuis l'interface. */
public abstract class AbstractController {

	protected Game game;
	private GameState state;
	protected ViewCommand viewCommand;

	/** Associe le contrôleur à la partie qu'il doit piloter. */
	public AbstractController(Game game) {
	    this.game = game;
	}
	
	/** Définit l'état de l'interface et actualise les commandes correspondantes. */
	public void setState(GameState state) {
	    this.state = state;
	    state.updateButtons(viewCommand);
	}

    /** Redémarre la partie, la laisse en pause et met à jour l'état de l'interface. */
    public void restart() {
        game.init();
        game.pause();
        setState(new PausedState());
        
    }

    /** Fait avancer la partie d'un tour. */
    public void step() {
        game.step();
    }

    /** Lance la partie et indique à l'interface qu'elle est en cours. */
    public void play() {
        game.launch();
        setState(new PlayingState());
    }

    /** Suspend la partie et indique à l'interface qu'elle est en pause. */
    public void pause() {
        game.pause();
        setState(new PausedState());
    }

    /** Convertit la vitesse demandée en délai entre les tours de la partie. */
    public void setSpeed(double speed) {
        game.setTime((long)(1000 / speed));
    }
}
