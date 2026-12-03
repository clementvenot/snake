package model;

/** Reçoit les notifications de changement d'état émises par une partie. */
public interface GameObserver {

    /** Met à jour l'observateur à partir de l'état courant de la partie. */
    void update(Game game);
}