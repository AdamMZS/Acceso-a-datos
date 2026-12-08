package org.example.main;

import org.example.Servicios.CompraService;
import org.example.Servicios.CsvGenerico;
import org.example.Servicios.EquipoService;
import org.example.Servicios.JsonGenerico;
import org.example.dao.jdbc.EquipoJdbcDao;
import org.example.dto.ComprasCsvDto;
import org.example.models.Compra;
import org.example.models.Equipo;
import org.example.models.SessionFactoryProvider;
import org.example.repositories.CompraRepository;
import org.example.repositories.EquipoRepository;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class Main {
    private static final String URL = "jdbc:mysql://localhost:3307/ad?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String USER = "user";
    private static final String PASSWORD = "pwd";
    private static final String ENV_JSON_PATH = "RUTA_COMPRAS_JSON";
    private static final String ENV_CSV_PATH = "RUTA_COMPRAS_CSV";
    static void main() {
        EquipoRepository repo = new EquipoRepository(
                SessionFactoryProvider.getSessionFactory()
        );
        EquipoService service = new EquipoService(
                SessionFactoryProvider.getSessionFactory(),
                repo
        );
        System.out.println(service.disponibleCategoria("Portátil"));
        System.out.println(service.buscadorPorTexto("ASUS"));
        SessionFactory sessionFactory = SessionFactoryProvider.getSessionFactory();
        try {
            // 1. Ensamblar capas (Inyección por constructor)
            CompraRepository compraRepository = new CompraRepository(sessionFactory);
            JsonGenerico<Compra> jsonService = new JsonGenerico<>(Compra.class);
            CsvGenerico<ComprasCsvDto> csvService = new CsvGenerico<>(ComprasCsvDto.class);
            CompraService compraService = new CompraService(compraRepository, jsonService, csvService);
            // 1. Insertar las compras de prueba en MySQL mediante Hibernate
            compraService.cargarDatosDePrueba();
            System.out.println("Compras insertadas en la base de datos.");

// 2. Exportar toda la tabla a JSON y CSV
            compraService.exportarBaseDeDatos(ENV_JSON_PATH, ENV_CSV_PATH);
            System.out.println("Exportación a JSON y CSV completada.");
            // 2. Ejecutar caso de uso
            compraService.exportarBaseDeDatos(ENV_JSON_PATH, ENV_CSV_PATH);
            System.out.println("Base de datos exportada correctamente a JSON y CSV.");

        } catch (Exception e) {
            System.err.println("Error al exportar la base de datos: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (sessionFactory != null && !sessionFactory.isClosed()) {
                sessionFactory.close();
            }
        }

        try (Connection connection = DriverManager.getConnection(URL, USER, PASSWORD)) {

            // 1. Instanciar el DAO pasándole la conexión
            EquipoJdbcDao equipoDao = new EquipoJdbcDao(connection);

            // 2. Guardar un equipo nuevo (save devuelve el equipo con su ID generado)
            Equipo nuevoEquipo = new Equipo();
            nuevoEquipo.setNombre("Monitor Dell 27");
            equipoDao.save(nuevoEquipo);
            System.out.println("Equipo guardado con ID: " + nuevoEquipo.getId());

            // 3. Buscar por ID
            Optional<Equipo> encontrado = equipoDao.findById(nuevoEquipo.getId());
            encontrado.ifPresent(eq -> System.out.println("Encontrado: " + eq.getNombre()));

            // 4. Listar todos los equipos
            List<Equipo> todos = equipoDao.findAll();
            System.out.println("Total equipos en BD: " + todos.size());

            // 5. Eliminar un equipo
            equipoDao.delete(nuevoEquipo);
            System.out.println("Equipo eliminado correctamente.");

        } catch (SQLException e) {
            System.err.println("Error de conexión o SQL: " + e.getMessage());
            e.printStackTrace();
        }


    }
}