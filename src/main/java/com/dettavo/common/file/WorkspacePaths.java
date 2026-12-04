package com.dettavo.common.file;

import com.dettavo.config.ApplicationProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

/** Creates the workspace folders and resolves every path inside the workspace. */
@Slf4j
@Component
public class WorkspacePaths {

    private static final String PROJECTS = "projects";
    private static final String MODELS = "models";
    private static final String LOGS = "logs";

    private final Path root;

    public WorkspacePaths(ApplicationProperties properties) {
        this.root = properties.workspaceDir().toAbsolutePath().normalize();
        try {
            Files.createDirectories(root.resolve(PROJECTS));
            Files.createDirectories(root.resolve(MODELS));
            Files.createDirectories(root.resolve(LOGS));
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot create the workspace at " + root, e);
        }
        log.info("Workspace ready at {}", root);
    }

    public Path root() {
        return root;
    }

    public Path projectsDirectory() {
        return root.resolve(PROJECTS);
    }

    public Path modelsDirectory() {
        return root.resolve(MODELS);
    }

    public Path logsDirectory() {
        return root.resolve(LOGS);
    }

    public Path projectDirectory(UUID projectId) {
        return requireInsideWorkspace(projectsDirectory().resolve(projectId.toString()));
    }

    public Path resolveInside(Path base, String... parts) {
        Path path = base;
        for (String part : parts) {
            path = path.resolve(part);
        }
        return requireInsideWorkspace(path);
    }

    public Path requireInsideWorkspace(Path path) {
        Path normalized = path.toAbsolutePath().normalize();
        if (!normalized.startsWith(root)) {
            throw new IllegalArgumentException("Path is outside the workspace: " + path);
        }
        return normalized;
    }
}
