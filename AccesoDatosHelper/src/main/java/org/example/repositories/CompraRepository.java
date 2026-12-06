package org.example.repositories;

import org.example.models.Compra;
import org.example.models.SessionFactoryProvider;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.util.List;

public class CompraRepository {

    private final SessionFactory sessionFactory;

    public CompraRepository(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public List<Compra> findAll() {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery("FROM Compra", Compra.class).list();
        }
    }
    public void saveAll(List<Compra> compras) {
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();
            for (int i = 0; i < compras.size(); i++) {
                // persist() guarda la Compra y también el Equipo nuevo gracias a CascadeType.PERSIST
                session.persist(compras.get(i));
                if (i > 0 && i % 50 == 0) {
                    session.flush();
                    session.clear();
                }
            }
            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw new RuntimeException("Error al insertar el lote de compras", e);
        }
    }
}