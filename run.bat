@echo off
chcp 65001 >nul
if not exist out mkdir out
javac -encoding UTF-8 -d out src\*.java || exit /b 1
xcopy /E /I /Y /Q resources\location out\location >nul
echo.
echo 1 - Main (меню: лаба 5 + логування + вибір мови)
echo 2 - ReflectionDemo (рефлексія)
set /p choice=Ваш вибір: 
if "%choice%"=="2" (
  java -Dfile.encoding=UTF-8 -cp out ReflectionDemo
) else (
  java -Dfile.encoding=UTF-8 -cp out Main
)
pause
