package com.tankgame;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;

/**
 * 坦克基类
 */
public abstract class Tank {
    // 坦克属性
    protected int x;
    protected int y;
    protected int width;
    protected int height;
    protected Direction direction;
    protected int speed;
    protected int health;
    protected int maxHealth;
    protected boolean moving;
    protected boolean blocked;
    
    // 坦克状态
    protected boolean invincible;
    protected boolean shielded;
    protected boolean laserEnabled;
    protected int level;
    
    // 射击冷却
    protected long lastShotTime;
    protected long shotCooldown;
    
    /**
     * 构造函数
     * @param x X坐标
     * @param y Y坐标
     * @param direction 方向
     */
    public Tank(int x, int y, Direction direction) {
        this.x = x;
        this.y = y;
        this.width = GamePanel.TILE_SIZE;
        this.height = GamePanel.TILE_SIZE;
        this.direction = direction;
        this.speed = 2;
        this.health = 1;
        this.maxHealth = 1;
        this.moving = false;
        this.blocked = false;
        this.invincible = false;
        this.shielded = false;
        this.laserEnabled = false;
        this.level = 1;
        this.lastShotTime = 0;
        this.shotCooldown = 500; // 默认500ms冷却
    }
    
    /**
     * 更新坦克状态
     * @param gamePanel 游戏面板
     */
    public void update(GamePanel gamePanel) {
        if (moving && !blocked) {
            move();
        }
    }
    
    /**
     * 移动坦克
     */
    protected void move() {
        switch (direction) {
            case UP:
                y -= speed;
                break;
            case DOWN:
                y += speed;
                break;
            case LEFT:
                x -= speed;
                break;
            case RIGHT:
                x += speed;
                break;
        }
    }
    
    /**
     * 射击
     * @param gamePanel 游戏面板
     */
    public void shoot(GamePanel gamePanel) {
        long currentTime = System.currentTimeMillis();
        
        // 检查冷却时间
        if (currentTime - lastShotTime < shotCooldown) {
            return;
        }
        
        lastShotTime = currentTime;
        
        // 计算子弹起始位置
        int bulletX = x + width / 2 - Bullet.WIDTH / 2;
        int bulletY = y + height / 2 - Bullet.HEIGHT / 2;
        int bulletSpeed = 4;
        
        switch (direction) {
            case UP:
                bulletX = x + width / 2 - Bullet.WIDTH / 2;
                bulletY = y - Bullet.HEIGHT;
                break;
            case DOWN:
                bulletX = x + width / 2 - Bullet.WIDTH / 2;
                bulletY = y + height;
                break;
            case LEFT:
                bulletX = x - Bullet.WIDTH;
                bulletY = y + height / 2 - Bullet.HEIGHT / 2;
                break;
            case RIGHT:
                bulletX = x + width;
                bulletY = y + height / 2 - Bullet.HEIGHT / 2;
                break;
        }
        
        // 创建子弹
        Bullet bullet = new Bullet(bulletX, bulletY, direction, bulletSpeed, this instanceof PlayerTank);
        
        // 如果是激光模式，创建更强的子弹
        if (laserEnabled) {
            bullet.setDamage(2);
            bullet.setSpeed(8);
        }
        
        // 根据坦克等级调整子弹
        if (level >= 2) {
            bullet.setSpeed(bullet.getSpeed() + 1);
        }
        if (level >= 3) {
            shotCooldown = 300; // 更短的冷却时间
        }
        
        gamePanel.addBullet(bullet);
    }
    
    /**
     * 受到伤害
     */
    public void takeDamage() {
        if (invincible || shielded) {
            return;
        }
        
        health--;
    }
    
    /**
     * 检查是否被摧毁
     * @return 是否已摧毁
     */
    public boolean isDestroyed() {
        return health <= 0;
    }
    
    /**
     * 升级坦克
     */
    public void upgrade() {
        if (level < 3) {
            level++;
            
            // 根据等级提升属性
            switch (level) {
                case 2:
                    speed = 3;
                    shotCooldown = 400;
                    break;
                case 3:
                    speed = 4;
                    shotCooldown = 300;
                    maxHealth = 2;
                    health = 2;
                    break;
            }
        }
    }
    
    /**
     * 渲染坦克
     * @param g 图形上下文
     */
    public abstract void render(Graphics2D g);
    
    /**
     * 获取碰撞边界
     * @return 边界矩形
     */
    public Rectangle getBounds() {
        return new Rectangle(x, y, width, height);
    }
    
    // Getter和Setter方法
    public int getX() {
        return x;
    }
    
    public void setX(int x) {
        this.x = x;
    }
    
    public int getY() {
        return y;
    }
    
    public void setY(int y) {
        this.y = y;
    }
    
    public int getWidth() {
        return width;
    }
    
    public int getHeight() {
        return height;
    }
    
    public Direction getDirection() {
        return direction;
    }
    
    public void setDirection(Direction direction) {
        this.direction = direction;
    }
    
    public int getSpeed() {
        return speed;
    }
    
    public void setSpeed(int speed) {
        this.speed = speed;
    }
    
    public boolean isMoving() {
        return moving;
    }
    
    public void setMoving(boolean moving) {
        this.moving = moving;
    }
    
    public boolean isBlocked() {
        return blocked;
    }
    
    public void setBlocked(boolean blocked) {
        this.blocked = blocked;
    }
    
    public boolean isInvincible() {
        return invincible;
    }
    
    public void setInvincible(boolean invincible) {
        this.invincible = invincible;
    }
    
    public boolean isShielded() {
        return shielded;
    }
    
    public void setShielded(boolean shielded) {
        this.shielded = shielded;
    }
    
    public boolean isLaserEnabled() {
        return laserEnabled;
    }
    
    public void setLaserEnabled(boolean laserEnabled) {
        this.laserEnabled = laserEnabled;
    }
    
    public int getLevel() {
        return level;
    }
    
    public void setLevel(int level) {
        this.level = level;
    }
}
