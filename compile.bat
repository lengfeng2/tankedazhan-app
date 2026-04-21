@echo off
echo ========================================
echo    坦克大战 - 无敌版
echo ========================================
echo.

echo 正在编译游戏...
if not exist bin mkdir bin
javac -encoding UTF-8 -d bin src\com\tankgame\*.java

if %errorlevel% equ 0 (
    echo 编译成功！
    echo.
    echo 正在启动游戏...
    java -cp bin com.tankgame.TankGameMain
) else (
    echo 编译失败，请检查代码错误。
    pause
)
