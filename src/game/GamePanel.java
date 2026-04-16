package game;

import input.KeyboardHandler;
import logic.BotAI;
import logic.CollisionManager;
import logic.GameManager;
import logic.TileManager;
import model.Direction;
import model.Player;
import model.Tile;
import model.TileState;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;

public class GamePanel extends JPanel {
    private final GameFrame frame;

    private final int rows = 10;
    private final int cols = 14;
    private final int tileSize = 50;
    private final int offsetX = 150;
    private final int offsetY = 100;

    private final KeyboardHandler keyboardHandler;
    private final CollisionManager collisionManager;
    private final BotAI botAI;
    private final GameLoop gameLoop;
    private final GameManager gameManager;

    private TileManager tileManager;

    private GameState state = GameState.MENU;

    private Rectangle btnTwoPlayers;
    private Rectangle btnVsBot;
    private Rectangle btnInstruction;
    private Rectangle btnBackInstruction;
    private Rectangle btnResume;
    private Rectangle btnBackMenu;
    private Rectangle btnPlayAgain;
    private Rectangle btnExitMenu;

    public GamePanel(GameFrame frame) {
        this.frame = frame;

        setFocusable(true);
        setBackground(new Color(180, 225, 255));

        keyboardHandler = new KeyboardHandler();
        collisionManager = new CollisionManager();
        botAI = new BotAI(300);
        gameLoop = new GameLoop();
        gameManager = new GameManager(rows, cols);

        initButtons();
        setupKeyBindings();
        setupMouseListener();
        startLoop();
    }

    private void initButtons() {
        btnTwoPlayers = new Rectangle(370, 220, 260, 50);
        btnVsBot = new Rectangle(370, 290, 260, 50);
        btnInstruction = new Rectangle(370, 360, 260, 50);

        btnBackInstruction = new Rectangle(390, 600, 220, 45);

        btnResume = new Rectangle(390, 260, 220, 50);
        btnBackMenu = new Rectangle(390, 330, 220, 50);

        btnPlayAgain = new Rectangle(390, 300, 220, 50);
        btnExitMenu = new Rectangle(390, 370, 220, 50);
    }

    private void startLoop() {
        gameLoop.start(16, e -> {
            updateGame();
            repaint();
        });
    }

