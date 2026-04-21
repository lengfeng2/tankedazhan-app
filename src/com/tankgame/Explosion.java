package com.tankgame;

import java.awt.Color;
import java.awt.Graphics2D;

/**
 * 爆炸效果类
 */
public class Explosion {
    private int x;
    private int y;
    private int currentFrame;
    private int totalFrames;
    private int maxRadius;
    private boolean finished;
    
    /**
     * 构造函数
     * @param x X坐标
     * @param y Y坐标
     */
    public Explosion(int x, int y) {
        this.x = x;
        this.y = y;
        this.currentFrame = 0;
        this.totalFrames = 15;
        this.maxRadius = 40;
        this.finished = false;
    }
    
    /**
     * 更新爆炸效果
     */
    public void update() {
        currentFrame++;
        if (currentFrame >= totalFrames) {
            finished = true;
        }
    }
    
    /**
     * 渲染爆炸效果
     * @param g 图形上下文
     */
    public void render(Graphics2D g) {
        if (finished) {
            return;
        }
        
        // 计算当前帧的半径和透明度
        float progress = (float) currentFrame / totalFrames;
        int radius = (int) (maxRadius * progress);
        int alpha = (int) (255 * (1 - progress));
        
        // 外焰
        g.setColor(new Color(255, 100, 0, alpha));
        g.fillOval(x - radius, y - radius, radius * 2, radius * 2);
        
        // 中焰
        int innerRadius = (int) (radius * 0.7);
        g.setColor(new Color(255, 200, 0, alpha));
        g.fillOval(x - innerRadius, y - innerRadius, innerRadius * 2, innerRadius * 2);
        
        // 内焰
        int coreRadius = (int) (radius * 0.4);
        g.setColor(new Color(255, 255, 255, alpha));
        g.fillOval(x - coreRadius, y - coreRadius, coreRadius * 2, coreRadius * 2);
        
        // 火花
        if (currentFrame < totalFrames / 2) {
            g.setColor(new Color(255, 255, 0, 200));
            for (int i = 0; i < 8; i++) {
                double angle = Math.toRadians(i * 45);
                int sparkX = x + (int) (Math.cos(angle) * radius * 0.8);
                int sparkY = y + (int) (Math.sin(angle) * radius * 0.8);
                g.fillOval(sparkX - 2, sparkY - 2, 4, 4);
            }
        }
    }
    
    /**
     * 检查爆炸是否完成
     * @return 是否完成
     */
    public boolean isFinished() {
        return finished;
    }
    
    // Getter方法
    public int getX() {
        return x;
    }
    
    public int getY() {
        return y;
    }
}
