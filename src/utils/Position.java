package utils;

/** Représente une coordonnée entière dans la grille de jeu. */
public class Position {

	private int x;
	private int y;
	/** Crée une position à partir de ses coordonnées horizontale et verticale. */
	public Position(int x, int y) {
		
		this.x = x;
		this.y = y;
		
	}
	/** Retourne la coordonnée horizontale. */
	public int getX() {
		return x;
	}

	/** Définit la coordonnée horizontale. */
	public void setX(int x) {
		this.x = x;
	}

	/** Retourne la coordonnée verticale. */
	public int getY() {
		return y;
	}

	/** Définit la coordonnée verticale. */
	public void setY(int y) {
		this.y = y;
	}
}
