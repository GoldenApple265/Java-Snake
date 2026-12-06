package snakegame;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.Math;
import java.awt.BorderLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;

import javax.swing.*;

import java.util.Random;
import javax.swing.JPanel;

public class GamePanel extends JPanel {
	
	private static final long serialVersionUID = 1L;
	
	static SnakeType Snake = new SnakeType("Indigo Snake", false, 100, new int[] {3, 101, 150}, new int[] {4, 124, 184}, "A pretty blue snake.");
	static MapType Map = new MapType("Valley", 450, 450, "A peaceful grassy landscape.");
	static FruitType Fruit = new FruitType("Apple", "A simple fruit that snakes seem to love.");
	
	static final int SCREEN_WIDTH = Map.mapWidth;
	static final int SCREEN_HEIGHT = Map.mapHeight;
	static final int UNIT_SIZE = 25;
	static final int GAME_UNITS = (SCREEN_WIDTH * SCREEN_HEIGHT)/UNIT_SIZE;
	static final int GAME_DELAY = 100;
	static final int MAP_WIDTH = SCREEN_WIDTH - UNIT_SIZE;
	static final int MAP_HEIGHT = SCREEN_HEIGHT - UNIT_SIZE;
	
	final int x[] = new int[GAME_UNITS];
	final int y[] = new int[GAME_UNITS];
	int bodyParts = 1;
	int fruitEaten;
	int score;
	int highScore = -1;
	int fruitX;
	int fruitY;
	double fruitSize = 25;
	int minFruitSize = 20;
	int maxFruitSize = 30;
	char direction = 'R';
	boolean isFruitIncreasing = true;
	boolean running = false;
	boolean canRestart = false;
	boolean canTurn = true;
	Timer gameTimer;
	Timer snakeTimer;
	Timer animationTimer;
	Random random;
	JButton myButton;
	
	GamePanel() {
		random = new Random();
		this.setPreferredSize(new Dimension(SCREEN_WIDTH, SCREEN_HEIGHT));
		this.setBackground(new Color(13, 189, 0));
		this.setFocusable(true);
		this.addKeyListener(new MyKeyAdapter());
		startGame();
	}
	
	public void startGame() {
		newSnake();
		newFruit();
		fruitEaten = 0;
		running = true;
		canRestart = false;
		gameTimer = new Timer(GAME_DELAY, gameTaskPerformer);
		gameTimer.start();
		snakeTimer = new Timer(Snake.speedDelay, snakeTaskPerformer);
		snakeTimer.start();
		animationTimer = new Timer(50, animationTaskPerformer);
		animationTimer.start();
		if (highScore == -1) {
			highScore = this.getHighScore();
		}
		System.out.println(Snake.name);
	}
	
	public void paintComponent(Graphics g) {
		super.paintComponent(g);
		draw(g);
		drawFruit(g);
	}
	
	public void drawFruit(Graphics g) {
		if (running) {
			// Increases and decreases the fruit size so it is animated
			/*
			if (isFruitIncreasing) {
				fruitSize += 0.5;
			}
			else if (isFruitIncreasing == false) {
				fruitSize -= 0.5;
			}
			if (fruitSize == maxFruitSize) {
				isFruitIncreasing = false;
			}
			else if (fruitSize == minFruitSize) {
				isFruitIncreasing = true;
			}
			*/
			
			// Makes sure fruit is centered
			int outerFruitOffset = (int) ((UNIT_SIZE - fruitSize) / 2);
			int innerFruitOffset = (int) ((UNIT_SIZE - (fruitSize - 8)) / 2);
			
			// Draws the fruit
			g.setColor(new Color(190, 0, 0));
			g.fillOval(fruitX + outerFruitOffset, fruitY + outerFruitOffset, (int) (fruitSize), (int) (fruitSize));
			g.setColor(new Color(212, 52, 13));
			g.fillOval(fruitX + innerFruitOffset, fruitY + innerFruitOffset, (int) (fruitSize - 8), (int) (fruitSize - 8));
		}
	}
	
