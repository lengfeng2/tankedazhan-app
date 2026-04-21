package com.tankgame;

import java.awt.Graphics2D;
import java.util.Random;

/**
 * 游戏地图类
 */
public class GameMap {
    private int width;
    private int height;
    private Tile[][] tiles;
    private Random random;
    
    // 保存基地周围的原始瓦片类型，用于加固/恢复
    private int[][] originalBaseTiles;
    
    /**
     * 构造函数
     * @param width 地图宽度（瓦片数）
     * @param height 地图高度（瓦片数）
     */
    public GameMap(int width, int height) {
        this.width = width;
        this.height = height;
        this.tiles = new Tile[height][width];
        this.random = new Random();
        this.originalBaseTiles = new int[3][3];
    }
    
    /**
     * 生成关卡地图
     * @param level 关卡号
     */
    public void generateLevel(int level) {
        // 清空地图
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                tiles[y][x] = null;
            }
        }
        
        // 根据关卡生成不同的地图
        switch (level % 5) {
            case 1:
                generateLevel1();
                break;
            case 2:
                generateLevel2();
                break;
            case 3:
                generateLevel3();
                break;
            case 4:
                generateLevel4();
                break;
            case 0:
                generateLevel5();
                break;
        }
        
        // 保存基地周围的瓦片类型
        saveBaseTiles();
    }
    
    /**
     * 关卡1 - 经典布局
     */
    private void generateLevel1() {
        // 基地周围的砖块
        for (int y = height - 4; y <= height - 2; y++) {
            for (int x = 11; x <= 13; x++) {
                if (y == height - 3 && x == 12) {
                    // 基地位置，留空
                    continue;
                }
                tiles[y][x] = new Tile(
                    x * GamePanel.TILE_SIZE,
                    y * GamePanel.TILE_SIZE,
                    Tile.TYPE_BRICK,
                    GamePanel.TILE_SIZE
                );
            }
        }
        
        // 中间区域的砖块
        for (int x = 5; x <= 9; x++) {
            for (int y = 4; y <= 12; y++) {
                if (random.nextDouble() < 0.6) {
                    tiles[y][x] = new Tile(
                        x * GamePanel.TILE_SIZE,
                        y * GamePanel.TILE_SIZE,
                        Tile.TYPE_BRICK,
                        GamePanel.TILE_SIZE
                    );
                }
            }
        }
        
        for (int x = 15; x <= 19; x++) {
            for (int y = 4; y <= 12; y++) {
                if (random.nextDouble() < 0.6) {
                    tiles[y][x] = new Tile(
                        x * GamePanel.TILE_SIZE,
                        y * GamePanel.TILE_SIZE,
                        Tile.TYPE_BRICK,
                        GamePanel.TILE_SIZE
                    );
                }
            }
        }
        
        // 一些钢铁块
        tiles[6][12] = new Tile(
            12 * GamePanel.TILE_SIZE,
            6 * GamePanel.TILE_SIZE,
            Tile.TYPE_STEEL,
            GamePanel.TILE_SIZE
        );
        tiles[6][13] = new Tile(
            13 * GamePanel.TILE_SIZE,
            6 * GamePanel.TILE_SIZE,
            Tile.TYPE_STEEL,
            GamePanel.TILE_SIZE
        );
    }
    
    /**
     * 关卡2 - 对称布局
     */
    private void generateLevel2() {
        // 基地周围的砖块
        for (int y = height - 4; y <= height - 2; y++) {
            for (int x = 11; x <= 13; x++) {
                if (y == height - 3 && x == 12) {
                    continue;
                }
                tiles[y][x] = new Tile(
                    x * GamePanel.TILE_SIZE,
                    y * GamePanel.TILE_SIZE,
                    Tile.TYPE_BRICK,
                    GamePanel.TILE_SIZE
                );
            }
        }
        
        // 中间钢铁墙
        for (int y = 5; y <= 14; y++) {
            tiles[y][12] = new Tile(
                12 * GamePanel.TILE_SIZE,
                y * GamePanel.TILE_SIZE,
                Tile.TYPE_STEEL,
                GamePanel.TILE_SIZE
            );
        }
        
        // 两侧砖块
        for (int x = 3; x <= 7; x++) {
            for (int y = 5; y <= 15; y++) {
                if (random.nextDouble() < 0.5) {
                    tiles[y][x] = new Tile(
                        x * GamePanel.TILE_SIZE,
                        y * GamePanel.TILE_SIZE,
                        Tile.TYPE_BRICK,
                        GamePanel.TILE_SIZE
                    );
                }
            }
        }
        
        for (int x = 17; x <= 21; x++) {
            for (int y = 5; y <= 15; y++) {
                if (random.nextDouble() < 0.5) {
                    tiles[y][x] = new Tile(
                        x * GamePanel.TILE_SIZE,
                        y * GamePanel.TILE_SIZE,
                        Tile.TYPE_BRICK,
                        GamePanel.TILE_SIZE
                    );
                }
            }
        }
        
        // 水域
        for (int x = 9; x <= 11; x++) {
            for (int y = 8; y <= 10; y++) {
                tiles[y][x] = new Tile(
                    x * GamePanel.TILE_SIZE,
                    y * GamePanel.TILE_SIZE,
                    Tile.TYPE_WATER,
                    GamePanel.TILE_SIZE
                );
            }
        }
        
        for (int x = 13; x <= 15; x++) {
            for (int y = 8; y <= 10; y++) {
                tiles[y][x] = new Tile(
                    x * GamePanel.TILE_SIZE,
                    y * GamePanel.TILE_SIZE,
                    Tile.TYPE_WATER,
                    GamePanel.TILE_SIZE
                );
            }
        }
    }
    
    /**
     * 关卡3 - 迷宫布局
     */
    private void generateLevel3() {
        // 基地周围的砖块
        for (int y = height - 4; y <= height - 2; y++) {
            for (int x = 11; x <= 13; x++) {
                if (y == height - 3 && x == 12) {
                    continue;
                }
                tiles[y][x] = new Tile(
                    x * GamePanel.TILE_SIZE,
                    y * GamePanel.TILE_SIZE,
                    Tile.TYPE_BRICK,
                    GamePanel.TILE_SIZE
                );
            }
        }
        
        // 迷宫式布局
        // 外围钢铁
        for (int x = 2; x <= 22; x += 2) {
            tiles[3][x] = new Tile(
                x * GamePanel.TILE_SIZE,
                3 * GamePanel.TILE_SIZE,
                Tile.TYPE_STEEL,
                GamePanel.TILE_SIZE
            );
        }
        
        // 中间通道
        for (int y = 5; y <= 16; y += 3) {
            for (int x = 2; x <= 22; x++) {
                if (x != 12 && x != 13) {
                    if (random.nextDouble() < 0.7) {
                        tiles[y][x] = new Tile(
                            x * GamePanel.TILE_SIZE,
                            y * GamePanel.TILE_SIZE,
                            Tile.TYPE_BRICK,
                            GamePanel.TILE_SIZE
                        );
                    }
                }
            }
        }
        
        // 草地隐藏区域
        for (int x = 5; x <= 7; x++) {
            for (int y = 10; y <= 12; y++) {
                tiles[y][x] = new Tile(
                    x * GamePanel.TILE_SIZE,
                    y * GamePanel.TILE_SIZE,
                    Tile.TYPE_GRASS,
                    GamePanel.TILE_SIZE
                );
            }
        }
        
        for (int x = 17; x <= 19; x++) {
            for (int y = 10; y <= 12; y++) {
                tiles[y][x] = new Tile(
                    x * GamePanel.TILE_SIZE,
                    y * GamePanel.TILE_SIZE,
                    Tile.TYPE_GRASS,
                    GamePanel.TILE_SIZE
                );
            }
        }
    }
    
    /**
     * 关卡4 - 复杂布局
     */
    private void generateLevel4() {
        // 基地周围的砖块
        for (int y = height - 4; y <= height - 2; y++) {
            for (int x = 11; x <= 13; x++) {
                if (y == height - 3 && x == 12) {
                    continue;
                }
                tiles[y][x] = new Tile(
                    x * GamePanel.TILE_SIZE,
                    y * GamePanel.TILE_SIZE,
                    Tile.TYPE_STEEL,
                    GamePanel.TILE_SIZE
                );
            }
        }
        
        // 多个小区域
        // 左上区域
        for (int x = 2; x <= 8; x++) {
            for (int y = 3; y <= 7; y++) {
                if (random.nextDouble() < 0.6) {
                    tiles[y][x] = new Tile(
                        x * GamePanel.TILE_SIZE,
                        y * GamePanel.TILE_SIZE,
                        Tile.TYPE_BRICK,
                        GamePanel.TILE_SIZE
                    );
                }
            }
        }
        
        // 右上区域
        for (int x = 16; x <= 22; x++) {
            for (int y = 3; y <= 7; y++) {
                if (random.nextDouble() < 0.6) {
                    tiles[y][x] = new Tile(
                        x * GamePanel.TILE_SIZE,
                        y * GamePanel.TILE_SIZE,
                        Tile.TYPE_BRICK,
                        GamePanel.TILE_SIZE
                    );
                }
            }
        }
        
        // 中间区域
        for (int x = 8; x <= 16; x++) {
            for (int y = 8; y <= 12; y++) {
                if (random.nextDouble() < 0.5) {
                    tiles[y][x] = new Tile(
                        x * GamePanel.TILE_SIZE,
                        y * GamePanel.TILE_SIZE,
                        Tile.TYPE_STEEL,
                        GamePanel.TILE_SIZE
                    );
                }
            }
        }
        
        // 水域
        for (int x = 2; x <= 6; x++) {
            for (int y = 12; y <= 15; y++) {
                tiles[y][x] = new Tile(
                    x * GamePanel.TILE_SIZE,
                    y * GamePanel.TILE_SIZE,
                    Tile.TYPE_WATER,
                    GamePanel.TILE_SIZE
                );
            }
        }
        
        for (int x = 18; x <= 22; x++) {
            for (int y = 12; y <= 15; y++) {
                tiles[y][x] = new Tile(
                    x * GamePanel.TILE_SIZE,
                    y * GamePanel.TILE_SIZE,
                    Tile.TYPE_WATER,
                    GamePanel.TILE_SIZE
                );
            }
        }
        
        // 草地
        for (int x = 9; x <= 15; x++) {
            for (int y = 14; y <= 16; y++) {
                if (tiles[y][x] == null) {
                    tiles[y][x] = new Tile(
                        x * GamePanel.TILE_SIZE,
                        y * GamePanel.TILE_SIZE,
                        Tile.TYPE_GRASS,
                        GamePanel.TILE_SIZE
                    );
                }
            }
        }
    }
    
    /**
     * 关卡5 - 挑战布局
     */
    private void generateLevel5() {
        // 基地周围的钢铁
        for (int y = height - 4; y <= height - 2; y++) {
            for (int x = 11; x <= 13; x++) {
                if (y == height - 3 && x == 12) {
                    continue;
                }
                tiles[y][x] = new Tile(
                    x * GamePanel.TILE_SIZE,
                    y * GamePanel.TILE_SIZE,
                    Tile.TYPE_STEEL,
                    GamePanel.TILE_SIZE
                );
            }
        }
        
        // 大量钢铁块
        for (int x = 4; x <= 20; x += 2) {
            for (int y = 4; y <= 16; y += 2) {
                if (random.nextDouble() < 0.7) {
                    tiles[y][x] = new Tile(
                        x * GamePanel.TILE_SIZE,
                        y * GamePanel.TILE_SIZE,
                        Tile.TYPE_STEEL,
                        GamePanel.TILE_SIZE
                    );
                }
            }
        }
        
        // 少量砖块
        for (int x = 5; x <= 19; x += 4) {
            for (int y = 5; y <= 15; y += 4) {
                tiles[y][x] = new Tile(
                    x * GamePanel.TILE_SIZE,
                    y * GamePanel.TILE_SIZE,
                    Tile.TYPE_BRICK,
                    GamePanel.TILE_SIZE
                );
            }
        }
        
        // 中央水域
        for (int x = 10; x <= 14; x++) {
            for (int y = 7; y <= 11; y++) {
                tiles[y][x] = new Tile(
                    x * GamePanel.TILE_SIZE,
                    y * GamePanel.TILE_SIZE,
                    Tile.TYPE_WATER,
                    GamePanel.TILE_SIZE
                );
            }
        }
        
        // 草地隐藏点
        tiles[8][5] = new Tile(
            5 * GamePanel.TILE_SIZE,
            8 * GamePanel.TILE_SIZE,
            Tile.TYPE_GRASS,
            GamePanel.TILE_SIZE
        );
        tiles[8][19] = new Tile(
            19 * GamePanel.TILE_SIZE,
            8 * GamePanel.TILE_SIZE,
            Tile.TYPE_GRASS,
            GamePanel.TILE_SIZE
        );
    }
    
    /**
     * 保存基地周围的瓦片类型
     */
    private void saveBaseTiles() {
        int baseX = 12;
        int baseY = height - 3;
        
        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                int x = baseX + dx;
                int y = baseY + dy;
                
                if (y >= 0 && y < height && x >= 0 && x < width) {
                    Tile tile = tiles[y][x];
                    originalBaseTiles[dy + 1][dx + 1] = (tile != null) ? tile.getType() : Tile.TYPE_EMPTY;
                }
            }
        }
    }
    
    /**
     * 加固基地（将周围的砖块变为钢铁）
     */
    public void reinforceBase() {
        int baseX = 12;
        int baseY = height - 3;
        
        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                int x = baseX + dx;
                int y = baseY + dy;
                
                if (y >= 0 && y < height && x >= 0 && x < width) {
                    if (!(dy == 0 && dx == 0)) { // 不包括基地本身
                        tiles[y][x] = new Tile(
                            x * GamePanel.TILE_SIZE,
                            y * GamePanel.TILE_SIZE,
                            Tile.TYPE_STEEL,
                            GamePanel.TILE_SIZE
                        );
                    }
                }
            }
        }
    }
    
    /**
     * 恢复基地周围的瓦片
     */
    public void restoreBase() {
        int baseX = 12;
        int baseY = height - 3;
        
        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                int x = baseX + dx;
                int y = baseY + dy;
                
                if (y >= 0 && y < height && x >= 0 && x < width) {
                    if (!(dy == 0 && dx == 0)) { // 不包括基地本身
                        int originalType = originalBaseTiles[dy + 1][dx + 1];
                        if (originalType != Tile.TYPE_EMPTY) {
                            tiles[y][x] = new Tile(
                                x * GamePanel.TILE_SIZE,
                                y * GamePanel.TILE_SIZE,
                                originalType,
                                GamePanel.TILE_SIZE
                            );
                        } else {
                            tiles[y][x] = null;
                        }
                    }
                }
            }
        }
    }
    
    /**
     * 获取指定位置的瓦片
     * @param x X坐标（瓦片索引）
     * @param y Y坐标（瓦片索引）
     * @return 瓦片对象
     */
    public Tile getTile(int x, int y) {
        if (x >= 0 && x < width && y >= 0 && y < height) {
            return tiles[y][x];
        }
        return null;
    }
    
    /**
     * 设置指定位置的瓦片
     * @param x X坐标（瓦片索引）
     * @param y Y坐标（瓦片索引）
     * @param tile 瓦片对象
     */
    public void setTile(int x, int y, Tile tile) {
        if (x >= 0 && x < width && y >= 0 && y < height) {
            tiles[y][x] = tile;
        }
    }
    
    /**
     * 获取地图宽度（瓦片数）
     * @return 宽度
     */
    public int getWidth() {
        return width;
    }
    
    /**
     * 获取地图高度（瓦片数）
     * @return 高度
     */
    public int getHeight() {
        return height;
    }
    
    /**
     * 渲染地图
     * @param g 图形上下文
     */
    public void render(Graphics2D g) {
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Tile tile = tiles[y][x];
                if (tile != null) {
                    tile.render(g);
                }
            }
        }
    }
}
