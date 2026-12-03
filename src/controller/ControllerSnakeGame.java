package controller;

import model.InitialState;
import model.InputMap;
import model.SnakeGame;
import view.PanelSnakeGame;
import view.ViewCommand;
import view.ViewSnakeGame;

/** Assemble le contrôleur et les vues de la partie de Snake. */
public class ControllerSnakeGame extends AbstractController {

    /** Charge la carte par défaut et initialise l'interface de Snake. */
    public ControllerSnakeGame() {
        this(new InputMap("layouts/arena.lay"));
    }

    /** Construit la partie et ses vues à partir de la carte fournie. */
    private ControllerSnakeGame(InputMap map) {
        super(new SnakeGame(map, 10000, 500));

        PanelSnakeGame panel =
                new PanelSnakeGame(
                        map.getSizeX(),
                        map.getSizeY(),
                        map.get_walls(),
                        map.getStart_snakes(),
                        map.getStart_items());

        ViewSnakeGame viewGame = new ViewSnakeGame(panel);
        viewCommand = new ViewCommand();
        viewCommand.setController(this);
        setState(new InitialState());

        game.addObserver(viewGame);
        game.addObserver(viewCommand);
        game.init();
    }
}
