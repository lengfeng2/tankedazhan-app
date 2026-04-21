package com.tankgame;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;

/**
 * 地图瓦片类
 */
public class Tile {
    // 瓦片类型
    public static final int TYPE_EMPTY = 0;
    public static final int TYPE_BRICK = 1;
    public static final int TYPE_STEEL = 2;
    public static final int TYPE_WATER = 3;
    public static final int TYPE_GRASS = 4;
    
    private int x;
    private int y;
    private int type;
    private int size;
    
    /**
     * 构造函数
     * @param x X坐标
     * @param y Y坐标
     * @param type 瓦片类型
     * @param size 瓦片大小
     */
    public Tile(int x, int y, int type, int size) {
        this.x = x;
        this.y = y;
        this.type = type;
        this.size = size;
    }
    
    /**
     * 获取瓦片类型
     * @return 瓦片类型
     */
    public int getType() {
        return type;
    }
    
    /**
     * 设置瓦片类型
     * @param type 瓦片类型
     */
    public void setType(int type) {
        this.type = type;
    }
    
    /**
     * 检查瓦片是否为实心（不可通过）
     * @return 是否实心
     */
    public boolean isSolid() {
        return type == TYPE_BRICK || type == TYPE_STEEL || type == TYPE_WATER;
    }
    
    /**
     * 检查瓦片是否可破坏
     * @return 是否可破坏
     */
    public boolean isDestructible() {
        return type == TYPE_BRICK;
    }
    
    /**
     * 获取碰撞边界
     * @return 边界矩形
     */
    public Rectangle getBounds() {
        return new Rectangle(x, y, size, size);
    }
    
    /**
     * 渲染瓦片
     * @param g 图形上下文
     */
    public void render(Graphics2D g) {
        switch (type) {
            case TYPE_BRICK:
                // 砖块
                g.setColor(new Color(139, 69, 19)); // 棕色
                g.fillRect(x, y, size, size);
                
                // 砖块纹理
                g.setColor(new Color(205, 133, 63)); // 浅棕色
                g.fillRect(x + 2, y + 2, size / 2 - 3, size / 2 - 3);
                g.fillRect(x + size / 2 + 1, y + 2, size / 2 - 3, size / 2 - 3);
                g.fillRect(x + 2, y + size / 2 + 1, size / 2 - 3, size / 2 - 3);
                g.fillRect(x + size / 2 + 1, y + size / 2 + 1, size / 2 - 3, size / 2 - 3);
                
                // 边框
                g.setColor(Color.BLACK);
                g.drawRect(x, y, size, size);
                g.drawLine(x, y + size / 2, x + size, y + size / 2);
                g.drawLine(x + size / 2, y, x + size / 2, y + size / 2);
                g.drawLine(x + size / 2, y + size / 2, x + size, y + size / 2);
                break;
                
            case TYPE_STEEL:
                // 钢铁
                g.setColor(new Color(192, 192, 192)); // 灰色
                g.fillRect(x, y, size, size);
                
                // 钢铁纹理
                g.setColor(new Color(220, 220, 220)); // 浅灰色
                g.fillRect(x + 3, y + 3, size - 6, size - 6);
                
                // 高光
                g.setColor(Color.WHITE);
                g.drawLine(x + 3, y + 3, x + 3, y + size - 4);
                g.drawLine(x + 3, y + 3, x + size - 4, y + 3);
                
                // 边框
                g.setColor(Color.DARK_GRAY);
                g.drawRect(x, y, size, size);
                break;
                
            case TYPE_WATER:
                // 水
                g.setColor(new Color(0, 100, 200)); // 蓝色
                g.fillRect(x, y, size, size);
                
                // 水波纹
                g.setColor(new Color(0, 150, 255)); // 浅蓝色
                g.drawLine(x + 5, y + 5, x + 15, y + 10);
                g.drawLine(x + 10, y + 15, x + 25, y + 20);
                g.drawLine(x + 5, y + 25, x + 20, y + 28);
                break;
                
            case TYPE_GRASS:
                // 草地
                g.setColor(new Color(34, 139, 34)); // 绿色
                g.fillRect(x, y, size, size);
                
                // 草地纹理
                g.setColor(new Color(50, 180, 50)); // 浅绿色
                for (int i = 0; i < 5; i++) {
                    int grassX = x + (int) (Math.random() * (size - 4));
                    int grassY = y + (int) (Math.random() * (size - 8));
                    g.fillRect(grassX, grassY, 2, 8);
                }
                break;
        }
    }
}
