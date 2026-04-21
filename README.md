# Simple Messenger

Простой клиент-серверный мессенджер для обмена текстовыми сообщениями.
Реализовано по ТЗ без форматирования, групповых чатов, шифрования и истории.

## Архитектура

- **Сервер**: Java SE, сокеты, многопоточность, логирование
- **Клиент**: Java Swing, FlatLaf (тёмная тема), Gson
- **Авторизация**: логин/пароль, хеширование BCrypt
- **Сообщения**: текстовые, между двумя пользователями

## Стек

- Java 17
- Maven 3.9+
- Gson
- BCrypt
- SLF4J + Logback
- FlatLaf (UI)

## Сборка и запуск



### 1. Сборка проекта

Находясь в папке проекта

```bash
mvn clean install
```

### 2. Запуск сервера

```bash
cd server
mvn exec:java -Dexec.mainClass="com.messenger.server.ServerApp"
```

### 3. Запуск клиента

```bash
cd client
mvn exec:java -Dexec.mainClass="com.messenger.client.ClientApp"
```

### Также можно указать порт:
по умолчанию значение порта 8888, но его можно поменять установив переменную окружения.
mvn exec:java -Dexec.mainClass="com.messenger.client.ClientApp" -D MESSENGER_PORT=9432
Если меняете порт нужно изменить и на сервере тоже.

### 4. Тестовые пользователи

| Логин | Пароль   |
|-------|----------|
| alice | pass123  |
| bob   | secret   |
| test  | test     |