package epic.hero;

import epic.hero.infrastructure.DemoData;
import epic.hero.infrastructure.InMemoryStorage;
import epic.hero.installer.HeroInstaller;
import java.net.URI;
import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;
import org.glassfish.jersey.server.ResourceConfig;

public final class Main {
    private static final URI ADDRESS = URI.create("http://localhost:8080/");

    private Main() {}

    public static void main(String[] args) throws InterruptedException {
        ResourceConfig config = new HeroInstaller(DemoData.seed(InMemoryStorage.empty())).install(new ResourceConfig());
        HttpServer server = GrizzlyHttpServerFactory.createHttpServer(ADDRESS, config);
        Runtime.getRuntime().addShutdownHook(new Thread(server::shutdownNow));
        System.out.println("API démarrée sur " + ADDRESS + " (Ctrl+C pour arrêter)");
        Thread.currentThread().join();
    }
}
