package org.example.io;


import java.io.IOException;
import java.util.List;

public interface DataExporter<T> {
    void exportToEnv(List<T> data, String envVarName) throws IOException;
}
