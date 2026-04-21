package com.tankgame;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.Random;

/**
 * 敌人坦克类
 */
public class EnemyTank extends Tank {
    // 敌人类型
    public static final int TYPE_BASIC = 0;
    public static final int TYPE_FAST = 1;
    public static final int TYPE_HEAVY = 2;
    
    private int type;
    private Random random;
    private long lastDirectionChange;
    private long directionChangeInterval;
    private boolean frozen;
    private long frozenUntil;
    
    /**
     * 构造函数
     * @param x X坐标
     * @param y Y坐标
     * @param direction 方向
     * @param type 敌人类型
     */
    public EnemyTank(int x, int y, Direction direction, int type) {
        super(x, y, direction);
        this.type = type;
        this.random = new Random();
        this.lastDirectionChange = 0;
        this.directionChangeInterval = 2000 + random.nextInt(2000);
        this.frozen = false;
        this.frozenUntil = 0;
        
        // 根据类型设置属性
        switch (type) {
            case TYPE_FAST:
                this.speed = 3;
                this.health = 1;
                this.maxHealth = 1;
                this.shotCooldown = 600;
                break;
            case TYPE_HEAVY:
                this.speed = 1;
                this.health = 3;
                this.maxHealth = 3;
                this.shotCooldown = 800;
                break;
            default: // TYPE_BASIC
                this.speed = 2;
                this.health = 1;
                this.maxHealth = 1;
                this.shotCooldown = 700;
                break;
        }
        
        // 敌人默认移动
        this.moving = true;
    }
    
    @Override
    public void update(GamePanel gamePanel) {
        // 检查是否被冻结
        if (frozen && System.currentTimeMillis() > frozenUntil) {
            frozen = false;
        }
        
        if (frozen) {
            return;
        }
        
        // AI行为
        aiBehavior(gamePanel);
        
        // 正常更新
        super.update(gamePanel);
    }
    
    /**
     * AI行为
     * @param gamePanel 游戏面板
     */
    private void aiBehavior(GamePanel gamePanel) {
        long currentTime = System.currentTimeMillis();
        
        // 定期改变方向
        if (currentTime - lastDirectionChange > directionChangeInterval || blocked) {
            changeDirection(gamePanel);
            lastDirectionChange = currentTime;
            directionChangeInterval = 2000 + random.nextInt(3000);
        }
        
        // 有概率朝向玩家
        if (random.nextDouble() < 0.02) {
            if (gamePanel.getPlayer() != null) {
                PlayerTank player = gamePanel.getPlayer();
                
                // 计算与玩家的位置关系
                int dx = player.getX() - x;
                int dy = player.getY() - y;
                
                // 根据位置关系选择方向
                if (Math.abs(dx) > Math.abs(dy)) {
                    if (dx > 0) {
                        direction = Direction.RIGHT;
                    } else {
                        direction = Direction.LEFT;
                    }
                } else {
                    if (dy > 0) {
                        direction = Direction.DOWN;
                    } else {
                        direction = Direction.UP;
                    }
                }
            }
        }
    }
    
    /**
     * 改变方向
     * @param gamePanel 游戏面板
     */
    private void changeDirection(GamePanel gamePanel) {
        Direction[] directions = Direction.values();
        int attempts = 0;
        
        // 尝试选择一个不被阻挡的方向
        while (attempts < 10) {
            Direction newDirection = directions[random.nextInt(directions.length)];
            
            // 不完全随机，有概率向下（朝向基地）
            if (random.nextDouble() < 0.3) {
                newDirection = Direction.DOWN;
            }
            
            direction = newDirection;
            blocked = false;
            
            // 检查新方向是否会被阻挡
            // 这里简单处理，让update时检查
            break;
        }
    }
    
    @Override
    public void render(Graphics2D g) {
        Color tankColor;
        Color treadColor;
        
        // 根据类型选择颜色
        switch (type) {
            case TYPE_FAST:
                tankColor = new Color(255, 165, 0); // 橙色
                treadColor = new Color(139, 69, 19); // 棕色
                break;
            case TYPE_HEAVY:
                tankColor = new Color(139, 0, 0); // 深红色
                treadColor = new Color(80, 0, 0); // 更深的红色
                break;
            default: // TYPE_BASIC
                tankColor = new Color(0, 100, 0); // 深绿色
                treadColor = new Color(0, 60, 0); // 更深的绿色
                break;
        }
        
        // 冻结效果
        if (frozen) {
            tankColor = new Color(150, 200, 255); // 浅蓝色
        }
        
        // 绘制坦克主体
        g.setColor(tankColor);
        g.fillRect(x + 4, y + 4, width - 8, height - 8);
        
        // 绘制履带
        g.setColor(treadColor);
        g.fillRect(x, y, 8, height);
        g.fillRect(x + width - 8, y, 8, height);
        
        // 履带纹理
        g.setColor(Color.BLACK);
        for (int i = 0; i < height; i += 6) {
            g.fillRect(x + 2, y + i, 4, 2);
            g.fillRect(x + width - 6, y + i, 4, 2);
        }
        
        // 绘制炮塔
        g.setColor(tankColor.darker());
        g.fillOval(x + 8, y + 8, width - 16, height - 16);
        
        // 绘制炮管
        g.setColor(Color.BLACK);
        int barrelWidth = 4;
        int barrelLength = 16;
        
        switch (direction) {
            case UP:
                g.fillRect(
                    x + width / 2 - barrelWidth / 2,
                    y - barrelLength + 4,
                    barrelWidth,
                    barrelLength
                );
                break;
            case DOWN:
                g.fillRect(
                    x + width / 2 - barrelWidth / 2,
                    y + height - 4,
                    barrelWidth,
                    barrelLength
                );
                break;
            case LEFT:
                g.fillRect(
                    x - barrelLength + 4,
                    y + height / 2 - barrelWidth / 2,
                    barrelLength,
                    barrelWidth
                );
                break;
            case RIGHT:
                g.fillRect(
                    x + width - 4,
                    y + height / 2 - barrelWidth / 2,
                    barrelLength,
                    barrelWidth
                );
                break;
        }
        
        // 重型坦克额外显示生命值
        if (type == TYPE_HEAVY && maxHealth > 1) {
            g.setColor(Color.WHITE);
            g.drawString("" + health, x + 2, y + 12);
        }
        
        // 冻结效果
        if (frozen) {
            g.setColor(new Color(200, 230, 255, 100));
            g.fillRect(x, y, width, height);
            
            // 冰块效果
            g.setColor(Color.WHITE);
            g.drawLine(x + 5, y + 10, x + 15, y + 20);
            g.drawLine(x + 20, y + 5, x + 28, y + 15);
        }
    }
    
    /**
     * 获取敌人类型
     * @return 敌人类型
     */
    public int getType() {
        return type;
    }
    
    /**
     * 设置冻结状态
     * @param frozen 是否冻结
     */
    public void setFrozen(boolean frozen) {
        this.frozen = frozen;
        if (frozen) {
            this.frozenUntil = System.currentTimeMillis() + 10000; // 冻结10秒
        }
    }
    
    /**
     * 检查是否冻结
     * @return 是否冻结
     */
    public boolean isFrozen() {
        return frozen;
    }
}
