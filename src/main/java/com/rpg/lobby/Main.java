package com.rpg.lobby;

import com.rpg.lobby.installer.LobbyInstaller;
import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;
import org.glassfish.jersey.server.ResourceConfig;

import java.net.URI;
import java.util.concurrent.CountDownLatch;

public class Main {
    private static final URI BASE_URI = URI.create("http://0.0.0.0:8080/");

    public static void main(String[] args) throws InterruptedException {
        ResourceConfig config = new LobbyInstaller().install();
        HttpServer server = GrizzlyHttpServerFactory.createHttpServer(BASE_URI, config);
        CountDownLatch shutdown = new CountDownLatch(1);
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            server.shutdownNow();
            shutdown.countDown();
        }));
        System.out.println("API Lobby démarrée sur http://localhost:8080/");
        shutdown.await();
    }
}
