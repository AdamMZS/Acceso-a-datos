package org.example.Servicios;

import org.example.dto.ComprasCsvDto;
import org.example.dto.EquipoCsvDto;
import org.example.io.DataExporter;
import org.example.io.DataImporter;
import org.example.models.Compra;
import org.example.models.Equipo;
import org.example.repositories.GenericoRepository;

import java.io.IOException;
import java.util.List;

public class TransferV2 {
    private final GenericoRepository<Compra, Long> compraRepo;
    private final GenericoRepository<Equipo, Long> equipoRepo;
    private final DataExporter<Compra> jsonExporter;
    private final DataImporter<Compra> jsonImporter;
    private final DataExporter<ComprasCsvDto> csvExporter;
    private final DataImporter<ComprasCsvDto> csvImporter;
    private final DataImporter<EquipoCsvDto> csvEquipoImporter;
    private final DataExporter<EquipoCsvDto> csvEquipoExporter;
    private final DataImporter<Equipo> JsonEquipoImporter;
    private final DataExporter<Equipo>JsonEquipoExporter;
    public TransferV2(
            GenericoRepository <Compra, Long> compraRepo,
            GenericoRepository <Equipo, Long> equipoRepo,
            DataExporter <Compra> jsonExporter,
            DataImporter <Compra> jsonImporter,
            DataExporter <ComprasCsvDto> csvExporter,
            DataImporter <ComprasCsvDto> csvImporter,
            DataImporter <EquipoCsvDto> csvEquipoImporter,
            DataExporter <EquipoCsvDto> csvEquipoExporter,
            DataImporter<Equipo>JsonEquipoImporter,
            DataExporter<Equipo>JsonEquipoExporter
            ){
        this.compraRepo=compraRepo;
        this.equipoRepo=equipoRepo;
        this.jsonExporter=jsonExporter;
        this.jsonImporter=jsonImporter;
        this.csvImporter=csvImporter;
        this.csvExporter=csvExporter;
        this.csvEquipoImporter=csvEquipoImporter;
        this.csvEquipoExporter=csvEquipoExporter;
        this.JsonEquipoImporter =JsonEquipoImporter;
        this.JsonEquipoExporter=JsonEquipoExporter;
    }
    public void exportarJson(String enviar)throws IOException {
        List<Compra> compras = compraRepo.findAll();
        jsonExporter.exportToEnv(compras, enviar);
    }
    public void importarJson(String enviar)throws IOException {
        List<Compra> compras = jsonImporter.importFromEnv(enviar);
        compras.forEach(c -> {
            c.setId(null);
            c.setEquipo(resolverEquipo(c.getEquipo()));
        });
       compraRepo.saveAll(compras);
    }
    public void exportarCsv(String enviar)throws IOException {
        List<ComprasCsvDto> compras = compraRepo.findAll().stream().map(this::toCsvDto).toList();
        csvExporter.exportToEnv(compras,enviar);
    }
    public void importarCsv(String enviar)throws IOException {
        List<Compra>compras=csvImporter.importFromEnv(enviar).stream().
                map(this::fromCsvDto).
                toList();
        compras.forEach(c -> {c.setId(null);});
        compraRepo.saveAll(compras);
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

    public Equipo resolverEquipo(Equipo eq) {
        if (eq == null || eq.getId() == null) {
            throw new IllegalArgumentException("El equipo y su id no pueden ser nulos");
        }
        var encontrado = equipoRepo.findById(eq.getId());
        return encontrado.orElse(eq);
    }
    private Compra fromCsvDto(ComprasCsvDto Dto) {
       Compra compra = new Compra();
       compra.setId(Dto.getId());
       compra.setFecha(Dto.getFecha());
       compra.setResponsable(Dto.getResponsable());
       compra.setCantidad(Dto.getCantidad());

       Equipo equipo = new Equipo();
       equipo.setId(Dto.getEquipoId());
       equipo.setNombre(Dto.getEquipoNombre());
       compra.setEquipo(resolverEquipo(equipo));
       return compra;
    }
    private Equipo fromEquipoCsvDto(EquipoCsvDto Dto) {
        Equipo equipo = new Equipo();
        equipo.setId(Dto.getId());
        equipo.setNombre(Dto.getNombre());
        equipo.setCategoria(Dto.getCategoria());
        equipo.setDisponible(Dto.getDisponible());
        return equipo;
    }
    public void importarEquipoCsv(String enviar)throws IOException {
        List<Equipo> equipos = csvEquipoImporter.importFromEnv(enviar).stream().
                map(this::fromEquipoCsvDto).
                toList();
        equipos.forEach(c -> {c.setId(null);});
        equipoRepo.saveAll(equipos);
    }
    public void exportarEquipoCsv(String enviar)throws IOException {
        List<EquipoCsvDto>dto=equipoRepo.findAll().stream()
                .map(this::equipoCsvDto)
                .toList();
        csvEquipoExporter.exportToEnv(dto,enviar);
    }
    private EquipoCsvDto equipoCsvDto(Equipo eq) {
        return new EquipoCsvDto(
                eq.getId(),
                eq.getNombre(),
                eq.getCategoria(),
                eq.getDisponible()
        );
    }
    public void ExportarEquipoJson(String enviar)throws IOException {
        List<Equipo> equipos=equipoRepo.findAll();
        JsonEquipoExporter.exportToEnv(equipos,enviar);
    }
    public void ImportarEquipoJson(String enviar)throws IOException {
        List<Equipo> equipos=JsonEquipoImporter.importFromEnv(enviar);
        equipos.forEach(c -> {c.setId(null);});
        equipoRepo.saveAll(equipos);
    }

}
