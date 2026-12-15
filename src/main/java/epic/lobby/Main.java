package epic.lobby;

import epic.lobby.infrastructure.DemoData;
import epic.lobby.infrastructure.InMemoryStorage;
import epic.lobby.installer.LobbyInstaller;
import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;
import org.glassfish.jersey.server.ResourceConfig;

import java.net.URI;

public final class Main {
    private static final URI ADRESSE = URI.create("http://localhost:8080/");

    private Main() {}

    public static void main(String[] args) throws InterruptedException {
        ResourceConfig config = new LobbyInstaller(DemoData.seed(InMemoryStorage.empty())).install(new ResourceConfig());
        HttpServer serveur = GrizzlyHttpServerFactory.createHttpServer(ADRESSE, config);
        Runtime.getRuntime().addShutdownHook(new Thread(serveur::shutdownNow));
        System.out.println("API démarrée sur " + ADRESSE + " (Ctrl+C pour arrêter)");
        Thread.currentThread().join();
    }
}
