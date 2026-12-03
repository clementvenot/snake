package model;

import utils.AgentAction;

/** Définit la stratégie utilisée pour choisir l'action d'un serpent contrôlé par un agent. */
public interface AgentStrategy {

    /** Choisit la prochaine action de l'agent à partir de l'état courant du jeu. */
    AgentAction chooseAction(Snake agent, SnakeGame game);
}
