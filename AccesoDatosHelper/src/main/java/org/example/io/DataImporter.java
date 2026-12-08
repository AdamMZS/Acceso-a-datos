package org.example.io;

import java.io.IOException;
import java.util.List;

public interface DataImporter<T> {
    List<T> importFromEnv(String envVarName) throws IOException;
}