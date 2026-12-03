package model;

/** Implémentation de démonstration qui affiche les étapes d'une partie dans la console. */
public class SimpleGame extends Game {

    /** Crée une partie de démonstration avec une limite de tours et un délai donnés. */
    public SimpleGame(int maxTurn, long time) {
        super(maxTurn, time);
    }

    /** Affiche le message d'initialisation de la partie. */
    @Override
    protected void initializeGame() {
        System.out.println("Initialisation du jeu");
    }

    /** Affiche le numéro du tour qui vient d'être exécuté. */
    @Override
    protected void takeTurn() {
        System.out.println("Tour " + currentTurn);
    }

    /** Indique si la partie de démonstration est terminée. */
    @Override
    protected boolean isGameOver() {
        return false;
    }

    /** Affiche le message de fin de partie. */
    @Override
    protected void gameOver() {
        System.out.println("Fin du jeu");
    }
}