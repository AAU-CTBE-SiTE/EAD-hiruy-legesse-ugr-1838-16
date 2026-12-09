package org.example.microservices.configserver;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.config.server.EnableConfigServer;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@SpringBootApplication
@EnableConfigServer
public class ConfigServerApplication {

    public static void main(String[] args) {
        configureLocalGitRepoIfUnset();
        SpringApplication.run(ConfigServerApplication.class, args);
    }

    static void configureLocalGitRepoIfUnset() {
        if (System.getProperty("spring.cloud.config.server.git.uri") != null
                || System.getenv("CONFIG_GIT_URI") != null) {
            return;
        }
        Path dir = Paths.get("").toAbsolutePath();
        while (dir != null) {
            if (Files.isDirectory(dir.resolve(".git")) && Files.isDirectory(dir.resolve("config-repo"))) {
                System.setProperty("spring.cloud.config.server.git.uri", dir.toUri().toString());
                return;
            }
            dir = dir.getParent();
        }
    }
}
