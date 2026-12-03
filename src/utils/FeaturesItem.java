package utils;

/** Regroupe le type et les coordonnées d'un objet placé sur la carte. */
public class FeaturesItem {

	
	private int x;
	private int y;
	private ItemType itemType;
	

	/** Crée les caractéristiques d'un objet à sa position et de son type donnés. */
	public FeaturesItem(int x, int y, ItemType itemType) {
		
		this.x = x;
		this.y = y;
		this.itemType = itemType;
	
	}
	/** Retourne l'abscisse de l'objet. */
	public int getX() {
		return x;
	}

	/** Définit l'abscisse de l'objet. */
	public void setX(int x) {
		this.x = x;
	}
	/** Retourne l'ordonnée de l'objet. */
	public int getY() {
		return y;
	}

	/** Définit l'ordonnée de l'objet. */
	public void setY(int y) {
		this.y = y;
	}
	/** Retourne le type de l'objet. */
	public ItemType getItemType() {
		return itemType;
	}

	/** Définit le type de l'objet. */
	public void setItemType(ItemType itemType) {
		this.itemType = itemType;
	}


	
	
}
