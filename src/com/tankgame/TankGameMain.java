package com.tankgame;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.Dimension;

/**
 * 坦克大战游戏主类
 */
public class TankGameMain {
    private static JFrame frame;
    private static GamePanel gamePanel;
    private static boolean isFullScreen = false;
    private static GraphicsDevice graphicsDevice;
    
    public static void main(String[] args) {
        // 确保在EDT线程中创建GUI
        SwingUtilities.invokeLater(() -> {
            createAndShowGUI();
        });
    }
    
    private static void createAndShowGUI() {
        // 获取图形设备
        GraphicsEnvironment graphicsEnvironment = GraphicsEnvironment.getLocalGraphicsEnvironment();
        graphicsDevice = graphicsEnvironment.getDefaultScreenDevice();
        
        // 创建游戏窗口
        frame = new JFrame("坦克大战 - 无敌版");
        gamePanel = new GamePanel();
        
        frame.add(gamePanel);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        // 计算正确的窗口大小（包含标题栏）
        frame.pack();
        
        frame.setLocationRelativeTo(null); // 居中显示
        frame.setResizable(false);
        frame.setVisible(true);
        
        // 启动游戏线程
        new Thread(gamePanel).start();
    }
    
    /**
     * 切换全屏模式
     */
    public static void toggleFullScreen() {
        if (graphicsDevice.isFullScreenSupported()) {
            if (isFullScreen) {
                // 退出全屏 - 必须先 dispose，再设置 undecorated
                graphicsDevice.setFullScreenWindow(null);
                frame.dispose();
                frame.setUndecorated(false);
                frame.pack();
                frame.setLocationRelativeTo(null);
                frame.setVisible(true);
                isFullScreen = false;
            } else {
                // 进入全屏
                frame.dispose();
                frame.setUndecorated(true);
                graphicsDevice.setFullScreenWindow(frame);
                isFullScreen = true;
            }
        }
    }
    
    /**
     * 检查是否全屏
     */
    public static boolean isFullScreen() {
        return isFullScreen;
    }
}
