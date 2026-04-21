package com.tankgame;

import javax.swing.JFrame;

/**
 * 坦克大战游戏主类
 */
public class TankGameMain {
    public static void main(String[] args) {
        // 创建游戏窗口
        JFrame frame = new JFrame("坦克大战 - 无敌版");
        GamePanel gamePanel = new GamePanel();
        
        frame.add(gamePanel);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 600);
        frame.setLocationRelativeTo(null); // 居中显示
        frame.setResizable(false);
        frame.setVisible(true);
        
        // 启动游戏线程
        new Thread(gamePanel).start();
    }
}
