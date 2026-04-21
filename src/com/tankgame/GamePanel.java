package com.tankgame;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * 游戏面板 - 游戏的核心组件
 */
public class GamePanel extends JPanel implements Runnable {
    // 游戏状态常量
    public static final int GAME_STATE_MENU = 0;
    public static final int GAME_STATE_PLAYING = 1;
    public static final int GAME_STATE_PAUSED = 2;
    public static final int GAME_STATE_GAME_OVER = 3;
    
    // 游戏设置
    public static final int TILE_SIZE = 32;
    public static final int MAP_WIDTH = 25;
    public static final int MAP_HEIGHT = 20;
    public static final int SCREEN_WIDTH = MAP_WIDTH * TILE_SIZE;
    public static final int SCREEN_HEIGHT = MAP_HEIGHT * TILE_SIZE;
    
    // 游戏状态
    private int gameState = GAME_STATE_MENU;
    private int currentMenuOption = 0;
    private boolean isFullScreen = false;
    
    // 游戏数据
    private int score = 0;
    private int lives = 3;
    private int level = 1;
    private int enemiesKilled = 0;
    private int enemiesToKill = 10;
    
    // 游戏对象
    private PlayerTank player;
    private List<EnemyTank> enemies;
    private List<Bullet> bullets;
    private List<Explosion> explosions;
    private List<PowerUp> powerUps;
    private GameMap gameMap;
    private Base base;
    
    // 键盘输入状态
    private boolean[] keys;
    
    // 随机数生成器
    private Random random;
    
    // 游戏循环
    private boolean running = true;
    private BufferedImage offScreenImage;
    private Graphics2D offScreenGraphics;
    
    // 中文字体
    private Font chineseFont;
    
    /**
     * 构造函数
     */
    public GamePanel() {
        // 初始化中文字体
        initChineseFont();
        // 设置面板属性
        setPreferredSize(new Dimension(SCREEN_WIDTH, SCREEN_HEIGHT));
        setBackground(Color.BLACK);
        setFocusable(true);
        setRequestFocusEnabled(true);
        
        // 初始化键盘输入
        keys = new boolean[256];
        random = new Random();
        
        // 添加键盘监听器
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                keys[e.getKeyCode()] = true;
                handleKeyPress(e.getKeyCode());
            }
            
