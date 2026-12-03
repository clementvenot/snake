package view;

import javax.swing.*;

import model.Game;
import model.GameObserver;

import java.awt.*;

/** Vue Swing minimale qui affiche le numéro de tour d'une partie. */
public class ViewSimpleGame implements GameObserver{

    private JFrame frame;
    private JLabel labelTurn;

    /** Crée et affiche la fenêtre contenant le numéro de tour. */
    public ViewSimpleGame() {

        frame = new JFrame();
        frame.setTitle("Snake");
        frame.setSize(new Dimension(700, 700));

        Dimension windowSize = frame.getSize();
        GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
        Point centerPoint = ge.getCenterPoint();

        int dx = centerPoint.x - windowSize.width / 2;
        int dy = centerPoint.y - windowSize.height / 2 - 350;

        frame.setLocation(dx, dy);

        labelTurn = new JLabel("Turn : 0", JLabel.CENTER);
        labelTurn.setFont(new Font("Arial", Font.BOLD, 30));

        frame.add(labelTurn);

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }

    /** Actualise le numéro de tour affiché. */
    public void setTurn(int turn) {
        labelTurn.setText("Turn : " + turn);
    }

	/** Met à jour l'affichage à la suite d'une notification de la partie. */
	@Override
	public void update(Game game) {
	    setTurn(game.getCurrentTurn());		
	}
}
