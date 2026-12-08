package org.example.Servicios;

import org.example.dto.ComprasCsvDto;
import org.example.io.DataExporter;
import org.example.io.DataImporter;
import org.example.models.Compra;
import org.example.models.Equipo;
import org.example.repositories.GenericoRepository;

import java.io.IOException;
import java.util.List;

public class CompraTransferService {

    private final GenericoRepository<Compra, Long> compraRepo;
    private final GenericoRepository<Equipo, Long> equipoRepo;
    private final DataExporter<Compra> jsonExporter;
    private final DataImporter<Compra> jsonImporter;
    private final DataExporter<ComprasCsvDto> csvExporter;
    private final DataImporter<ComprasCsvDto> csvImporter;

    public CompraTransferService(
            GenericoRepository<Compra, Long> compraRepo,
            GenericoRepository<Equipo, Long> equipoRepo,
            DataExporter<Compra> jsonExporter,
            DataImporter<Compra> jsonImporter,
            DataExporter<ComprasCsvDto> csvExporter,
            DataImporter<ComprasCsvDto> csvImporter) {
        this.compraRepo = compraRepo;
        this.equipoRepo = equipoRepo;
        this.jsonExporter = jsonExporter;
        this.jsonImporter = jsonImporter;
        this.csvExporter = csvExporter;
        this.csvImporter = csvImporter;
    }

    public void exportarAJson(String envVar) throws IOException {
        List<Compra> compras = compraRepo.findAll();
        jsonExporter.exportToEnv(compras, envVar);
    }

    public void exportarACsv(String envVar) throws IOException {
        List<ComprasCsvDto> dtos = compraRepo.findAll().stream()
                .map(this::toCsvDto)
                .toList();
        csvExporter.exportToEnv(dtos, envVar);
    }

    public void importarDesdeJson(String envVar) throws IOException {
        List<Compra> compras = jsonImporter.importFromEnv(envVar);
        compras.forEach(c -> {
            c.setId(null);
            c.setEquipo(resolverEquipo(c.getEquipo()));
        });
        compraRepo.saveAll(compras);
    }

    public void importarDesdeCsv(String envVar) throws IOException {
        List<Compra> compras = csvImporter.importFromEnv(envVar).stream()
                .map(this::fromCsvDto)
                .toList();
        compraRepo.saveAll(compras);
    }

    private Equipo resolverEquipo(Equipo candidato) {
        if (candidato == null) {
            throw new IllegalArgumentException("La compra debe tener un equipo asociado.");
        }
        if (candidato.getId() != null) {
            return equipoRepo.findById(candidato.getId())
                    .orElseGet(() -> {
                        candidato.setId(null);
                        return candidato;
                    });
        }
        return candidato;
    }

    private ComprasCsvDto toCsvDto(Compra c) {
        return new ComprasCsvDto(
                c.getId(),
                c.getFecha(),
                c.getResponsable(),
                c.getCantidad(),
                c.getEquipo().getId(),
                c.getEquipo().getNombre() // Ajusta al atributo real de tu clase Equipo
        );
    }

    private Compra fromCsvDto(ComprasCsvDto dto) {
        Compra c = new Compra();
        c.setFecha(dto.getFecha());
        c.setResponsable(dto.getResponsable());
        c.setCantidad(dto.getCantidad());

        Equipo eq = new Equipo();
        eq.setId(dto.getEquipoId());
        eq.setNombre(dto.getEquipoNombre());
        c.setEquipo(resolverEquipo(eq));
        return c;
    }
}
