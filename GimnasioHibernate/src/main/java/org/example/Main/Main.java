package org.example.Main;

import org.example.SessionFactoryProvider;
import org.example.models.Pago;
import org.example.models.Socio;
import org.example.Repository.PagoRepository;
import org.example.Repository.SocioRepository;
import org.example.Services.HibernateServices;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

import java.util.Date;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        SessionFactory sessionFactory = null;
        try {
            // 1. Inicializar SessionFactory desde hibernate.cfg.xml
            sessionFactory = new Configuration().configure().buildSessionFactory();

            // 2. Instanciar repositorios y servicio
            SocioRepository socioRepository = new SocioRepository();
            PagoRepository pagoRepository = new PagoRepository();
            HibernateServices hibernateServices = new HibernateServices(
                    sessionFactory,
                    pagoRepository,
                    socioRepository
            );

            // 3. Crear socio y lista de pagos iniciales
            Socio socio1 = new Socio();
            socio1.setNombre("Ana García");
            socio1.setPlan("Anual");
            socio1.setTelefono("600111222");

            Pago pago1 = new Pago();
            pago1.setFecha(new Date());
            pago1.setConcepto("Cuota enero");
            pago1.setImporte(new Double("45.00"));

            Pago pago2 = new Pago();
            pago2.setFecha(new Date());
            pago2.setConcepto("Matrícula");
            pago2.setImporte(new Double("20.00"));

            hibernateServices.guardarNuevoSocioConPago(socio1, List.of(pago1, pago2));
            System.out.println("Socio guardado con ID: " + socio1.getId());

            // 4. Consultar socio y sus pagos
            var datosSocio1 = hibernateServices.obtenerSociosYpagos(socio1.getId());
            if (datosSocio1 != null) {
                System.out.println("Socios encontrados: " + datosSocio1.socios().size());
                System.out.println("Pagos del socio: " + datosSocio1.pagos().size());
            }

            // 5. Buscar pagos por importe
            List<Pago> pagosDe45 = hibernateServices.obtenerPagoPorImporte(new Double("45.00"));
            System.out.println("Pagos de 45.00: " + pagosDe45.size());

            // 6. Crear segundo socio y moverle pago1
            Socio socio2 = new Socio();
            socio2.setNombre("Carlos López");
            socio2.setPlan("Mensual");
            socio2.setTelefono("600333444");

            hibernateServices.guardarNuevoSocioConPago(socio2, List.of());

            if (pago1.getId() != null && socio2.getId() != null) {
                boolean movido = hibernateServices.moverPago(pago1.getId(), socio2.getId());
                System.out.println("Pago movido a socio 2: " + movido);
            }

            // 7. Eliminar un pago por ID (descomenta si quieres probarlo)
            // if (pago2.getId() != null) {
            //     boolean borrado = hibernateServices.eliminarPago(pago2.getId());
            //     System.out.println("Pago eliminado: " + borrado);
            // }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            // 8. Cerrar SessionFactory al finalizar la aplicación
            if (sessionFactory != null && !sessionFactory.isClosed()) {
                sessionFactory.close();
            }
        }
    }
}