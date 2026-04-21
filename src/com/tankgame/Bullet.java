package com.tankgame;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;

/**
 * 子弹类
 */
public class Bullet {
    // 子弹尺寸
    public static final int WIDTH = 6;
    public static final int HEIGHT = 6;
    
    private int x;
    private int y;
    private Direction direction;
    private int speed;
    private int damage;
    private boolean playerBullet;
    
    /**
     * 构造函数
     * @param x X坐标
     * @param y Y坐标
     * @param direction 方向
     * @param speed 速度
     * @param playerBullet 是否为玩家子弹
     */
    public Bullet(int x, int y, Direction direction, int speed, boolean playerBullet) {
        this.x = x;
        this.y = y;
        this.direction = direction;
        this.speed = speed;
        this.damage = 1;
        this.playerBullet = playerBullet;
    }
    
    /**
     * 更新子弹位置
     */
    public void update() {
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
     * 渲染子弹
     * @param g 图形上下文
     */
    public void render(Graphics2D g) {
        // 根据发射者选择颜色
        if (playerBullet) {
            g.setColor(Color.YELLOW);
        } else {
            g.setColor(Color.RED);
        }
        
        // 绘制子弹主体
        g.fillRect(x, y, WIDTH, HEIGHT);
        
        // 绘制子弹边框
        g.setColor(Color.WHITE);
        g.drawRect(x, y, WIDTH, HEIGHT);
        
        // 高伤害子弹效果
        if (damage > 1) {
            g.setColor(new Color(255, 255, 0, 100));
            g.fillOval(x - 2, y - 2, WIDTH + 4, HEIGHT + 4);
        }
    }
    
    /**
     * 获取碰撞边界
     * @return 边界矩形
     */
    public Rectangle getBounds() {
        return new Rectangle(x, y, WIDTH, HEIGHT);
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
    
    public int getDamage() {
        return damage;
    }
    
    public void setDamage(int damage) {
        this.damage = damage;
    }
    
    public boolean isPlayerBullet() {
        return playerBullet;
    }
    
    public void setPlayerBullet(boolean playerBullet) {
        this.playerBullet = playerBullet;
    }
}
