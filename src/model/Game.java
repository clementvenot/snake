package model;

import java.util.ArrayList;
import java.util.List;

/** Fournit le cycle de vie commun aux différents types de partie. */
public abstract class Game implements Runnable {

    protected int currentTurn;
    protected final int maxTurn;
    protected boolean isRunning;
    protected Thread thread;
    protected long time;
    private List<GameObserver> observers = new ArrayList<>();
    
    /** Crée une partie limitée en nombre de tours et configurée avec un délai entre les tours. */
    public Game(int maxTurn, long time) {
        this.maxTurn = maxTurn;
        this.time = time;
        this.currentTurn = 0;
        this.isRunning = false;
    }
    /** Retourne le numéro du tour courant. */
    public int getCurrentTurn() {
        return currentTurn;
    }
    /** Définit le délai en millisecondes entre deux tours automatiques. */
    public void setTime(long time) {
        this.time = time;
    }

    /** Réinitialise et initialise la partie, puis informe ses observateurs. */
    public void init() {
        currentTurn = 0;
        isRunning = true;
        initializeGame();
        notifyObservers();
    }

    /** Démarre l'exécution automatique de la partie dans un nouveau thread. */
    public void launch() {
        isRunning = true;
        thread = new Thread(this);
        thread.start();
    }

    /** Exécute un tour si la partie peut continuer, sinon déclenche sa fin. */
    public void step() {
        if (!isGameOver() && currentTurn < maxTurn) {
            currentTurn++;
            takeTurn();
            notifyObservers();
        } else {
            isRunning = false;
            gameOver();
            notifyObservers();
        }
    }

    /** Arrête l'exécution automatique de la partie. */
    public void pause() {
        isRunning = false;
    }

    /** Enchaîne les tours tant que la partie est active, en respectant le délai configuré. */
    @Override
    public void run() {
        while (isRunning) {
            step();

            try {
                Thread.sleep(time);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
    /** Ajoute un observateur qui recevra les mises à jour de la partie. */
    public void addObserver(GameObserver observer) {
        observers.add(observer);
    }

    /** Informe tous les observateurs de l'état courant de la partie. */
    public void notifyObservers() {
        for(GameObserver obs : observers) {
            obs.update(this);
        }
    }

    /** Prépare les données propres au jeu avant le premier tour. */
    protected abstract void initializeGame();

    /** Effectue les actions du tour courant. */
    protected abstract void takeTurn();

    /** Indique si les conditions de fin de partie sont atteintes. */
    protected abstract boolean isGameOver();

    /** Exécute les traitements propres à la fin de la partie. */
    protected abstract void gameOver();
}