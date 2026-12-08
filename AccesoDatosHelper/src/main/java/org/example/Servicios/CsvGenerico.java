package org.example.Servicios;

import com.fasterxml.jackson.databind.MappingIterator;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.dataformat.csv.CsvMapper;
import com.fasterxml.jackson.dataformat.csv.CsvSchema;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.example.util.EnvConfig;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public class CsvGenerico<T> {

    private final Class<T> clazz;
    private final CsvMapper csvMapper;

    public CsvGenerico(Class<T> clazz) {
        this.clazz = clazz;
        this.csvMapper = new CsvMapper();
        this.csvMapper.registerModule(new JavaTimeModule());
        this.csvMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    public void exportar(List<T> datos, String envVarRuta, char separador) throws IOException {
        Path path = EnvConfig.getPathFromEnv(envVarRuta);
        //Environment variables or .env files
        //RUTA_COMPRAS_JSON=exports/compras.json;RUTA_COMPRAS_CSV=exports/compras.csv
        File archivo = path.toFile();
        if (archivo.getParentFile() != null) {
            archivo.getParentFile().mkdirs();
        }

        CsvSchema schema = csvMapper.schemaFor(clazz)
                .withHeader()
                .withColumnSeparator(separador);

        csvMapper.writer(schema).writeValue(archivo, datos);
    }

    public List<T> importar(String envVarRuta, char separador) throws IOException {
        Path path = EnvConfig.getPathFromEnv(envVarRuta);

        CsvSchema schema = CsvSchema.emptySchema()
                .withHeader()
                .withColumnSeparator(separador);

        try (MappingIterator<T> it = csvMapper.readerFor(clazz)
                .with(schema)
                .readValues(path.toFile())) {
            return it.readAll();
        }
    }
}
