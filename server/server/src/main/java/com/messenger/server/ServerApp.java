package com.messenger.server;

import com.messenger.server.network.ServerSocketHandler;

public class ServerApp {
    public static void main(String[] args) {
        new ServerSocketHandler().start();
    }
}