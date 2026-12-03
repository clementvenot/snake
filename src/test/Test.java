package test;

import model.SimpleGame;

/** Point d'entrée de démonstration pour exécuter une partie simple. */
public class Test {

    /** Initialise puis lance la partie simple utilisée comme test manuel. */
    public static void main(String[] args) {

        SimpleGame game = new SimpleGame(5, 1000);

        game.init();
        game.launch();
        
        
    }
}