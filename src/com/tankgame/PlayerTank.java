package com.tankgame;

import java.awt.Color;
import java.awt.Graphics2D;

/**
 * 玩家坦克类
 */
public class PlayerTank extends Tank {
    // 闪烁效果
    private long lastBlinkTime;
    private boolean blinkVisible;
    
    /**
     * 构造函数
     * @param x X坐标
     * @param y Y坐标
     * @param direction 方向
     */
    public PlayerTank(int x, int y, Direction direction) {
        super(x, y, direction);
        this.lastBlinkTime = 0;
        this.blinkVisible = true;
    }
    
    @Override
    public void render(Graphics2D g) {
        // 无敌状态闪烁
        if (invincible) {
            long currentTime = System.currentTimeMillis();
            if (currentTime - lastBlinkTime > 100) {
                lastBlinkTime = currentTime;
                blinkVisible = !blinkVisible;
            }
            
            if (!blinkVisible) {
                return;
            }
        }
        
        // 绘制坦克主体
        g.setColor(Color.YELLOW);
        g.fillRect(x + 4, y + 4, width - 8, height - 8);
        
        // 绘制履带
        g.setColor(new Color(139, 69, 19)); // 棕色
        g.fillRect(x, y, 8, height);
        g.fillRect(x + width - 8, y, 8, height);
        
        // 履带纹理
        g.setColor(Color.BLACK);
        for (int i = 0; i < height; i += 6) {
            g.fillRect(x + 2, y + i, 4, 2);
            g.fillRect(x + width - 6, y + i, 4, 2);
        }
        
        // 绘制炮塔
        g.setColor(new Color(205, 133, 63)); // 浅棕色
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
        
        // 护盾效果
        if (shielded) {
            g.setColor(new Color(0, 200, 255, 100)); // 半透明青色
            g.drawOval(x - 4, y - 4, width + 8, height + 8);
            g.drawOval(x - 2, y - 2, width + 4, height + 4);
        }
        
        // 激光效果
        if (laserEnabled) {
            g.setColor(new Color(255, 0, 0, 150)); // 半透明红色
            g.drawRect(x - 2, y - 2, width + 4, height + 4);
        }
        
        // 等级显示
        if (level > 1) {
            g.setColor(Color.RED);
            g.drawString("" + level, x + 2, y + 12);
        }
    }
}
