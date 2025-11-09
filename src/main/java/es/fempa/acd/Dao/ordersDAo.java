package es.fempa.acd.Dao;

import java.util.List;

import es.fempa.acd.entities.Orders;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

public class ordersDAo {
    
    private final EntityManager entityManager;
    
    public ordersDAo(EntityManager entityManager) {
        this.entityManager = entityManager;
    }
    
    // Create
    public void create(Orders order) {
        entityManager.getTransaction().begin();
        try {
            entityManager.persist(order);
            entityManager.getTransaction().commit();
        } catch (Exception e) {
            entityManager.getTransaction().rollback();
            throw e;
        }
    }
    
    // Read by ID
    public Orders findById(Integer id) {
        return entityManager.find(Orders.class, id);
    }
    
    // Read all
    public List<Orders> findAll() {
        TypedQuery<Orders> query = entityManager.createQuery(
            "SELECT o FROM Orders o ORDER BY o.orderDate DESC", Orders.class);
        return query.getResultList();
    }
    
    // Find by customer ID
    public List<Orders> findByCustomerId(Integer customerId) {
        TypedQuery<Orders> query = entityManager.createQuery(
            "SELECT o FROM Orders o WHERE o.customerId = :customerId ORDER BY o.orderDate DESC", 
            Orders.class);
        query.setParameter("customerId", customerId);
        return query.getResultList();
    }
    
    // Find by status
    public List<Orders> findByStatus(String status) {
        TypedQuery<Orders> query = entityManager.createQuery(
            "SELECT o FROM Orders o WHERE o.status = :status ORDER BY o.orderDate DESC", 
            Orders.class);
        query.setParameter("status", status);
        return query.getResultList();
    }
    
    // Find by employee ID
    public List<Orders> findByEmployeeId(Integer employeeId) {
        TypedQuery<Orders> query = entityManager.createQuery(
            "SELECT o FROM Orders o WHERE o.employeeId = :employeeId ORDER BY o.orderDate DESC", 
            Orders.class);
        query.setParameter("employeeId", employeeId);
        return query.getResultList();
    }
    
    // Update
    public void update(Orders order) {
        entityManager.getTransaction().begin();
        try {
            entityManager.merge(order);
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
            Orders order = entityManager.find(Orders.class, id);
            if (order != null) {
                entityManager.remove(order);
            }
            entityManager.getTransaction().commit();
        } catch (Exception e) {
            entityManager.getTransaction().rollback();
            throw e;
        }
    }
    
    // Delete entity
    public void delete(Orders order) {
        entityManager.getTransaction().begin();
        try {
            if (entityManager.contains(order)) {
                entityManager.remove(order);
            } else {
                entityManager.remove(entityManager.merge(order));
            }
            entityManager.getTransaction().commit();
        } catch (Exception e) {
            entityManager.getTransaction().rollback();
            throw e;
        }
    }
    
    // Get total orders count
    public Long getTotalOrdersCount() {
        TypedQuery<Long> query = entityManager.createQuery(
            "SELECT COUNT(o) FROM Orders o", Long.class);
        return query.getSingleResult();
    }
    
    // Get orders by date range
    public List<Orders> findByDateRange(java.util.Date startDate, java.util.Date endDate) {
        TypedQuery<Orders> query = entityManager.createQuery(
            "SELECT o FROM Orders o WHERE o.orderDate BETWEEN :startDate AND :endDate ORDER BY o.orderDate DESC", 
            Orders.class);
        query.setParameter("startDate", startDate);
        query.setParameter("endDate", endDate);
        return query.getResultList();
    }
}
