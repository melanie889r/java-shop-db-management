package es.fempa.acd.Dao;

import java.util.List;

import es.fempa.acd.entities.Customers;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

public class CustomersDao {
    
    private final EntityManager entityManager;
    
    public CustomersDao(EntityManager entityManager) {
        this.entityManager = entityManager;
    }
    
    // Create
    public void create(Customers customer) {
        entityManager.getTransaction().begin();
        try {
            entityManager.persist(customer);
            entityManager.getTransaction().commit();
        } catch (Exception e) {
            entityManager.getTransaction().rollback();
            throw e;
        }
    }
    
    // Read by ID
    public Customers findById(Integer id) {
        return entityManager.find(Customers.class, id);
    }
    
    // Read all
    public List<Customers> findAll() {
        TypedQuery<Customers> query = entityManager.createQuery(
            "SELECT c FROM Customers c", Customers.class);
        return query.getResultList();
    }

    // Find by email
    public Customers findByEmail(String email) {
        TypedQuery<Customers> query = entityManager.createQuery(
            "SELECT c FROM Customers c WHERE c.email = :email", Customers.class);
        query.setParameter("email", email);
        List<Customers> results = query.getResultList();
        return results.isEmpty() ? null : results.get(0);
    }
    
    // Update
    public void update(Customers customer) {
        entityManager.getTransaction().begin();
        try {
            entityManager.merge(customer);
            entityManager.getTransaction().commit();
        } catch (Exception e) {
            entityManager.getTransaction().rollback();
            throw e;
        }
    }
    
    // Delete
    public void delete(Integer id) {
        entityManager.getTransaction().begin();
        try {
            Customers customer = entityManager.find(Customers.class, id);
            if (customer != null) {
                entityManager.remove(customer);
            }
            entityManager.getTransaction().commit();
        } catch (Exception e) {
            entityManager.getTransaction().rollback();
            throw e;
        }
    }
    
    // Delete entity
    public void delete(Customers customer) {
        entityManager.getTransaction().begin();
        try {
            if (entityManager.contains(customer)) {
                entityManager.remove(customer);
            } else {
                entityManager.remove(entityManager.merge(customer));
            }
            entityManager.getTransaction().commit();
        } catch (Exception e) {
            entityManager.getTransaction().rollback();
            throw e;
        }
    }
}
