package org.example.Services;

import org.example.Repository.PagoRepository;
import org.example.Repository.SocioRepository;
import org.example.Repository.SociosYpagos;
import org.example.SessionFactoryProvider;
import org.example.models.Pago;
import org.example.models.Socio;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.util.List;

public class HibernateServices {
    private final SessionFactory sessionFactory;
    private final PagoRepository pagoRepository;
    private final SocioRepository socioRepository;
    public HibernateServices(SessionFactory sessionFactory,
                             PagoRepository pagoRepository, SocioRepository socioRepository)
    {
        this.sessionFactory = sessionFactory;
        this.pagoRepository = pagoRepository;
        this.socioRepository = socioRepository;
    }

    //Historia de usuario 1
    public void guardarNuevoSocioConPago(Socio socio, List<Pago> pagos){
    var session = sessionFactory.getCurrentSession();
        Transaction transaction=null;
        try {
            transaction=session.beginTransaction();
            Socio guardarSocio=socioRepository.save(socio);
            if (pagos!=null){
                for (Pago pago:pagos){
                    //pongo el id en int para que pueda aceptarlo
                    pago.setSocioId(guardarSocio.getId().intValue());
                    pagoRepository.save(pago);
                }
                transaction.commit();
            }
        }catch (Exception e){
            transaction.rollback();
        }
    }
    //se crea clase record para que el metodo pueda devolver dos listas
    public SociosYpagos obtenerSociosYpagos(Long id) {
        var session = sessionFactory.getCurrentSession();
        Transaction transaction = null;
        try {
            transaction = session.beginTransaction();
            List<Socio> socios = session.createQuery("from Socio where id = :id", Socio.class)
                    .setParameter("id", id)
                    .getResultList();
            //se uso getresult list, por si pasa algo que devuelva lista vacia.
            List<Pago> pagos = session.createQuery("from Pago where socioId = :socioId", Pago.class)
                    .setParameter("socioId", id)
                    .getResultList();
            transaction.commit();
            return new SociosYpagos(socios, pagos);
        } catch (Exception e) {
            e.printStackTrace();
            transaction.rollback();
            return null;
        }

    }
    public List<Pago> obtenerPagoPorImporte(Double importe){
        var session = sessionFactory.getCurrentSession();
        Transaction transaction = null;
        try{
            transaction=session.beginTransaction();
            List<Pago> pagos=session.createQuery("from Pago where importe = :importe",Pago.class)
                    .setParameter("importe",importe)
                    .getResultList();
            transaction.commit();
            return pagos;
        }catch (Exception e){
            e.printStackTrace();
            transaction.rollback();
            return List.of();
        }
    }
    public boolean eliminarPago(Long id){
        var session = sessionFactory.getCurrentSession();
        Transaction transaction = null;
        try{
            transaction=session.beginTransaction();
            int filaBorrada=session.createMutationQuery("delete from Pago where id = :id")
                    .setParameter("id",id)
                    .executeUpdate();
            transaction.commit();
            //se hace el metodo en boolean para que devuelva al menos algo cuando se comitee, es decir cuando se realice el borrado
            return  filaBorrada>0;
        }catch (Exception e){
            e.printStackTrace();
            transaction.rollback();
            return false;
        }
    }
    public boolean moverPago(Long pagoId, Long socioDestinoId) {
        var session = sessionFactory.getCurrentSession();
        Transaction transaction = null;
        try {
            transaction = session.beginTransaction();

            // 1. Buscar el pago y el socio de destino
            Pago pago = session.find(Pago.class, pagoId);
            Socio socioDestino = session.find(Socio.class, socioDestinoId);

            // 2. Verificar que ambos existan antes de modificar nada
            if (pago == null || socioDestino == null) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                return false;
            }

            // 3. Reasignar el pago al nuevo socio
            // (Usa socioDestino.getId().intValue() si socioId en Pago sigue siendo int)
            pago.setSocioId(socioDestino.getId().intValue());

            // 4. Confirmar (Hibernate detecta el cambio automáticamente y lanza el UPDATE)
            transaction.commit();
            return true;
        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }
            e.printStackTrace();
            return false;
        }
    }
}