	public void draw(Graphics g) {
		if(running) {
			//Draws the grid
			g.setColor(new Color(12, 156, 2));
			for(int i = 0; i < SCREEN_HEIGHT/UNIT_SIZE; i++) {
				g.drawLine(i*UNIT_SIZE, 0, i*UNIT_SIZE, SCREEN_HEIGHT);
				g.drawLine(0, i*UNIT_SIZE, i*SCREEN_WIDTH, i*UNIT_SIZE);
			}
			
			g.setColor(new Color(36, 130, 1));
			//Draws the left boarder
			g.fillRect(0, 0, UNIT_SIZE, SCREEN_HEIGHT);
			//Draws the right boarder
			g.fillRect(SCREEN_WIDTH - UNIT_SIZE, 0, UNIT_SIZE, SCREEN_HEIGHT);
			//Draws the bottom boarder
			g.fillRect(0, SCREEN_HEIGHT - UNIT_SIZE, SCREEN_WIDTH, UNIT_SIZE);
			//Draws the top boarder
			g.fillRect(0, 0, SCREEN_WIDTH, UNIT_SIZE);
			
			//Draws the snake
			for(int i = 0; i < bodyParts; i++) {
				if(i == 0) {
					g.setColor(new Color(Snake.headColor[0], Snake.headColor[1], Snake.headColor[2]));
					g.fillRect(x[i], y[i], UNIT_SIZE, UNIT_SIZE);
					
					//Prints the snake's location
					//System.out.println(x[i]);
					//System.out.println(y[i]);

				}
				else {
					if(i < Snake.bodyColor[1] - 5*i) {
						g.setColor(new Color(Snake.bodyColor[0], Snake.bodyColor[1]-5*i, Snake.bodyColor[2]));
						g.fillRect(x[i], y[i], UNIT_SIZE, UNIT_SIZE);
					}
					else {
						g.setColor(new Color(Snake.bodyColor[0], 0, Snake.bodyColor[1]));
						g.fillRect(x[i], y[i], UNIT_SIZE, UNIT_SIZE);
					}
				}
			}
			
			//Draws the score
			g.setColor(new Color(24, 80, 0));
			g.setFont(new Font("Verdana", Font.BOLD, 20));
			FontMetrics metrics = getFontMetrics(g.getFont());
			g.drawString("SCORE: " + score + "   HIGH SCORE: " + highScore, (SCREEN_WIDTH - metrics.stringWidth("SCORE: " + fruitEaten + "   HIGH SCORE: " + highScore))/2, g.getFont().getSize());
		}
		else {
			gameOver(g);
			canRestart = true;
		}
	}
	
	public void newFruit() {
		fruitX = (random.nextInt((SCREEN_WIDTH - 2 * UNIT_SIZE) / UNIT_SIZE) + 1) * UNIT_SIZE;
		fruitY = (random.nextInt((SCREEN_HEIGHT - 2 * UNIT_SIZE) / UNIT_SIZE) + 1) * UNIT_SIZE;
		
		//Changes the fruit location if it spawns under the snake
		for(int i = bodyParts; i > 0; i--) {
			if((fruitX == x[i]) && (fruitY  == y[i])) {
				fruitX = (random.nextInt((SCREEN_WIDTH - 2 * UNIT_SIZE) / UNIT_SIZE) + 1) * UNIT_SIZE;
				fruitY = (random.nextInt((SCREEN_HEIGHT - 2 * UNIT_SIZE) / UNIT_SIZE) + 1) * UNIT_SIZE;
				System.out.println("Fruit Shuffle!");
			}
		}
		//System.out.println(fruitX);
		//System.out.println(fruitY);
	}
	
	private void newSnake() {
		x[0] = 0 + 2*UNIT_SIZE;
		y[0] = 0 + 2*UNIT_SIZE;
		direction = 'R';
		bodyParts = 3;
	}
	
	public void move() {
		for(int i = bodyParts; i > 0; i--) {
			x[i] = x[i-1];
			y[i] = y[i-1];
			canTurn = true;
		}
		
		switch(direction) {
		case 'U':
			y[0] = y[0] - UNIT_SIZE;
			break;
		case 'D':
			y[0] = y[0] + UNIT_SIZE;
			break;
		case 'L':
			x[0] = x[0] - UNIT_SIZE;
			break;
		case 'R':
			x[0] = x[0] + UNIT_SIZE;
			break;
		}
		//System.out.println(x[0]);
	}
	
	public void checkFruit() {
		if((x[0] == fruitX) && (y[0] == fruitY)) {
			bodyParts++;
			fruitEaten++;
			newFruit();
		}
	}
	
