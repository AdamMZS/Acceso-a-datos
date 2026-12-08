package org.example.util;

import java.nio.file.Path;
import java.nio.file.Paths;

public class EnvConfig {

    public static Path getPathFromEnv(String envVarName) {
        String ruta = System.getenv(envVarName);
        if (ruta == null || ruta.isBlank()) {
            throw new IllegalStateException(
                    "La variable de entorno '" + envVarName + "' no está definida."
            );
        }
        return Paths.get(ruta);
    }
}
