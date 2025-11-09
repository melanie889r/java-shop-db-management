package es.fempa.acd.service;

import java.util.List;

import es.fempa.acd.Dao.CustomersDao;
import es.fempa.acd.entities.Customers;
import jakarta.persistence.EntityManager;

/**
 * Service layer for Customer operations
 * Handles business logic related to customers
 */
public class CustomerService {
    
    private final CustomersDao customersDao;
    private final EntityManager entityManager;
    
    public CustomerService(EntityManager entityManager) {
        this.entityManager = entityManager;
        this.customersDao = new CustomersDao(entityManager);
    }
    
    /**
     * Find customer by ID
     */
    public Customers findCustomerById(Integer customerId) {
        if (customerId == null) {
            throw new IllegalArgumentException("Customer ID cannot be null");
        }
        return customersDao.findById(customerId);
    }
    
    /**
     * Find customer by email
     */
    public Customers findCustomerByEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email cannot be null or empty");
        }
        return customersDao.findByEmail(email);
    }
    
    /**
     * Get all customers
     */
    public List<Customers> getAllCustomers() {
        return customersDao.findAll();
    }
    
    /**
     * Create new customer
     */
    public void createCustomer(Customers customer) {
        validateCustomer(customer);
        
        // Check if email already exists
        Customers existingCustomer = customersDao.findByEmail(customer.getEmail());
        if (existingCustomer != null) {
            throw new IllegalStateException("Customer with email " + customer.getEmail() + " already exists");
        }
        
        customersDao.create(customer);
    }
    
    /**
     * Update existing customer
     */
    public void updateCustomer(Customers customer) {
        validateCustomer(customer);
        
        if (customer.getCustomerId() == null) {
            throw new IllegalArgumentException("Customer ID cannot be null for update");
        }
        
        Customers existing = customersDao.findById(customer.getCustomerId());
        if (existing == null) {
            throw new IllegalStateException("Customer not found with ID: " + customer.getCustomerId());
        }
        
        customersDao.update(customer);
    }
    
    /**
     * Delete customer by ID
     */
    public void deleteCustomer(Integer customerId) {
        if (customerId == null) {
            throw new IllegalArgumentException("Customer ID cannot be null");
        }
        
        Customers customer = customersDao.findById(customerId);
        if (customer == null) {
            throw new IllegalStateException("Customer not found with ID: " + customerId);
        }
        
        customersDao.delete(customerId);
    }
    
    /**
     * Check if customer exists
     */
    public boolean customerExists(Integer customerId) {
        return customersDao.findById(customerId) != null;
    }
    
    /**
     * Validate customer data
     */
    private void validateCustomer(Customers customer) {
        if (customer == null) {
            throw new IllegalArgumentException("Customer cannot be null");
        }
        if (customer.getEmail() == null || customer.getEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("Customer email is required");
        }
        if (customer.getFullName() == null || customer.getFullName().trim().isEmpty()) {
            throw new IllegalArgumentException("Customer full name is required");
        }
        if (!customer.getEmail().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            throw new IllegalArgumentException("Invalid email format");
        }
    }
}
