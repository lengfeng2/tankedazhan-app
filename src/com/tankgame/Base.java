package com.tankgame;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;

/**
 * 基地类
 */
public class Base {
    private int x;
    private int y;
    private int size;
    private boolean destroyed;
    
    /**
     * 构造函数
     * @param x X坐标
     * @param y Y坐标
     */
    public Base(int x, int y) {
        this.x = x;
        this.y = y;
        this.size = GamePanel.TILE_SIZE;
        this.destroyed = false;
    }
    
    /**
     * 获取X坐标
     * @return X坐标
     */
    public int getX() {
        return x;
    }
    
    /**
     * 获取Y坐标
     * @return Y坐标
     */
    public int getY() {
        return y;
    }
    
    /**
     * 获取尺寸
     * @return 尺寸
     */
    public int getSize() {
        return size;
    }
    
    /**
     * 检查是否已摧毁
     * @return 是否已摧毁
     */
    public boolean isDestroyed() {
        return destroyed;
    }
    
    /**
     * 设置摧毁状态
     * @param destroyed 摧毁状态
     */
    public void setDestroyed(boolean destroyed) {
        this.destroyed = destroyed;
    }
    
    /**
     * 获取碰撞边界
     * @return 边界矩形
     */
    public Rectangle getBounds() {
        return new Rectangle(x, y, size, size);
    }
    
    /**
     * 渲染基地
     * @param g 图形上下文
     */
    public void render(Graphics2D g) {
        if (destroyed) {
            // 摧毁的基地
            g.setColor(Color.RED);
            g.fillRect(x, y, size, size);
            
            // 绘制叉号
            g.setColor(Color.BLACK);
            g.drawLine(x, y, x + size, y + size);
            g.drawLine(x + size, y, x, y + size);
        } else {
            // 正常基地 - 老鹰图标
            g.setColor(Color.YELLOW);
            g.fillRect(x, y, size, size);
            
            // 边框
            g.setColor(Color.BLACK);
            g.drawRect(x, y, size, size);
            
            // 简化的老鹰图案
            g.setColor(new Color(139, 69, 19));
            // 身体
            g.fillOval(x + 8, y + 10, 16, 18);
            // 头
            g.fillOval(x + 10, y + 6, 12, 10);
            // 眼睛
            g.setColor(Color.WHITE);
            g.fillOval(x + 12, y + 8, 3, 3);
            g.fillOval(x + 17, y + 8, 3, 3);
            // 翅膀
            g.setColor(new Color(139, 69, 19));
            g.fillRect(x + 4, y + 12, 6, 10);
            g.fillRect(x + 22, y + 12, 6, 10);
        }
    }
}
