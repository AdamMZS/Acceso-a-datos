package org.example.Servicios;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.example.util.EnvConfig;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public class JsonGenerico<T> {

    private final Class<T> clazz;
    private final ObjectMapper mapper;

    public JsonGenerico(Class<T> clazz) {
        this.clazz = clazz;
        this.mapper = new ObjectMapper();
        // Soporte para LocalDate / LocalDateTime
        this.mapper.registerModule(new JavaTimeModule());
        this.mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        this.mapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    public void exportar(List<T> datos, String envVarRuta) throws IOException {
        Path path = EnvConfig.getPathFromEnv(envVarRuta);
        File archivo = path.toFile();
        if (archivo.getParentFile() != null) {
            archivo.getParentFile().mkdirs();
        }
        mapper.writeValue(archivo, datos);
    }

    public List<T> importar(String envVarRuta) throws IOException {
        Path path = EnvConfig.getPathFromEnv(envVarRuta);
        JavaType listType = mapper.getTypeFactory()
                .constructCollectionType(List.class, clazz);
        return mapper.readValue(path.toFile(), listType);
    }
}