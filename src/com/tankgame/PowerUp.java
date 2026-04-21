package com.tankgame;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;

/**
 * 道具类
 */
public class PowerUp {
    // 道具类型
    public static final int TYPE_HELMET = 0;
    public static final int TYPE_CLOCK = 1;
    public static final int TYPE_SHOVEL = 2;
    public static final int TYPE_STAR = 3;
    public static final int TYPE_BOMB = 4;
    public static final int TYPE_TANK = 5;
    public static final int TYPE_SHIELD = 6;
    public static final int TYPE_LASER = 7;
    
    private int x;
    private int y;
    private int width;
    private int height;
    private int type;
    private long spawnTime;
    private long lifetime;
    private boolean blinking;
    private long lastBlinkTime;
    private boolean blinkVisible;
    
    /**
     * 构造函数
     * @param x X坐标
     * @param y Y坐标
     * @param type 道具类型
     */
    public PowerUp(int x, int y, int type) {
        this.x = x;
        this.y = y;
        this.width = GamePanel.TILE_SIZE;
        this.height = GamePanel.TILE_SIZE;
        this.type = type;
        this.spawnTime = System.currentTimeMillis();
        this.lifetime = 15000; // 15秒后消失
        this.blinking = false;
        this.lastBlinkTime = 0;
        this.blinkVisible = true;
    }
    
    /**
     * 检查道具是否过期
     * @return 是否已过期
     */
    public boolean isExpired() {
        return System.currentTimeMillis() - spawnTime > lifetime;
    }
    
    /**
     * 渲染道具
     * @param g 图形上下文
     */
    public void render(Graphics2D g) {
        // 检查是否需要闪烁（剩余5秒时开始闪烁）
        long remaining = lifetime - (System.currentTimeMillis() - spawnTime);
        if (remaining < 5000) {
            blinking = true;
            long currentTime = System.currentTimeMillis();
            if (currentTime - lastBlinkTime > 200) {
                lastBlinkTime = currentTime;
                blinkVisible = !blinkVisible;
            }
            
            if (!blinkVisible) {
                return;
            }
        }
        
        // 背景闪烁
        g.setColor(new Color(255, 255, 0, 100));
        g.fillRect(x, y, width, height);
        
        // 边框
        g.setColor(Color.WHITE);
        g.drawRect(x, y, width, height);
        
        // 根据类型绘制不同的图标
        switch (type) {
            case TYPE_HELMET:
                // 头盔 - 无敌
                drawHelmet(g);
                break;
            case TYPE_CLOCK:
                // 时钟 - 时间停止
                drawClock(g);
                break;
            case TYPE_SHOVEL:
                // 铲子 - 加固基地
                drawShovel(g);
                break;
            case TYPE_STAR:
                // 星星 - 升级
                drawStar(g);
                break;
            case TYPE_BOMB:
                // 炸弹 - 消灭敌人
                drawBomb(g);
                break;
            case TYPE_TANK:
                // 坦克 - 增加生命
                drawTank(g);
                break;
            case TYPE_SHIELD:
                // 护盾 - 无敌版特色
                drawShield(g);
                break;
            case TYPE_LASER:
                // 激光 - 无敌版特色
                drawLaser(g);
                break;
        }
    }
    
    /**
     * 绘制头盔
     */
    private void drawHelmet(Graphics2D g) {
        g.setColor(Color.YELLOW);
        g.fillOval(x + 6, y + 8, 20, 16);
        g.setColor(new Color(200, 150, 0));
        g.fillOval(x + 8, y + 10, 16, 12);
        g.setColor(Color.YELLOW);
        g.fillRect(x + 12, y + 6, 8, 4);
    }
    
    /**
     * 绘制时钟
     */
    private void drawClock(Graphics2D g) {
        g.setColor(Color.WHITE);
        g.fillOval(x + 4, y + 4, 24, 24);
        g.setColor(Color.BLACK);
        g.drawOval(x + 4, y + 4, 24, 24);
        g.fillOval(x + 14, y + 14, 4, 4);
        g.drawLine(x + 16, y + 16, x + 16, y + 8);
        g.drawLine(x + 16, y + 16, x + 22, y + 16);
    }
    
