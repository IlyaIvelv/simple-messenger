@echo off
title Simple Messenger Launcher

REM Убедитесь, что вы находитесь в корне проекта
if not exist "server\target" (
    echo Сборка проекта...
    call mvn clean install -q
    if %errorlevel% neq 0 (
        echo Ошибка сборки!
        pause
        exit /b %errorlevel%
    )
)

echo.
echo Запуск сервера и 3 клиентов...

REM Запуск сервера в отдельном окне
start "Messenger Server" cmd /k "cd /d server && mvn exec:java -Dexec.mainClass=com.messenger.server.ServerApp"

timeout /t 3 /nobreak >nul

REM Запуск первого клиента (alice)
start "Messenger Client - Alice" cmd /k "cd /d client && mvn exec:java -Dexec.mainClass=com.messenger.client.ClientApp"

timeout /t 3 /nobreak >nul

REM Запуск второго клиента (bob)
start "Messenger Client - Bob" cmd /k "cd /d client && mvn exec:java -Dexec.mainClass=com.messenger.client.ClientApp"

timeout /t 3 /nobreak >nul

REM Запуск третьего клиента (test)
start "Messenger Client - Test" cmd /k "cd /d client && mvn exec:java -Dexec.mainClass=com.messenger.client.ClientApp"

echo.
echo Сервер и 3 клиента запущены.
echo В каждом окне откроется свой процесс.
echo.
pause