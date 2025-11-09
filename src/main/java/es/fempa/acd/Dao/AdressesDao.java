package es.fempa.acd.Dao;

import java.util.List;

import es.fempa.acd.entities.Addresses;
import es.fempa.acd.entities.Customers;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

public class  AdressesDao {
    
    private final EntityManager entityManager;
    
    public AdressesDao(EntityManager entityManager) {
        this.entityManager = entityManager;
    }
    
    // Create
    public void create(Addresses address) {
        entityManager.getTransaction().begin();
        try {
            entityManager.persist(address);
            entityManager.getTransaction().commit();
        } catch (Exception e) {
            entityManager.getTransaction().rollback();
            throw e;
        }
    }
    
    // Read by ID
    public Addresses findById(Integer id) {
        return entityManager.find(Addresses.class, id);
    }
    
    // Read all
    public List<Addresses> findAll() {
        TypedQuery<Addresses> query = entityManager.createQuery(
            "SELECT a FROM Addresses a", Addresses.class);
        return query.getResultList();
    }
    
    // Find by customer
    public List<Addresses> findByCustomer(Customers customer) {
        TypedQuery<Addresses> query = entityManager.createQuery(
            "SELECT a FROM Addresses a WHERE a.customer = :customer", Addresses.class);
        query.setParameter("customer", customer);
        return query.getResultList();
    }
    
    // Find by customer ID
    public List<Addresses> findByCustomerId(Integer customerId) {
        TypedQuery<Addresses> query = entityManager.createQuery(
            "SELECT a FROM Addresses a WHERE a.customer.customerId = :customerId", Addresses.class);
        query.setParameter("customerId", customerId);
        return query.getResultList();
    }
    
    // Find default address for customer
    public Addresses findDefaultByCustomerId(Integer customerId) {
        TypedQuery<Addresses> query = entityManager.createQuery(
            "SELECT a FROM Addresses a WHERE a.customer.customerId = :customerId AND a.isDefault = true", 
            Addresses.class);
        query.setParameter("customerId", customerId);
        List<Addresses> results = query.getResultList();
        return results.isEmpty() ? null : results.get(0);
    }
    
    // Update
    public void update(Addresses address) {
        entityManager.getTransaction().begin();
        try {
            entityManager.merge(address);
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
            Addresses address = entityManager.find(Addresses.class, id);
            if (address != null) {
                entityManager.remove(address);
            }
            entityManager.getTransaction().commit();
        } catch (Exception e) {
            entityManager.getTransaction().rollback();
            throw e;
        }
    }
    
    // Delete entity
    public void delete(Addresses address) {
        entityManager.getTransaction().begin();
        try {
            if (entityManager.contains(address)) {
                entityManager.remove(address);
            } else {
                entityManager.remove(entityManager.merge(address));
            }
            entityManager.getTransaction().commit();
        } catch (Exception e) {
            entityManager.getTransaction().rollback();
            throw e;
        }
    }
}