	public int getHighScore() {
		FileReader readFile = null;
		BufferedReader reader = null;
		
		try {
			readFile = new FileReader("highscore.dat");
			reader = new BufferedReader(readFile);
			return reader.read();
		} 
		catch (Exception e) {
			return 0;
		}
		finally {
			try {
				if(reader != null) {
				reader.close();
				}
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
	}
	
	public void checkScore() {
		//System.out.println("highScore = " + highScore);
		//System.out.println("score = " + score);
		
		//Checks to see if the score is greater than the high score
		if(score > highScore) {
			//Updates the high score
			highScore = score;
			//creates a file to store the high score if there is not one already
			File scoreFile = new File("highscore.dat");
			if(!scoreFile.exists()) {
				try {
					scoreFile.createNewFile();
				} catch (IOException e) {
					e.printStackTrace();
				}
			}
			FileWriter writeFile = null;
			BufferedWriter writer = null;
			//Updates the file storing the high score
				try {
					writeFile = new FileWriter(scoreFile);
					writer = new BufferedWriter(writeFile);
					writer.write(this.highScore);
					System.out.println(this.highScore);
				} 
				catch (Exception e) {
					e.printStackTrace();

				}
				
				finally {

					try {
						if(writer != null) {
							writer.close();
							System.out.println("writer is null");
						}
					} catch (Exception e) {
							e.printStackTrace();
					}
					
			}
		}
	}
	
	public void checkCollisions() {
		//Checks if head collides with body
		for(int i = bodyParts; i > 0; i--) {
			if((x[0] == x[i]) && (y[0] == y[i])) {
				if(Snake.name != "Anaconda") {
					running = false;
				}
				System.out.println("Colided with body!");
			}
		}
		
		//Checks if head touches left boarder
		if (x[0] < 0 + UNIT_SIZE ) {
			running = false;
			System.out.println("Colided with left boarder!");
		}
		//Checks if head touches right boarder
		if (x[0] > SCREEN_WIDTH - 2 * UNIT_SIZE ) {
			running = false;
			System.out.println("Colided with right boarder!");
		}
		//Checks if head touches top boarder
				if (y[0] < 0 + UNIT_SIZE) {
					running = false;
					System.out.println("Colided with top boarder!");
		}
		//Checks if head touches bottom boarder
		if(y[0] > SCREEN_HEIGHT - 2*UNIT_SIZE ) {
			running = false;
			System.out.println("Colided with bottom boarder!");
		}
		
		if(running == false) {
			checkScore();
			gameTimer.stop();
			snakeTimer.stop();
		}
	}
	
	public void gameOver(Graphics g) {
		//Game over text
		g.setColor(new Color(24, 90, 0));
		g.setFont(new Font("Verdana", Font.BOLD, SCREEN_WIDTH/8));
		FontMetrics metrics1 = getFontMetrics(g.getFont());
		g.drawString("Game Over", (SCREEN_WIDTH - metrics1.stringWidth("Game Over"))/2, SCREEN_HEIGHT/(2) - SCREEN_HEIGHT/(6));
		
		g.setColor(new Color(24, 90, 0));
		g.setFont(new Font("Verdana", Font.BOLD, 30));
		FontMetrics metrics2 = getFontMetrics(g.getFont());
		g.drawString("Score: " + fruitEaten, (SCREEN_WIDTH - metrics2.stringWidth("SCORE: " + fruitEaten))/2, SCREEN_HEIGHT/(2) - SCREEN_HEIGHT/(24));
		
		g.setColor(new Color(24, 90, 0));
		g.setFont(new Font("Verdana", Font.BOLD, 30));
		FontMetrics metrics3 = getFontMetrics(g.getFont());
		g.drawString("High Score: " + this.highScore, (SCREEN_WIDTH - metrics3.stringWidth("High Score: " + this.highScore))/2, SCREEN_HEIGHT/(2) + SCREEN_HEIGHT/(24));
		
		g.setColor(new Color(36, 130, 1));
		//Draws the left boarder
		g.fillRect(0, 0, UNIT_SIZE, SCREEN_HEIGHT);
		//Draws the right boarder
		g.fillRect(SCREEN_WIDTH - UNIT_SIZE, 0, UNIT_SIZE, SCREEN_HEIGHT);
		//Draws the bottom boarder
		g.fillRect(0, SCREEN_HEIGHT - UNIT_SIZE, SCREEN_WIDTH, UNIT_SIZE);
		//Draws the top boarder
		g.fillRect(0, 0, SCREEN_WIDTH, UNIT_SIZE);
	}
	
	public void buttonPanel() {
		JPanel buttonPanel = new JPanel();
		myButton = new JButton("Click me");
		buttonPanel.add(myButton);
		
		myButton.addMouseListener(new MouseListener() {
			  public void mouseClicked(MouseEvent e) {
				  System.out.println("hello there");
			  }
			  public void mousePressed(MouseEvent e) {
				  
			  }
			  public void mouseReleased(MouseEvent e) {
				  
			  }
			  public void mouseEntered(MouseEvent e) {
				  
			  }
			  public void mouseExited(MouseEvent e) {
				  
			  }
		});
	}

	ActionListener gameTaskPerformer = new ActionListener() {
		public void actionPerformed(ActionEvent e) {
			if(running) {
				getHighScore();
			}
		}
	};
	
	ActionListener snakeTaskPerformer = new ActionListener() {
		public void actionPerformed(ActionEvent e) {
			if(running) {
				move();
				checkFruit();
				checkCollisions();
				score = fruitEaten;
				checkScore();
			}
			repaint();
		}
	};
	
	ActionListener animationTaskPerformer = new ActionListener() {
		public void actionPerformed(ActionEvent e) {
		}
	};
	
	public class MyKeyAdapter extends KeyAdapter{
		@Override
		public void keyPressed(KeyEvent e) {
			switch (e.getKeyCode()) {
			case KeyEvent.VK_LEFT:
				if (direction != 'R' && canTurn) {
					direction = 'L';
					canTurn = false;
				}
			break;
			case KeyEvent.VK_RIGHT:
				if (direction != 'L' && canTurn) {
					direction = 'R';
					canTurn = false;
				}
			break;
			case KeyEvent.VK_UP:
				if (direction != 'D' && canTurn) {
					direction = 'U';
					canTurn = false;
				}
			break;
			case KeyEvent.VK_DOWN:
				if (direction != 'U' && canTurn) {
					direction = 'D';
					canTurn = false;
				}
			break;
			case KeyEvent.VK_SPACE:
				if (canRestart == true) {
					startGame();
				}
				else if (canRestart == false) {
					System.out.println("no");
				}
			break;
			}
		}
	}
}
