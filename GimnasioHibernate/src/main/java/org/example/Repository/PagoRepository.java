package org.example.Repository;


import org.example.models.Pago;
import org.example.models.Socio;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.Optional;

public class PagoRepository implements Repository<Pago,Long>{
    private SessionFactory sessionFactory;
    @Override
    public Optional<Pago> findById(Long id) {
        return Optional.ofNullable(sessionFactory.getCurrentSession().find(Pago.class,id));
    }
    @Override
    public List<Pago>findAll(){
        return sessionFactory.getCurrentSession().createQuery("from Pago",Pago.class)
                .list();
    }
    public Pago save(Pago pago) {
        var session = sessionFactory.getCurrentSession();

        if (pago.getId() != null) {
            Pago existente = session.find(Pago.class, pago.getId());
            if (existente != null) {
                return existente;
            }
        }
        session.persist(pago);
        return pago;
    }

    @Override
    public void delete(Pago entity) {
        if (entity == null) {
            throw new IllegalArgumentException("entity is null");
        }
        if (entity.getId() == null) {
            throw new IllegalArgumentException("entity id is null");
        }
            var session = sessionFactory.getCurrentSession();
            Long id = entity.getId();
            Pago pago= session.find(Pago.class,id);
           if (pago != null) {
               session.remove(pago);
           }
        }

}