    /**
     * 绘制铲子
     */
    private void drawShovel(Graphics2D g) {
        g.setColor(new Color(139, 69, 19));
        g.fillRect(x + 14, y + 4, 4, 20);
        g.setColor(new Color(192, 192, 192));
        g.fillRect(x + 8, y + 20, 16, 10);
        g.setColor(Color.DARK_GRAY);
        g.drawRect(x + 8, y + 20, 16, 10);
    }
    
    /**
     * 绘制星星
     */
    private void drawStar(Graphics2D g) {
        g.setColor(Color.YELLOW);
        int[] xPoints = {x + 16, x + 20, x + 28, x + 22, x + 24, x + 16, x + 8, x + 10, x + 4, x + 12};
        int[] yPoints = {y + 4, y + 12, y + 12, y + 18, y + 26, y + 22, y + 26, y + 18, y + 12, y + 12};
        g.fillPolygon(xPoints, yPoints, 10);
    }
    
    /**
     * 绘制炸弹
     */
    private void drawBomb(Graphics2D g) {
        g.setColor(Color.BLACK);
        g.fillOval(x + 6, y + 8, 20, 20);
        g.setColor(new Color(255, 100, 0));
        g.fillOval(x + 14, y + 2, 4, 8);
        g.setColor(Color.YELLOW);
        g.fillOval(x + 13, y + 0, 6, 4);
        g.setColor(Color.WHITE);
        g.fillOval(x + 10, y + 12, 6, 6);
    }
    
    /**
     * 绘制坦克
     */
    private void drawTank(Graphics2D g) {
        g.setColor(Color.GREEN);
        g.fillRect(x + 6, y + 10, 20, 16);
        g.setColor(Color.DARK_GRAY);
        g.fillRect(x + 2, y + 8, 6, 20);
        g.fillRect(x + 24, y + 8, 6, 20);
        g.setColor(Color.GREEN.darker());
        g.fillOval(x + 10, y + 12, 12, 12);
        g.setColor(Color.BLACK);
        g.fillRect(x + 14, y + 4, 4, 10);
    }
    
    /**
     * 绘制护盾（无敌版特色）
     */
    private void drawShield(Graphics2D g) {
        g.setColor(new Color(0, 200, 255));
        g.fillRect(x + 8, y + 6, 16, 4);
        g.fillRect(x + 6, y + 10, 20, 12);
        g.fillRect(x + 8, y + 22, 16, 4);
        g.fillRect(x + 12, y + 26, 8, 4);
        
        // 内部高光
        g.setColor(new Color(150, 230, 255));
        g.fillRect(x + 10, y + 12, 4, 8);
        
        // 边框
        g.setColor(new Color(0, 100, 200));
        g.drawRect(x + 6, y + 6, 20, 24);
    }
    
    /**
     * 绘制激光（无敌版特色）
     */
    private void drawLaser(Graphics2D g) {
        // 枪身
        g.setColor(Color.DARK_GRAY);
        g.fillRect(x + 8, y + 12, 18, 8);
        
        // 激光束
        g.setColor(Color.RED);
        g.fillRect(x + 2, y + 14, 8, 4);
        
        // 光晕效果
        g.setColor(new Color(255, 0, 0, 100));
        g.fillOval(x, y + 12, 12, 8);
        
        // 高光
        g.setColor(Color.YELLOW);
        g.fillRect(x + 2, y + 15, 4, 2);
        
        // 瞄准器
        g.setColor(Color.RED);
        g.drawOval(x + 2, y + 10, 8, 8);
        g.drawLine(x + 0, y + 14, x + 10, y + 14);
        g.drawLine(x + 6, y + 8, x + 6, y + 20);
    }
    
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
    
    public int getType() {
        return type;
    }
    
    public void setType(int type) {
        this.type = type;
    }
    
    public int getWidth() {
        return width;
    }
    
    public int getHeight() {
        return height;
    }
}
