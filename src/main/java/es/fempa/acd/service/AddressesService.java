package es.fempa.acd.service;

import es.fempa.acd.Dao.AdressesDao;
import es.fempa.acd.Dao.CustomersDao;
import es.fempa.acd.entities.Addresses;
import es.fempa.acd.entities.Customers;
import jakarta.persistence.EntityManager;

import java.util.List;

/**
 * Service layer for Address operations
 * Handles business logic related to customer addresses
 */
public class AddressesService {
    
    private final AdressesDao addressesDao;
    private final CustomersDao customersDao;
    private final EntityManager entityManager;
    
    public AddressesService(EntityManager entityManager) {
        this.entityManager = entityManager;
        this.addressesDao = new AdressesDao(entityManager);
        this.customersDao = new CustomersDao(entityManager);
    }
    
    /**
     * Find address by ID
     */
    public Addresses findAddressById(Integer addressId) {
        if (addressId == null) {
            throw new IllegalArgumentException("Address ID cannot be null");
        }
        return addressesDao.findById(addressId);
    }
    
    /**
     * Get all addresses
     */
    public List<Addresses> getAllAddresses() {
        return addressesDao.findAll();
    }
    
    /**
     * Find addresses by customer
     */
    public List<Addresses> findAddressesByCustomer(Customers customer) {
        if (customer == null) {
            throw new IllegalArgumentException("Customer cannot be null");
        }
        return addressesDao.findByCustomer(customer);
    }
    
    /**
     * Find addresses by customer ID
     */
    public List<Addresses> findAddressesByCustomerId(Integer customerId) {
        if (customerId == null) {
            throw new IllegalArgumentException("Customer ID cannot be null");
        }
        return addressesDao.findByCustomerId(customerId);
    }
    
    /**
     * Get default address for a customer
     */
    public Addresses getDefaultAddressForCustomer(Integer customerId) {
        if (customerId == null) {
            throw new IllegalArgumentException("Customer ID cannot be null");
        }
        return addressesDao.findDefaultByCustomerId(customerId);
    }
    
    /**
     * Create new address
     */
    public void createAddress(Addresses address) {
        validateAddress(address);
        
        // Validate customer exists
        Customers customer = address.getCustomer();
        if (customer == null || customer.getCustomerId() == null) {
            throw new IllegalArgumentException("Address must have a valid customer");
        }
        
        Customers existingCustomer = customersDao.findById(customer.getCustomerId());
        if (existingCustomer == null) {
            throw new IllegalStateException("Customer not found with ID: " + customer.getCustomerId());
        }
        
        // If setting as default, unset other default addresses
        if (address.getIsDefault() != null && address.getIsDefault()) {
            unsetDefaultForCustomer(customer.getCustomerId());
        }
        
        addressesDao.create(address);
    }
    
    /**
     * Create address for specific customer
     */
    public Addresses createAddressForCustomer(Integer customerId, String line1, String city, 
                                              String country, Boolean isDefault) {
        Customers customer = customersDao.findById(customerId);
        if (customer == null) {
            throw new IllegalStateException("Customer not found with ID: " + customerId);
        }
        
        Addresses address = new Addresses();
        address.setCustomer(customer);
        address.setLine1(line1);
        address.setCity(city);
        address.setCountry(country);
        address.setIsDefault(isDefault != null ? isDefault : false);
        
        createAddress(address);
        return address;
    }
    
    /**
     * Update existing address
     */
    public void updateAddress(Addresses address) {
        validateAddress(address);
        
        if (address.getAddressId() == null) {
            throw new IllegalArgumentException("Address ID cannot be null for update");
        }
        
        Addresses existing = addressesDao.findById(address.getAddressId());
        if (existing == null) {
            throw new IllegalStateException("Address not found with ID: " + address.getAddressId());
        }
        
        // If setting as default, unset other default addresses
        if (address.getIsDefault() != null && address.getIsDefault()) {
            unsetDefaultForCustomer(address.getCustomer().getCustomerId());
        }
        
        addressesDao.update(address);
    }
    
    /**
     * Set address as default for customer
     */
    public void setAsDefault(Integer addressId) {
        if (addressId == null) {
            throw new IllegalArgumentException("Address ID cannot be null");
        }
        
        Addresses address = addressesDao.findById(addressId);
        if (address == null) {
            throw new IllegalStateException("Address not found with ID: " + addressId);
        }
        
        // Unset other default addresses for this customer
        unsetDefaultForCustomer(address.getCustomer().getCustomerId());
        
        // Set this address as default
        address.setIsDefault(true);
        addressesDao.update(address);
    }
    
    /**
     * Delete address by ID
     */
    public void deleteAddress(Integer addressId) {
        if (addressId == null) {
            throw new IllegalArgumentException("Address ID cannot be null");
        }
        
        Addresses address = addressesDao.findById(addressId);
        if (address == null) {
            throw new IllegalStateException("Address not found with ID: " + addressId);
        }
        
        addressesDao.delete(addressId);
    }
    
    /**
     * Check if address exists
     */
    public boolean addressExists(Integer addressId) {
        return addressesDao.findById(addressId) != null;
    }
    
    /**
     * Validate if address belongs to customer
     */
    public boolean addressBelongsToCustomer(Integer addressId, Integer customerId) {
        Addresses address = addressesDao.findById(addressId);
        return address != null && 
               address.getCustomer() != null && 
               address.getCustomer().getCustomerId().equals(customerId);
    }
    
    /**
     * Unset default flag for all addresses of a customer
     */
    private void unsetDefaultForCustomer(Integer customerId) {
        List<Addresses> addresses = addressesDao.findByCustomerId(customerId);
        for (Addresses addr : addresses) {
            if (addr.getIsDefault() != null && addr.getIsDefault()) {
                addr.setIsDefault(false);
                addressesDao.update(addr);
            }
        }
    }
    
    /**
     * Validate address data
     */
    private void validateAddress(Addresses address) {
        if (address == null) {
            throw new IllegalArgumentException("Address cannot be null");
        }
        if (address.getCustomer() == null) {
            throw new IllegalArgumentException("Address must have a customer");
        }
        if (address.getLine1() == null || address.getLine1().trim().isEmpty()) {
            throw new IllegalArgumentException("Address line 1 is required");
        }
        if (address.getCity() == null || address.getCity().trim().isEmpty()) {
            throw new IllegalArgumentException("City is required");
        }
        if (address.getCountry() == null || address.getCountry().trim().isEmpty()) {
            throw new IllegalArgumentException("Country is required");
        }
        if (address.getCountry().length() != 2) {
            throw new IllegalArgumentException("Country code must be exactly 2 characters");
        }
    }
}