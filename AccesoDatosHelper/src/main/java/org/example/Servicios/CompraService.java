package org.example.Servicios;

import org.example.dto.ComprasCsvDto;
import org.example.models.Compra;
import org.example.models.Equipo;
import org.example.repositories.CompraRepository;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

public class CompraService {

    private final CompraRepository compraRepository;
    private final JsonGenerico<Compra> jsonService;
    private final CsvGenerico<ComprasCsvDto> csvService; // <-- Ahora usa el DTO plano

    public CompraService(
            CompraRepository compraRepository,
            JsonGenerico<Compra> jsonService,
            CsvGenerico<ComprasCsvDto> csvService) {
        this.compraRepository = compraRepository;
        this.jsonService = jsonService;
        this.csvService = csvService;
    }

    public void exportarBaseDeDatos(String envJsonPath, String envCsvPath) throws IOException {
        List<Compra> compras = compraRepository.findAll();

        // 1. JSON soporta objetos anidados, así que exporta Compra directamente
        jsonService.exportar(compras, envJsonPath);

        // 2. CSV necesita datos planos, transformamos Compra -> CompraCsvDto
        List<ComprasCsvDto> comprasPlanas = compras.stream()
                .map(c -> new ComprasCsvDto(
                        c.getId(),
                        c.getFecha(),
                        c.getResponsable(),
                        c.getCantidad(),
                        c.getEquipo() != null ? c.getEquipo().getId() : null,
                        c.getEquipo() != null ? c.getEquipo().getNombre() : null // Ajusta al getter de Equipo
                ))
                .toList();

        csvService.exportar(comprasPlanas, envCsvPath, ';');
    }
    public void cargarDatosDePrueba() {
        Equipo eq1 = new Equipo();
        eq1.setNombre("Portátil Dell XPS 15");

        Equipo eq2 = new Equipo();
        eq2.setNombre("Monitor LG UltraWide 34");

        Equipo eq3 = new Equipo();
        eq3.setNombre("Teclado Mecánico Keychron K2");

        Equipo eq4 = new Equipo();
        eq4.setNombre("Servidor Dell PowerEdge");

        List<Compra> comprasPrueba = List.of(
                crearCompra(LocalDate.of(2026, 1, 15), "Ana García", 3, eq1),
                crearCompra(LocalDate.of(2026, 2, 3), "Carlos Ruiz", 5, eq2),
                crearCompra(LocalDate.of(2026, 3, 20), "Lucía Méndez", 10, eq3),
                crearCompra(LocalDate.of(2026, 4, 11), "Javier López", 1, eq4),
                crearCompra(LocalDate.of(2026, 5, 8), "Marta Sánchez", 4, eq1),
                crearCompra(LocalDate.of(2026, 6, 19), "Pedro Gómez", 2, eq2),
                crearCompra(LocalDate.of(2026, 7, 25), "Elena Torres", 8, eq3),
                crearCompra(LocalDate.of(2026, 9, 2), "Sofía Navarro", 6, eq1)
        );

        compraRepository.saveAll(comprasPrueba);
    }
    private Compra crearCompra(LocalDate fecha, String responsable, int cantidad, Equipo equipo) {
        Compra c = new Compra();
        c.setFecha(fecha);
        c.setResponsable(responsable);
        c.setCantidad(cantidad);
        c.setEquipo(equipo);
        return c;
    }
}