    private void setupMouseListener() {
        addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int x = e.getX();
                int y = e.getY();

                if (state == GameState.MENU) {
                    if (btnTwoPlayers.contains(x, y)) {
                        startGame(GameMode.TWO_PLAYERS);
                    } else if (btnVsBot.contains(x, y)) {
                        startGame(GameMode.VS_BOT);
                    } else if (btnInstruction.contains(x, y)) {
                        state = GameState.INSTRUCTION;
                    }
                } else if (state == GameState.INSTRUCTION) {
                    if (btnBackInstruction.contains(x, y)) {
                        state = GameState.MENU;
                    }
                } else if (state == GameState.PAUSED) {
                    if (btnResume.contains(x, y)) {
                        state = GameState.PLAYING;
                    } else if (btnBackMenu.contains(x, y)) {
                        state = GameState.MENU;
                    }
                } else if (state == GameState.GAME_OVER) {
                    if (btnPlayAgain.contains(x, y)) {
                        startGame(gameManager.getMode());
                    } else if (btnExitMenu.contains(x, y)) {
                        state = GameState.MENU;
                    }
                }
            }
        });
    }

    private void setupKeyBindings() {
        keyboardHandler.bind(this, "pressed W", KeyEvent.VK_W);
        keyboardHandler.bind(this, "pressed A", KeyEvent.VK_A);
        keyboardHandler.bind(this, "pressed S", KeyEvent.VK_S);
        keyboardHandler.bind(this, "pressed D", KeyEvent.VK_D);

        keyboardHandler.bind(this, "pressed UP", KeyEvent.VK_UP);
        keyboardHandler.bind(this, "pressed DOWN", KeyEvent.VK_DOWN);
        keyboardHandler.bind(this, "pressed LEFT", KeyEvent.VK_LEFT);
        keyboardHandler.bind(this, "pressed RIGHT", KeyEvent.VK_RIGHT);

        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("pressed P"), "pause_game");
        getActionMap().put("pause_game", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                if (state == GameState.PLAYING) {
                    state = GameState.PAUSED;
                } else if (state == GameState.PAUSED) {
                    state = GameState.PLAYING;
                }
            }
        });

        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("pressed ESCAPE"), "pause_game_escape");
        getActionMap().put("pause_game_escape", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                if (state == GameState.PLAYING) {
                    state = GameState.PAUSED;
                } else if (state == GameState.PAUSED) {
                    state = GameState.PLAYING;
                }
            }
        });
    }

    private void startGame(GameMode mode) {
        gameManager.initGame(mode);
        tileManager = new TileManager(gameManager.getMap());
        state = GameState.PLAYING;
        keyboardHandler.clearAll();
        requestFocusInWindow();
    }

    private void updateGame() {
        if (state != GameState.PLAYING) return;

        handlePlayerMovement();

        if (gameManager.getMode() == GameMode.VS_BOT && gameManager.getBot() != null) {
            botAI.update(gameManager.getBot(), gameManager.getMap());
        }

        tileManager.updateOccupancy(
                gameManager.getPlayer1(),
                gameManager.getPlayer2(),
                gameManager.getBot()
        );

        tileManager.updateTiles();

        collisionManager.checkPlayerDeath(gameManager.getPlayer1(), gameManager.getMap());

        if (gameManager.getPlayer2() != null) {
            collisionManager.checkPlayerDeath(gameManager.getPlayer2(), gameManager.getMap());
        }

        if (gameManager.getBot() != null) {
            collisionManager.checkPlayerDeath(gameManager.getBot(), gameManager.getMap());
        }

        if (gameManager.isGameOver()) {
            state = GameState.GAME_OVER;
        }
    }

    private void handlePlayerMovement() {
        Player player1 = gameManager.getPlayer1();
        Player player2 = gameManager.getPlayer2();
        Tile[][] map = gameManager.getMap();

        if (player1 != null && player1.isAlive()) {
            if (keyboardHandler.isPressed(KeyEvent.VK_W)) {
                player1.move(Direction.UP, map);
                keyboardHandler.consume(KeyEvent.VK_W);
            }
            if (keyboardHandler.isPressed(KeyEvent.VK_S)) {
                player1.move(Direction.DOWN, map);
                keyboardHandler.consume(KeyEvent.VK_S);
            }
            if (keyboardHandler.isPressed(KeyEvent.VK_A)) {
                player1.move(Direction.LEFT, map);
                keyboardHandler.consume(KeyEvent.VK_A);
            }
            if (keyboardHandler.isPressed(KeyEvent.VK_D)) {
                player1.move(Direction.RIGHT, map);
                keyboardHandler.consume(KeyEvent.VK_D);
            }
        }

        if (gameManager.getMode() == GameMode.TWO_PLAYERS && player2 != null && player2.isAlive()) {
            if (keyboardHandler.isPressed(KeyEvent.VK_UP)) {
                player2.move(Direction.UP, map);
                keyboardHandler.consume(KeyEvent.VK_UP);
            }
            if (keyboardHandler.isPressed(KeyEvent.VK_DOWN)) {
                player2.move(Direction.DOWN, map);
                keyboardHandler.consume(KeyEvent.VK_DOWN);
            }
            if (keyboardHandler.isPressed(KeyEvent.VK_LEFT)) {
                player2.move(Direction.LEFT, map);
                keyboardHandler.consume(KeyEvent.VK_LEFT);
            }
            if (keyboardHandler.isPressed(KeyEvent.VK_RIGHT)) {
                player2.move(Direction.RIGHT, map);
                keyboardHandler.consume(KeyEvent.VK_RIGHT);
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        switch (state) {
            case MENU -> drawMenu(g);
            case INSTRUCTION -> drawInstruction(g);
            case PLAYING -> drawGame(g);
            case PAUSED -> {
                drawGame(g);
                drawPauseOverlay(g);
            }
            case GAME_OVER -> {
                drawGame(g);
                drawGameOverOverlay(g);
            }
        }
    }

    private void drawMenu(Graphics g) {
        g.setColor(new Color(15, 40, 90));
        g.setFont(new Font("Arial", Font.BOLD, 42));
        g.drawString("VÙNG BĂNG TỬ THẦN", 255, 120);

        g.setFont(new Font("Arial", Font.PLAIN, 20));
        g.drawString("Chọn chế độ chơi", 410, 170);

        drawButton(g, btnTwoPlayers, "Chơi 2 người");
        drawButton(g, btnVsBot, "Chơi với máy");
        drawButton(g, btnInstruction, "Hướng dẫn");
    }

    private void drawInstruction(Graphics g) {
        g.setColor(new Color(15, 40, 90));
        g.setFont(new Font("Arial", Font.BOLD, 34));
        g.drawString("HƯỚNG DẪN CHƠI", 335, 90);

        g.setColor(Color.BLACK);
        g.setFont(new Font("Arial", Font.PLAIN, 20));

        int x = 120;
        int y = 150;
        int lineHeight = 35;

        g.drawString("- Người chơi di chuyển trên các ô băng.", x, y);
        g.drawString("- Khi bước lên ô băng, ô đó sẽ bắt đầu tính thời gian tồn tại.", x, y + lineHeight);
        g.drawString("- Sau một lúc, ô băng chuyển sang trạng thái nứt.", x, y + lineHeight * 2);
        g.drawString("- Sau thêm một khoảng thời gian, ô băng sẽ bị vỡ.", x, y + lineHeight * 3);
        g.drawString("- Nếu người chơi đứng trên ô đã vỡ thì sẽ chết.", x, y + lineHeight * 4);

        g.drawString("- Chế độ 2 người:", x, y + lineHeight * 6);
        g.drawString("  + Người chơi 1: W A S D", x + 30, y + lineHeight * 7);
        g.drawString("  + Người chơi 2: Phím mũi tên", x + 30, y + lineHeight * 8);

        g.drawString("- Chế độ chơi với máy:", x, y + lineHeight * 10);
        g.drawString("  + Người chơi: W A S D", x + 30, y + lineHeight * 11);
        g.drawString("  + Máy tự di chuyển", x + 30, y + lineHeight * 12);

        g.drawString("- P hoặc ESC để tạm dừng.", x, y + lineHeight * 14);

        drawButton(g, btnBackInstruction, "Quay lại");
    }

    private void drawGame(Graphics g) {
        drawHeader(g);
        drawMap(g, gameManager.getMap());
        drawPlayers(g);
        drawInfo(g);
    }

    private void drawHeader(Graphics g) {
        g.setColor(new Color(15, 40, 90));
        g.setFont(new Font("Arial", Font.BOLD, 26));
        g.drawString("VÙNG BĂNG TỬ THẦN", 330, 50);
    }

    private void drawMap(Graphics g, Tile[][] map) {
        if (map == null) return;

        for (int i = 0; i < map.length; i++) {
            for (int j = 0; j < map[0].length; j++) {
                Tile tile = map[i][j];

                switch (tile.getState()) {
                    case NORMAL -> g.setColor(new Color(220, 245, 255));
                    case CRACKED -> g.setColor(new Color(120, 190, 235));
                    case BROKEN -> g.setColor(new Color(50, 50, 50));
                }

                int x = offsetX + j * tileSize;
                int y = offsetY + i * tileSize;

                g.fillRect(x, y, tileSize, tileSize);
                g.setColor(Color.WHITE);
                g.drawRect(x, y, tileSize, tileSize);

                if (tile.getState() == TileState.CRACKED) {
                    g.setColor(Color.BLACK);
                    g.drawLine(x + 8, y + 8, x + 40, y + 40);
                    g.drawLine(x + 35, y + 6, x + 10, y + 35);
                    g.drawLine(x + 20, y + 5, x + 25, y + 42);
                }
            }
        }
    }

    private void drawPlayers(Graphics g) {
        drawPlayer(g, gameManager.getPlayer1());
        drawPlayer(g, gameManager.getPlayer2());
        drawPlayer(g, gameManager.getBot());
    }

    private void drawPlayer(Graphics g, Player player) {
        if (player == null || !player.isAlive()) return;

        int x = offsetX + player.getCol() * tileSize + 8;
        int y = offsetY + player.getRow() * tileSize + 8;

        g.setColor(player.getColor());
        g.fillOval(x, y, tileSize - 16, tileSize - 16);

        g.setColor(Color.BLACK);
        g.drawOval(x, y, tileSize - 16, tileSize - 16);
    }

    private void drawInfo(Graphics g) {
        g.setColor(Color.BLACK);
        g.setFont(new Font("Arial", Font.PLAIN, 18));

        g.drawString("P / ESC: Tạm dừng", 40, 100);
        g.drawString("Người chơi 1: W A S D", 40, 135);

        if (gameManager.getMode() == GameMode.TWO_PLAYERS) {
            g.drawString("Người chơi 2: Phím mũi tên", 40, 170);
        } else {
            g.drawString("Chế độ: Chơi với máy", 40, 170);
        }
    }

    private void drawPauseOverlay(Graphics g) {
        g.setColor(new Color(0, 0, 0, 160));
        g.fillRect(0, 0, getWidth(), getHeight());

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 34));
        g.drawString("TẠM DỪNG", 385, 200);

        drawButton(g, btnResume, "Tiếp tục");
        drawButton(g, btnBackMenu, "Về menu");
    }

    private void drawGameOverOverlay(Graphics g) {
        g.setColor(new Color(0, 0, 0, 170));
        g.fillRect(0, 0, getWidth(), getHeight());

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 34));
        g.drawString("GAME OVER", 375, 190);

        g.setFont(new Font("Arial", Font.PLAIN, 24));
        g.drawString(gameManager.getWinnerText(), 360, 245);

        drawButton(g, btnPlayAgain, "Chơi lại");
        drawButton(g, btnExitMenu, "Về menu");
    }

    private void drawButton(Graphics g, Rectangle rect, String text) {
        Graphics2D g2 = (Graphics2D) g;

        g2.setColor(new Color(40, 100, 180));
        g2.fillRoundRect(rect.x, rect.y, rect.width, rect.height, 20, 20);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial", Font.BOLD, 20));

        FontMetrics fm = g2.getFontMetrics();
        int textX = rect.x + (rect.width - fm.stringWidth(text)) / 2;
        int textY = rect.y + ((rect.height - fm.getHeight()) / 2) + fm.getAscent();

        g2.drawString(text, textX, textY);
    }
}
