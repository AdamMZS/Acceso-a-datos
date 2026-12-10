package org.example.Repository;

import org.example.models.Socio;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.Optional;

public class SocioRepository implements Repository<Socio,Long>{
private SessionFactory sessionFactory;

@Override
public Optional<Socio> findById(Long id){
    return Optional.ofNullable(sessionFactory.getCurrentSession().find(Socio.class,id));
}
@Override
public List<Socio>findAll(){
    return sessionFactory.getCurrentSession().createQuery("from Socio",Socio.class)
            .list();
}
public Socio save(Socio socio){
var session=sessionFactory.getCurrentSession();
Socio existente=null;
if(socio.getId()!=null){
existente=session.find(Socio.class,socio.getId());
}
if (existente==null && socio.getNombre()!=null){
existente=session.createQuery("from Socio where nombre = : nombre",Socio.class)
        .setParameter("nombre",socio.getNombre())
        .uniqueResultOptional()
        .orElse(null);
}
if (existente!=null){
    return existente;
}
session.persist(socio);
return socio;
}

    @Override
    public void delete(Socio entity) {
    if (entity.getId()==null){
        throw new NullPointerException("id es null");
    }
    var session=sessionFactory.getCurrentSession();
    var trasaction=session.beginTransaction();
    try{
        Long id=entity.getId();
        Socio socio=session.find(Socio.class,id);
        if (socio!=null){
            session.remove(socio);
        }
        trasaction.commit();
    }catch (Exception e){
        trasaction.rollback();
    }
    }

}
