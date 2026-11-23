package epic;

import epic.infrastructure.DesAleatoires;
import epic.infrastructure.DonneesDemo;
import epic.infrastructure.Stockage;
import epic.installer.EpicInstaller;
import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;
import org.glassfish.jersey.server.ResourceConfig;

import java.net.URI;
import java.time.Clock;

public final class Main {
    private static final URI ADRESSE = URI.create("http://localhost:8080/api/");

    private Main() {}

    public static void main(String[] args) throws InterruptedException {
        Stockage stockage = DonneesDemo.peupler(Stockage.enMemoire(Clock.systemUTC()));
        ResourceConfig config = new EpicInstaller(stockage, new DesAleatoires()).installer(new ResourceConfig());
        HttpServer serveur = GrizzlyHttpServerFactory.createHttpServer(ADRESSE, config);
        Runtime.getRuntime().addShutdownHook(new Thread(serveur::shutdownNow));
        System.out.println("API démarrée sur " + ADRESSE + " (Ctrl+C pour arrêter)");
        Thread.currentThread().join();
    }
}
