package com.splitbite.backend.config;

import java.nio.file.Files;
import java.nio.file.Path;

public final class PathResolveUtil {
    private PathResolveUtil() {
    }

    public static Path resolveFrontendDist(String configuredPath) {
        Path configured = Path.of(configuredPath);
        if (configured.isAbsolute()) {
            return configured.normalize();
        }

        Path userDir = Path.of(System.getProperty("user.dir")).toAbsolutePath().normalize();
        Path fromUserDir = userDir.resolve(configured).normalize();
        if (Files.exists(fromUserDir)) {
            return fromUserDir;
        }

        Path fromParent = userDir.getParent() == null ? fromUserDir : userDir.getParent().resolve(configured).normalize();
        if (Files.exists(fromParent)) {
            return fromParent;
        }

        Path fromBackendSibling = userDir.resolveSibling(configured).normalize();
        if (Files.exists(fromBackendSibling)) {
            return fromBackendSibling;
        }

        return fromUserDir;
    }
}