            @Override
            public void keyReleased(KeyEvent e) {
                keys[e.getKeyCode()] = false;
            }
        });
        
        // 添加焦点监听器
        addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                // 获取焦点时可以做一些处理
            }
        });
        
        // 初始化游戏
        initGame();
        
        // 请求焦点
        requestFocusInWindow();
    }
    
    /**
     * 初始化中文字体
     */
    private void initChineseFont() {
        // 尝试使用支持中文的字体
        String[] fontNames = {
            "Microsoft YaHei",
            "SimHei",
            "Dialog",
            "SansSerif"
        };
        
        GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
        String[] availableFonts = ge.getAvailableFontFamilyNames();
        
        for (String fontName : fontNames) {
            for (String available : availableFonts) {
                if (available.equalsIgnoreCase(fontName)) {
                    chineseFont = new Font(fontName, Font.PLAIN, 12);
                    return;
                }
            }
        }
        
        // 如果找不到支持中文的字体，使用默认字体
        chineseFont = new Font("Arial", Font.PLAIN, 12);
    }
    
    /**
     * 获取指定样式和大小的中文字体
     * @param style 字体样式
     * @param size 字体大小
     * @return 字体对象
     */
    private Font getChineseFont(int style, float size) {
        return chineseFont.deriveFont(style, size);
    }
    
    /**
     * 初始化游戏
     */
    private void initGame() {
        // 初始化游戏对象列表
        enemies = new ArrayList<>();
        bullets = new ArrayList<>();
        explosions = new ArrayList<>();
        powerUps = new ArrayList<>();
        
        // 创建地图
        gameMap = new GameMap(MAP_WIDTH, MAP_HEIGHT);
        gameMap.generateLevel(level);
        
        // 创建玩家坦克
        player = new PlayerTank(
            TILE_SIZE * 9,
            TILE_SIZE * (MAP_HEIGHT - 2),
            Direction.UP
        );
        
        // 创建基地
        base = new Base(
            TILE_SIZE * 12,
            TILE_SIZE * (MAP_HEIGHT - 2)
        );
        
        // 生成初始敌人
        spawnEnemies();
    }
    
    /**
     * 生成敌人坦克
     */
    private void spawnEnemies() {
        // 敌人生成点（在游戏区域内，不包括右侧UI面板）
        // 游戏区域宽度 = SCREEN_WIDTH - 120 = 800 - 120 = 680
        // 680 / 32 ≈ 21.25，所以最大瓦片索引是20
        int[][] spawnPoints = {
            {TILE_SIZE, TILE_SIZE},                    // x=32
            {TILE_SIZE * 10, TILE_SIZE},               // x=320
            {TILE_SIZE * 18, TILE_SIZE}                // x=576
        };
        
        // 最多同时存在4个敌人
        if (enemies.size() < 4 && enemiesKilled < enemiesToKill) {
            // 随机选择生成点
            int spawnIndex = random.nextInt(3);
            int x = spawnPoints[spawnIndex][0];
            int y = spawnPoints[spawnIndex][1];
            
            // 检查生成点是否被占用
            boolean canSpawn = true;
            for (EnemyTank enemy : enemies) {
                if (Math.abs(enemy.getX() - x) < TILE_SIZE && 
                    Math.abs(enemy.getY() - y) < TILE_SIZE) {
                    canSpawn = false;
                    break;
                }
            }
            
            if (canSpawn) {
                // 根据关卡选择不同类型的敌人
                EnemyTank enemy;
                if (random.nextDouble() < 0.3 && level > 1) {
                    // 快速坦克
                    enemy = new EnemyTank(x, y, Direction.DOWN, EnemyTank.TYPE_FAST);
                } else if (random.nextDouble() < 0.2 && level > 2) {
                    // 重型坦克
                    enemy = new EnemyTank(x, y, Direction.DOWN, EnemyTank.TYPE_HEAVY);
                } else {
                    // 普通坦克
                    enemy = new EnemyTank(x, y, Direction.DOWN, EnemyTank.TYPE_BASIC);
                }
                
                enemies.add(enemy);
            }
        }
    }
    
    /**
     * 处理按键事件
     * @param keyCode 按键代码
     */
    private void handleKeyPress(int keyCode) {
        switch (gameState) {
            case GAME_STATE_MENU:
                handleMenuInput(keyCode);
                break;
            case GAME_STATE_PLAYING:
                handleGameInput(keyCode);
                break;
            case GAME_STATE_PAUSED:
                handlePausedInput(keyCode);
                break;
            case GAME_STATE_GAME_OVER:
                handleGameOverInput(keyCode);
                break;
        }
    }
    
    /**
     * 处理菜单输入
     */
    private void handleMenuInput(int keyCode) {
        switch (keyCode) {
            case KeyEvent.VK_UP:
                currentMenuOption = (currentMenuOption - 1 + 3) % 3;
                break;
            case KeyEvent.VK_DOWN:
                currentMenuOption = (currentMenuOption + 1) % 3;
                break;
            case KeyEvent.VK_ENTER:
                switch (currentMenuOption) {
                    case 0:
                        startGame();
                        break;
                    case 1:
                        // 全屏切换
                        toggleFullScreen();
                        break;
                    case 2:
                        System.exit(0);
                        break;
                }
                break;
        }
    }
    
    /**
     * 处理游戏中输入
     */
    private void handleGameInput(int keyCode) {
        switch (keyCode) {
            case KeyEvent.VK_ESCAPE:
            case KeyEvent.VK_P:
                pauseGame();
                break;
            case KeyEvent.VK_SPACE:
                player.shoot(this);
                break;
            case KeyEvent.VK_F11:
                toggleFullScreen();
                break;
        }
    }
    
    /**
     * 处理暂停输入
     */
    private void handlePausedInput(int keyCode) {
        switch (keyCode) {
            case KeyEvent.VK_ESCAPE:
            case KeyEvent.VK_P:
                resumeGame();
                break;
            case KeyEvent.VK_R:
                restartGame();
                break;
            case KeyEvent.VK_Q:
                quitToMenu();
                break;
        }
    }
    
    /**
     * 处理游戏结束输入
     */
    private void handleGameOverInput(int keyCode) {
        switch (keyCode) {
            case KeyEvent.VK_R:
                restartGame();
                break;
            case KeyEvent.VK_Q:
                quitToMenu();
                break;
        }
    }
    
    /**
     * 开始游戏
     */
    private void startGame() {
        score = 0;
        lives = 3;
        level = 1;
        enemiesKilled = 0;
        enemiesToKill = 10;
        initGame();
        gameState = GAME_STATE_PLAYING;
    }
    
    /**
     * 暂停游戏
     */
    private void pauseGame() {
        gameState = GAME_STATE_PAUSED;
    }
    
    /**
     * 恢复游戏
     */
    private void resumeGame() {
        gameState = GAME_STATE_PLAYING;
    }
    
    /**
     * 重新开始游戏
     */
    private void restartGame() {
        startGame();
    }
    
    /**
     * 退出到菜单
     */
    private void quitToMenu() {
        gameState = GAME_STATE_MENU;
        currentMenuOption = 0;
    }
    
    /**
     * 切换全屏模式
     */
    private void toggleFullScreen() {
        TankGameMain.toggleFullScreen();
    }
    
    /**
     * 更新游戏状态
     */
    private void update() {
        if (gameState != GAME_STATE_PLAYING) {
            return;
        }
        
        // 处理玩家输入
        handlePlayerInput();
        
        // 更新玩家坦克（先预测再检测）
        updateTankWithCollision(player);
        
        // 更新敌人坦克
        for (int i = 0; i < enemies.size(); i++) {
            EnemyTank enemy = enemies.get(i);
            updateTankWithCollision(enemy);
        }
        
        // 检查玩家与敌人碰撞
        for (int i = 0; i < enemies.size(); i++) {
            EnemyTank enemy = enemies.get(i);
            if (player.getBounds().intersects(enemy.getBounds())) {
                // 分离重叠的坦克
                separateTanks(player, enemy);
            }
        }
        
        // 检查敌人之间的碰撞
        for (int i = 0; i < enemies.size(); i++) {
            for (int j = i + 1; j < enemies.size(); j++) {
                EnemyTank e1 = enemies.get(i);
                EnemyTank e2 = enemies.get(j);
                if (e1.getBounds().intersects(e2.getBounds())) {
                    separateTanks(e1, e2);
                }
            }
        }
        
        // 敌人随机射击
        for (EnemyTank enemy : enemies) {
            if (random.nextDouble() < 0.02) {
                enemy.shoot(this);
            }
        }
        
        // 生成敌人
        if (random.nextDouble() < 0.01) {
            spawnEnemies();
        }
        
        // 更新子弹
        for (int i = bullets.size() - 1; i >= 0; i--) {
            Bullet bullet = bullets.get(i);
            bullet.update();
            
            // 检查子弹是否出界
            if (bullet.getX() < 0 || bullet.getX() > SCREEN_WIDTH ||
                bullet.getY() < 0 || bullet.getY() > SCREEN_HEIGHT) {
                bullets.remove(i);
                continue;
            }
            
            // 检查子弹与地图碰撞
            if (checkBulletMapCollision(bullet)) {
                bullets.remove(i);
                continue;
            }
            
            // 检查子弹与坦克碰撞
            checkBulletTankCollision(bullet, i);
        }
        
        // 检查道具收集
        checkPowerUpCollection();
        
        // 更新爆炸效果
        for (int i = explosions.size() - 1; i >= 0; i--) {
            Explosion explosion = explosions.get(i);
            explosion.update();
            if (explosion.isFinished()) {
                explosions.remove(i);
            }
        }
        
        // 随机生成道具
        if (random.nextDouble() < 0.002) {
            spawnPowerUp();
        }
        
        // 检查游戏状态
        checkGameState();
    }
    
    /**
     * 更新坦克，带碰撞检测
     * @param tank 坦克
     */
    private void updateTankWithCollision(Tank tank) {
        if (!tank.isMoving()) {
            return;
        }
        
        // 预测移动后的位置
        int nextX = tank.getX();
        int nextY = tank.getY();
        
        switch (tank.getDirection()) {
            case UP:
                nextY -= tank.getSpeed();
                break;
            case DOWN:
                nextY += tank.getSpeed();
                break;
            case LEFT:
                nextX -= tank.getSpeed();
                break;
            case RIGHT:
                nextX += tank.getSpeed();
                break;
        }
        
        // 保存当前位置
        int oldX = tank.getX();
        int oldY = tank.getY();
        
        // 临时移动到预测位置进行碰撞检测
        tank.setX(nextX);
        tank.setY(nextY);
        
        // 检查是否与地图或边界碰撞
        if (checkTankMapOrBorderCollision(tank)) {
            // 碰撞，回退到原位置
            tank.setX(oldX);
            tank.setY(oldY);
            
            // 如果是敌人，碰撞后有概率改变方向
            if (tank instanceof EnemyTank) {
                if (random.nextDouble() < 0.5) {
                    Direction[] dirs = Direction.values();
                    tank.setDirection(dirs[random.nextInt(dirs.length)]);
                }
            }
        }
        // 否则保持在预测位置（已经移动了）
    }
    
    /**
     * 分离重叠的坦克
     * @param t1 坦克1
     * @param t2 坦克2
     */
    private void separateTanks(Tank t1, Tank t2) {
        // 计算重叠量
        int dx = t2.getX() - t1.getX();
        int dy = t2.getY() - t1.getY();
        
        // 计算中心点
        int t1CenterX = t1.getX() + t1.getWidth() / 2;
        int t1CenterY = t1.getY() + t1.getHeight() / 2;
        int t2CenterX = t2.getX() + t2.getWidth() / 2;
        int t2CenterY = t2.getY() + t2.getHeight() / 2;
        
        int diffX = t2CenterX - t1CenterX;
        int diffY = t2CenterY - t1CenterY;
        
        // 根据重叠方向分离
        if (Math.abs(diffX) > Math.abs(diffY)) {
            // 水平分离
            if (diffX > 0) {
                // t2 在 t1 右边
                int overlap = (t1.getX() + t1.getWidth()) - t2.getX();
                t2.setX(t2.getX() + overlap / 2 + 1);
                t1.setX(t1.getX() - overlap / 2 - 1);
            } else {
                // t2 在 t1 左边
                int overlap = (t2.getX() + t2.getWidth()) - t1.getX();
                t1.setX(t1.getX() + overlap / 2 + 1);
                t2.setX(t2.getX() - overlap / 2 - 1);
            }
        } else {
            // 垂直分离
            if (diffY > 0) {
                // t2 在 t1 下边
                int overlap = (t1.getY() + t1.getHeight()) - t2.getY();
                t2.setY(t2.getY() + overlap / 2 + 1);
                t1.setY(t1.getY() - overlap / 2 - 1);
            } else {
                // t2 在 t1 上边
                int overlap = (t2.getY() + t2.getHeight()) - t1.getY();
                t1.setY(t1.getY() + overlap / 2 + 1);
                t2.setY(t2.getY() - overlap / 2 - 1);
            }
        }
        
        // 确保分离后不超出边界
        if (checkTankMapOrBorderCollision(t1)) {
            // 如果t1分离后碰撞，只移动t2
            int moveX = t2.getX() - t1.getX();
            int moveY = t2.getY() - t1.getY();
            t2.setX(t2.getX() + moveX / 2);
            t2.setY(t2.getY() + moveY / 2);
        }
    }
    
    /**
     * 检查坦克与地图或边界碰撞
     * @param tank 坦克
     * @return 是否碰撞
     */
    private boolean checkTankMapOrBorderCollision(Tank tank) {
        int x = tank.getX();
        int y = tank.getY();
        int width = tank.getWidth();
        int height = tank.getHeight();
        
        // 检查边界（考虑右侧UI面板）
        int gameWidth = SCREEN_WIDTH - 120; // 减去右侧UI面板宽度
        if (x < 0 || x + width > gameWidth ||
            y < 0 || y + height > SCREEN_HEIGHT) {
            return true;
        }
        
        // 检查地图碰撞
        int left = x / TILE_SIZE;
        int right = (x + width - 1) / TILE_SIZE;
        int top = y / TILE_SIZE;
        int bottom = (y + height - 1) / TILE_SIZE;
        
        for (int tx = left; tx <= right; tx++) {
            for (int ty = top; ty <= bottom; ty++) {
                Tile tile = gameMap.getTile(tx, ty);
                if (tile != null && tile.isSolid()) {
                    return true;
                }
            }
        }
        
        return false;
    }
    
    /**
     * 处理玩家输入
     */
    private void handlePlayerInput() {
        if (keys[KeyEvent.VK_W] || keys[KeyEvent.VK_UP]) {
            player.setDirection(Direction.UP);
            player.setMoving(true);
        } else if (keys[KeyEvent.VK_S] || keys[KeyEvent.VK_DOWN]) {
            player.setDirection(Direction.DOWN);
            player.setMoving(true);
        } else if (keys[KeyEvent.VK_A] || keys[KeyEvent.VK_LEFT]) {
            player.setDirection(Direction.LEFT);
            player.setMoving(true);
        } else if (keys[KeyEvent.VK_D] || keys[KeyEvent.VK_RIGHT]) {
            player.setDirection(Direction.RIGHT);
            player.setMoving(true);
        } else {
            player.setMoving(false);
        }
    }
    
    /**
     * 检查子弹与地图碰撞
     */
    private boolean checkBulletMapCollision(Bullet bullet) {
        int bulletX = bullet.getX();
        int bulletY = bullet.getY();
        int bulletWidth = Bullet.WIDTH;
        int bulletHeight = Bullet.HEIGHT;
        
        // 计算子弹覆盖的瓦片范围
        int left = bulletX / TILE_SIZE;
        int right = (bulletX + bulletWidth - 1) / TILE_SIZE;
        int top = bulletY / TILE_SIZE;
        int bottom = (bulletY + bulletHeight - 1) / TILE_SIZE;
        
        // 精确检查子弹覆盖的所有瓦片
        for (int tx = left; tx <= right; tx++) {
            for (int ty = top; ty <= bottom; ty++) {
                if (tx >= 0 && tx < MAP_WIDTH && ty >= 0 && ty < MAP_HEIGHT) {
                    Tile tile = gameMap.getTile(tx, ty);
                    if (tile != null && tile.isSolid()) {
                        // 精确碰撞检测
                        if (bullet.getBounds().intersects(tile.getBounds())) {
                            if (tile.getType() == Tile.TYPE_BRICK) {
                                // 可破坏的砖块
                                gameMap.setTile(tx, ty, null);
                                explosions.add(new Explosion(tx * TILE_SIZE, ty * TILE_SIZE));
                                return true;
                            } else if (tile.getType() == Tile.TYPE_STEEL) {
                                // 不可破坏的钢铁
                                return true;
                            }
                        }
                    }
                }
            }
        }
        
        return false;
    }
    
    /**
     * 检查子弹与坦克碰撞
     */
    private void checkBulletTankCollision(Bullet bullet, int bulletIndex) {
        // 检查子弹击中基地（任何子弹都可能击中基地）
        if (base != null && !base.isDestroyed()) {
            if (bullet.getBounds().intersects(base.getBounds())) {
                // 基地被击中
                base.setDestroyed(true);
                bullets.remove(bulletIndex);
                explosions.add(new Explosion(base.getX(), base.getY()));
                return;
            }
        }
        
        // 检查玩家子弹击中敌人
        if (bullet.isPlayerBullet()) {
            for (int i = enemies.size() - 1; i >= 0; i--) {
                EnemyTank enemy = enemies.get(i);
                if (bullet.getBounds().intersects(enemy.getBounds())) {
                    enemy.takeDamage();
                    bullets.remove(bulletIndex);
                    
                    if (enemy.isDestroyed()) {
                        explosions.add(new Explosion(enemy.getX(), enemy.getY()));
                        enemies.remove(i);
                        enemiesKilled++;
                        
                        // 增加分数
                        switch (enemy.getType()) {
                            case EnemyTank.TYPE_BASIC:
                                score += 100;
                                break;
                            case EnemyTank.TYPE_FAST:
                                score += 200;
                                break;
                            case EnemyTank.TYPE_HEAVY:
                                score += 300;
                                break;
                        }
                    }
                    return;
                }
            }
        } else {
            // 检查敌人子弹击中玩家
            if (bullet.getBounds().intersects(player.getBounds())) {
                if (!player.isInvincible()) {
                    player.takeDamage();
                    bullets.remove(bulletIndex);
                    
                    if (player.isDestroyed()) {
                        explosions.add(new Explosion(player.getX(), player.getY()));
                        lives--;
                        
                        if (lives > 0) {
                            // 玩家还有生命，重置位置
                            player = new PlayerTank(
                                TILE_SIZE * 9,
                                TILE_SIZE * (MAP_HEIGHT - 2),
                                Direction.UP
                            );
                            // 无敌时间
                            player.setInvincible(true);
                            new Thread(() -> {
                                try {
                                    Thread.sleep(3000);
                                    player.setInvincible(false);
                                } catch (InterruptedException e) {
                                    e.printStackTrace();
                                }
                            }).start();
                        }
                    }
                }
                return;
            }
        }
    }
    
    /**
     * 检查坦克与地图碰撞
     */
    private void checkTankMapCollision(Tank tank) {
        // 预测坦克下一个位置
        int nextX = tank.getX();
        int nextY = tank.getY();
        
        switch (tank.getDirection()) {
            case UP:
                nextY -= tank.getSpeed();
                break;
            case DOWN:
                nextY += tank.getSpeed();
                break;
            case LEFT:
                nextX -= tank.getSpeed();
                break;
            case RIGHT:
                nextX += tank.getSpeed();
                break;
        }
        
        // 检查边界
        if (nextX < 0 || nextX + tank.getWidth() > SCREEN_WIDTH ||
            nextY < 0 || nextY + tank.getHeight() > SCREEN_HEIGHT) {
            tank.setBlocked(true);
            return;
        }
        
        // 检查地图碰撞
        int left = nextX / TILE_SIZE;
        int right = (nextX + tank.getWidth() - 1) / TILE_SIZE;
        int top = nextY / TILE_SIZE;
        int bottom = (nextY + tank.getHeight() - 1) / TILE_SIZE;
        
        for (int x = left; x <= right; x++) {
            for (int y = top; y <= bottom; y++) {
                Tile tile = gameMap.getTile(x, y);
                if (tile != null && tile.isSolid()) {
                    tank.setBlocked(true);
                    return;
                }
            }
        }
        
        tank.setBlocked(false);
    }
    
    /**
     * 检查坦克之间的碰撞
     */
    private void checkTankTankCollision() {
        // 检查玩家与敌人碰撞
        for (EnemyTank enemy : enemies) {
            if (player.getBounds().intersects(enemy.getBounds())) {
                player.setBlocked(true);
                enemy.setBlocked(true);
            }
        }
        
        // 检查敌人之间的碰撞
        for (int i = 0; i < enemies.size(); i++) {
            for (int j = i + 1; j < enemies.size(); j++) {
                if (enemies.get(i).getBounds().intersects(enemies.get(j).getBounds())) {
                    enemies.get(i).setBlocked(true);
                    enemies.get(j).setBlocked(true);
                }
            }
        }
    }
    
    /**
     * 检查道具收集
     */
    private void checkPowerUpCollection() {
        for (int i = powerUps.size() - 1; i >= 0; i--) {
            PowerUp powerUp = powerUps.get(i);
            
            // 玩家收集道具
            if (player.getBounds().intersects(powerUp.getBounds())) {
                applyPowerUp(powerUp);
                powerUps.remove(i);
            }
        }
    }
    
    /**
     * 应用道具效果
     */
    private void applyPowerUp(PowerUp powerUp) {
        switch (powerUp.getType()) {
            case PowerUp.TYPE_HELMET:
                // 无敌
                player.setInvincible(true);
                new Thread(() -> {
                    try {
                        Thread.sleep(10000);
                        player.setInvincible(false);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }).start();
                break;
            case PowerUp.TYPE_CLOCK:
                // 时间停止
                for (EnemyTank enemy : enemies) {
                    enemy.setFrozen(true);
                }
                new Thread(() -> {
                    try {
                        Thread.sleep(10000);
                        for (EnemyTank enemy : enemies) {
                            enemy.setFrozen(false);
                        }
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }).start();
                break;
            case PowerUp.TYPE_SHOVEL:
                // 加固基地
                gameMap.reinforceBase();
                new Thread(() -> {
                    try {
                        Thread.sleep(20000);
                        gameMap.restoreBase();
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }).start();
                break;
            case PowerUp.TYPE_STAR:
                // 升级坦克
                player.upgrade();
                break;
            case PowerUp.TYPE_BOMB:
                // 消灭所有敌人
                for (int i = enemies.size() - 1; i >= 0; i--) {
                    EnemyTank enemy = enemies.get(i);
                    explosions.add(new Explosion(enemy.getX(), enemy.getY()));
                    enemies.remove(i);
                    enemiesKilled++;
                    score += 100;
                }
                break;
            case PowerUp.TYPE_TANK:
                // 增加生命
                lives++;
                break;
            case PowerUp.TYPE_SHIELD:
                // 护盾（无敌版特色）
                player.setShielded(true);
                new Thread(() -> {
                    try {
                        Thread.sleep(15000);
                        player.setShielded(false);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }).start();
                break;
            case PowerUp.TYPE_LASER:
                // 激光（无敌版特色）
                player.setLaserEnabled(true);
                new Thread(() -> {
                    try {
                        Thread.sleep(10000);
                        player.setLaserEnabled(false);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }).start();
                break;
        }
    }
    
    /**
     * 生成道具
     */
    private void spawnPowerUp() {
        // 游戏区域宽度（不包括右侧UI面板）
        int gameAreaWidth = SCREEN_WIDTH - 120;
        // 计算可用的瓦片数（减去左右边距和道具尺寸）
        int maxTilesX = (gameAreaWidth - TILE_SIZE * 2) / TILE_SIZE - 2;
        int maxTilesY = MAP_HEIGHT - 4;
        
        // 随机位置（不在地图边缘，且在游戏区域内）
        int x = random.nextInt(maxTilesX) * TILE_SIZE + TILE_SIZE * 2;
        int y = random.nextInt(maxTilesY) * TILE_SIZE + TILE_SIZE * 2;
        
        // 确保不会超出游戏区域
        if (x + TILE_SIZE > gameAreaWidth) {
            x = gameAreaWidth - TILE_SIZE - TILE_SIZE;
        }
        
        // 随机道具类型（包括无敌版特色道具）
        int type = random.nextInt(8); // 8种道具类型
        
        powerUps.add(new PowerUp(x, y, type));
    }
    
    /**
     * 检查游戏状态
     */
    private void checkGameState() {
        // 检查基地是否被摧毁
        if (base != null && base.isDestroyed()) {
            gameState = GAME_STATE_GAME_OVER;
            return;
        }
        
        // 检查玩家生命
        if (lives <= 0) {
            gameState = GAME_STATE_GAME_OVER;
            return;
        }
        
        // 检查关卡完成
        if (enemiesKilled >= enemiesToKill && enemies.isEmpty()) {
            // 进入下一关
            level++;
            enemiesKilled = 0;
            enemiesToKill += 5; // 每关增加敌人数量
            
            // 重新生成地图
            gameMap.generateLevel(level);
            
            // 重置玩家位置
            player = new PlayerTank(
                TILE_SIZE * 9,
                TILE_SIZE * (MAP_HEIGHT - 2),
                Direction.UP
            );
            player.setInvincible(true);
            new Thread(() -> {
                try {
                    Thread.sleep(3000);
                    player.setInvincible(false);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }).start();
            
            // 清除敌人和子弹
            enemies.clear();
            bullets.clear();
        }
    }
    
    /**
     * 渲染游戏
     */
    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        
        // 创建离屏缓冲区
        if (offScreenImage == null) {
            offScreenImage = new BufferedImage(SCREEN_WIDTH, SCREEN_HEIGHT, BufferedImage.TYPE_INT_RGB);
            offScreenGraphics = offScreenImage.createGraphics();
        }
        
        // 清空屏幕
        offScreenGraphics.setColor(Color.BLACK);
        offScreenGraphics.fillRect(0, 0, SCREEN_WIDTH, SCREEN_HEIGHT);
        
        // 根据游戏状态渲染
        switch (gameState) {
            case GAME_STATE_MENU:
                renderMenu(offScreenGraphics);
                break;
            case GAME_STATE_PLAYING:
            case GAME_STATE_PAUSED:
                renderGame(offScreenGraphics);
                if (gameState == GAME_STATE_PAUSED) {
                    renderPaused(offScreenGraphics);
                }
                break;
            case GAME_STATE_GAME_OVER:
                renderGameOver(offScreenGraphics);
                break;
        }
        
        // 将离屏缓冲区绘制到屏幕
        g.drawImage(offScreenImage, 0, 0, this);
    }
    
    /**
     * 渲染菜单
     */
    private void renderMenu(Graphics2D g) {
        // 标题
        g.setColor(Color.YELLOW);
        g.setFont(getChineseFont(Font.BOLD, 48));
        String title = "坦克大战";
        int titleWidth = g.getFontMetrics().stringWidth(title);
        g.drawString(title, (SCREEN_WIDTH - titleWidth) / 2, 150);
        
        // 副标题
        g.setColor(Color.RED);
        g.setFont(getChineseFont(Font.BOLD, 24));
        String subtitle = "无敌版";
        int subtitleWidth = g.getFontMetrics().stringWidth(subtitle);
        g.drawString(subtitle, (SCREEN_WIDTH - subtitleWidth) / 2, 200);
        
        // 菜单选项
        g.setFont(getChineseFont(Font.BOLD, 20));
        String[] options = {"开始游戏", "全屏切换", "退出"};
        
        for (int i = 0; i < options.length; i++) {
            if (i == currentMenuOption) {
                g.setColor(Color.WHITE);
                g.drawString("> " + options[i] + " <", 350, 300 + i * 40);
            } else {
                g.setColor(Color.GRAY);
                g.drawString(options[i], 370, 300 + i * 40);
            }
        }
        
        // 操作说明
        g.setColor(Color.CYAN);
        g.setFont(getChineseFont(Font.PLAIN, 14));
        g.drawString("操作说明：", 20, 500);
        g.drawString("W/A/S/D 或 方向键 - 移动", 20, 520);
        g.drawString("空格键 - 射击", 20, 540);
        g.drawString("P/ESC - 暂停", 20, 560);
        g.drawString("F11 - 全屏切换", 20, 580);
    }
    
    /**
     * 渲染游戏
     */
    private void renderGame(Graphics2D g) {
        // 渲染地图
        gameMap.render(g);
        
        // 渲染基地
        if (base != null) {
            base.render(g);
        }
        
        // 渲染道具
        for (PowerUp powerUp : powerUps) {
            powerUp.render(g);
        }
        
        // 渲染玩家
        if (player != null) {
            player.render(g);
        }
        
        // 渲染敌人
        for (EnemyTank enemy : enemies) {
            enemy.render(g);
        }
        
        // 渲染子弹
        for (Bullet bullet : bullets) {
            bullet.render(g);
        }
        
        // 渲染爆炸
        for (Explosion explosion : explosions) {
            explosion.render(g);
        }
        
        // 渲染UI
        renderUI(g);
    }
    
    /**
     * 渲染UI
     */
    private void renderUI(Graphics2D g) {
        // 右侧信息面板
        g.setColor(Color.DARK_GRAY);
        g.fillRect(SCREEN_WIDTH - 120, 0, 120, SCREEN_HEIGHT);
        
        // 关卡
        g.setColor(Color.WHITE);
        g.setFont(getChineseFont(Font.BOLD, 16));
        g.drawString("关卡: " + level, SCREEN_WIDTH - 110, 30);
        
        // 生命
        g.drawString("生命: " + lives, SCREEN_WIDTH - 110, 60);
        
        // 分数
        g.drawString("分数: " + score, SCREEN_WIDTH - 110, 90);
        
        // 剩余敌人
        g.drawString("剩余: " + (enemiesToKill - enemiesKilled), SCREEN_WIDTH - 110, 120);
        
        // 无敌状态
        if (player != null && player.isInvincible()) {
            g.setColor(Color.YELLOW);
            g.drawString("无敌中!", SCREEN_WIDTH - 110, 150);
        }
        
        // 护盾状态
        if (player != null && player.isShielded()) {
            g.setColor(Color.CYAN);
            g.drawString("护盾激活", SCREEN_WIDTH - 110, 180);
        }
        
        // 激光状态
        if (player != null && player.isLaserEnabled()) {
            g.setColor(Color.RED);
            g.drawString("激光模式", SCREEN_WIDTH - 110, 210);
        }
    }
    
    /**
     * 渲染暂停界面
     */
    private void renderPaused(Graphics2D g) {
        // 半透明覆盖层
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRect(0, 0, SCREEN_WIDTH, SCREEN_HEIGHT);
        
        // 暂停文字
        g.setColor(Color.YELLOW);
        g.setFont(getChineseFont(Font.BOLD, 48));
        String text = "游戏暂停";
        int textWidth = g.getFontMetrics().stringWidth(text);
        g.drawString(text, (SCREEN_WIDTH - textWidth) / 2, 250);
        
        // 操作提示
        g.setColor(Color.WHITE);
        g.setFont(getChineseFont(Font.BOLD, 20));
        g.drawString("按 P 或 ESC 继续游戏", 300, 320);
        g.drawString("按 R 重新开始", 300, 360);
        g.drawString("按 Q 退出到菜单", 300, 400);
    }
    
    /**
     * 渲染游戏结束
     */
    private void renderGameOver(Graphics2D g) {
        // 半透明覆盖层
        g.setColor(new Color(0, 0, 0, 200));
        g.fillRect(0, 0, SCREEN_WIDTH, SCREEN_HEIGHT);
        
        // 游戏结束文字
        g.setColor(Color.RED);
        g.setFont(getChineseFont(Font.BOLD, 56));
        String text = "游戏结束";
        int textWidth = g.getFontMetrics().stringWidth(text);
        g.drawString(text, (SCREEN_WIDTH - textWidth) / 2, 200);
        
        // 最终分数
        g.setColor(Color.YELLOW);
        g.setFont(getChineseFont(Font.BOLD, 32));
        String scoreText = "最终分数: " + score;
        int scoreWidth = g.getFontMetrics().stringWidth(scoreText);
        g.drawString(scoreText, (SCREEN_WIDTH - scoreWidth) / 2, 280);
        
        // 关卡
        String levelText = "到达关卡: " + level;
        int levelWidth = g.getFontMetrics().stringWidth(levelText);
        g.drawString(levelText, (SCREEN_WIDTH - levelWidth) / 2, 330);
        
        // 操作提示
        g.setColor(Color.WHITE);
        g.setFont(getChineseFont(Font.BOLD, 20));
        g.drawString("按 R 重新开始", 300, 420);
        g.drawString("按 Q 退出到菜单", 300, 460);
    }
    
    /**
     * 游戏循环
     */
    @Override
    public void run() {
        while (running) {
            // 更新游戏状态
            update();
            
            // 重绘
            repaint();
            
            // 控制帧率
            try {
                Thread.sleep(1000 / 60);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
    
    /**
     * 添加子弹
     */
    public void addBullet(Bullet bullet) {
        bullets.add(bullet);
    }
    
    /**
     * 获取游戏地图
     */
    public GameMap getGameMap() {
        return gameMap;
    }
    
    /**
     * 获取玩家
     */
    public PlayerTank getPlayer() {
        return player;
    }
    
    /**
     * 获取敌人列表
     */
    public List<EnemyTank> getEnemies() {
        return enemies;
    }
}
