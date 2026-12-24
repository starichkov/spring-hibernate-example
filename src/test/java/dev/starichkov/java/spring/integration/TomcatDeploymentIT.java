package dev.starichkov.java.spring.integration;

import org.junit.jupiter.api.Test;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.Network;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.MountableFile;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Path;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Testcontainers
class TomcatDeploymentIT {

    private static final Network NETWORK = Network.newNetwork();
    private static final String CONTEXT_PATH = "/hibernate-examples-1.0.0-SNAPSHOT";

    @Container
    static final PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18.7-alpine3.25")
            .withDatabaseName("examples")
            .withUsername("postgres")
            .withPassword("postgres")
            .withNetwork(NETWORK)
            .withNetworkAliases("postgres")
            .withInitScript("db/init.sql");

    @Container
    static final GenericContainer<?> tomcat = new GenericContainer<>(
            System.getProperty("tomcat.image", "tomcat:11.0.27-jdk25-temurin"))
            .withNetwork(NETWORK)
            .dependsOn(postgres)
            .withEnv("JDBC_URL", "jdbc:postgresql://postgres:5432/examples?currentSchema=spring_hibernate")
            .withEnv("JDBC_SCHEMA", "spring_hibernate")
            .withEnv("JDBC_USERNAME", "postgres")
            .withEnv("JDBC_PASSWORD", "postgres")
            .withCopyFileToContainer(
                    MountableFile.forHostPath(Path.of(System.getProperty("project.build.directory"),
                            "hibernate-examples-1.0.0-SNAPSHOT.war")),
                    "/usr/local/tomcat/webapps/hibernate-examples-1.0.0-SNAPSHOT.war")
            .withExposedPorts(8080)
            .waitingFor(Wait.forHttp(CONTEXT_PATH + "/")
                    .forStatusCode(200)
                    .withStartupTimeout(Duration.ofMinutes(3)));

    @Test
    void deployedWarServesUsersPage() throws Exception {
        URI endpoint = URI.create("http://" + tomcat.getHost() + ":" + tomcat.getMappedPort(8080)
                + CONTEXT_PATH + "/");
        HttpResponse<String> response = HttpClient.newHttpClient().send(
                HttpRequest.newBuilder(endpoint).GET().build(),
                HttpResponse.BodyHandlers.ofString());

        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("Obi-Wan"));
        assertTrue(response.body().contains("Darth"));
        assertTrue(response.body().contains("Vader"));
    }
}