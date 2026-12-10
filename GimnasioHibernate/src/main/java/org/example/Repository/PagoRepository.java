package org.example.Repository;


import org.example.models.Pago;

import java.util.List;
import java.util.Optional;

public class PagoRepository implements Repository<Pago,Long>{

    @Override
    public Optional<Pago> findById(Long id) {
        return Optional.ofNullable(sessionFactory.getCurrentSession().find(Pago.class,id));
    }
    @Override
    public List<Pago>findAll(){
        return sessionFactory.getCurrentSession().createQuery("from Socio",Pago.class)
                .list();
    }
    public Pago save(Pago pago){
        var session=sessionFactory.getCurrentSession();
        Pago existente=null;
        if(pago.getId()!=null){
            existente=session.find(Pago.class,pago.getId());
        }
        if (existente==null && pago.getNombre()!=null){
            existente=session.createQuery("from Pago where nombre = : nombre",Pago.class)
                    .setParameter("nombre",pago.getNombre())
                    .uniqueResultOptional()
                    .orElse(null);
        }
        if (existente!=null){
            return existente;
        }
        session.persist(pago);
        return pago;
    }

    @Override
    public void delete(Pago entity) {

    }
}
