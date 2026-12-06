package snakegame;

public class SnakeType {
	
	String name;
	boolean canOverlap;
	int speedDelay;
	int[] headColor;
	int[] bodyColor;

	String description;
	
	public SnakeType(String name, boolean canOverlap, int speedDelay, int[] headColor, int[] bodyColor, String description) {
		this.name = name;
		this.canOverlap = canOverlap;
		this.speedDelay = speedDelay;
		this.headColor = headColor;
		this.bodyColor = bodyColor;
		this.description = description;
	}
}
