package es.fempa.acd.service;

import java.util.List;

import es.fempa.acd.Dao.AdressesDao;
import es.fempa.acd.Dao.CustomersDao;
import es.fempa.acd.Dao.ordersDAo;
import es.fempa.acd.entities.Addresses;
import es.fempa.acd.entities.Customers;
import es.fempa.acd.entities.Orders;
import jakarta.persistence.EntityManager;

/**
 * Service layer for Order operations
 * Handles business logic related to orders and shipping addresses
 */
public class OrderService {
    
    private final ordersDAo ordersDao;
    private final CustomersDao customersDao;
    private final AdressesDao addressesDao;
    private final EntityManager entityManager;
    
    public OrderService(EntityManager entityManager) {
        this.entityManager = entityManager;
        this.ordersDao = new ordersDAo(entityManager);
        this.customersDao = new CustomersDao(entityManager);
        this.addressesDao = new AdressesDao(entityManager);
    }
    
    /**
     * Find order by ID
     */
    public Orders findOrderById(Integer orderId) {
        if (orderId == null) {
            throw new IllegalArgumentException("Order ID cannot be null");
        }
        return ordersDao.findById(orderId);
    }
    
    /**
     * Get all orders
     */
    public List<Orders> getAllOrders() {
        return ordersDao.findAll();
    }
    
    /**
     * Find orders by customer ID
     */
    public List<Orders> findOrdersByCustomerId(Integer customerId) {
        if (customerId == null) {
            throw new IllegalArgumentException("Customer ID cannot be null");
        }
        return ordersDao.findByCustomerId(customerId);
    }
    
    /**
     * Find orders by status
     */
    public List<Orders> findOrdersByStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            throw new IllegalArgumentException("Status cannot be null or empty");
        }
        return ordersDao.findByStatus(status);
    }
    
    /**
     * Create new order
     */
    public void createOrder(Orders order) {
        validateOrder(order);
        
        // Validate customer exists
        Customers customer = customersDao.findById(order.getCustomerId());
        if (customer == null) {
            throw new IllegalStateException("Customer not found with ID: " + order.getCustomerId());
        }
        
        // Validate shipping address if provided
        if (order.getShippingAddressId() != null) {
            Addresses address = addressesDao.findById(order.getShippingAddressId());
            if (address == null) {
                throw new IllegalStateException("Shipping address not found with ID: " + order.getShippingAddressId());
            }
            // Verify address belongs to customer
            if (!address.getCustomer().getCustomerId().equals(order.getCustomerId())) {
                throw new IllegalStateException("Shipping address does not belong to the customer");
            }
        }
        
        ordersDao.create(order);
    }
    
    /**
     * Update existing order
     */
    public void updateOrder(Orders order) {
        validateOrder(order);
        
        if (order.getOrderId() == null) {
            throw new IllegalArgumentException("Order ID cannot be null for update");
        }
        
        Orders existing = ordersDao.findById(order.getOrderId());
        if (existing == null) {
            throw new IllegalStateException("Order not found with ID: " + order.getOrderId());
        }
        
        ordersDao.update(order);
    }
    
    /**
     * Change shipping address of an order
     * Main business logic for the project requirement
     */
    public void changeShippingAddress(Integer orderId, Integer newAddressId) {
        if (orderId == null) {
            throw new IllegalArgumentException("Order ID cannot be null");
        }
        if (newAddressId == null) {
            throw new IllegalArgumentException("Address ID cannot be null");
        }
        
        // Find the order
        Orders order = ordersDao.findById(orderId);
        if (order == null) {
            throw new IllegalStateException("Order not found with ID: " + orderId);
        }
        
        // Find the new address
        Addresses newAddress = addressesDao.findById(newAddressId);
        if (newAddress == null) {
            throw new IllegalStateException("Address not found with ID: " + newAddressId);
        }
        
        // Verify the address belongs to the order's customer
        if (!newAddress.getCustomer().getCustomerId().equals(order.getCustomerId())) {
            throw new IllegalStateException("Address does not belong to the order's customer");
        }
        
        // Update the shipping address
        order.setShippingAddressId(newAddressId);
        ordersDao.update(order);
    }
    
    /**
     * Get order with full details (customer and shipping address)
     */
    public OrderDetails getOrderDetails(Integer orderId) {
        Orders order = findOrderById(orderId);
        if (order == null) {
            return null;
        }
        
        Customers customer = order.getCustomer();
        Addresses shippingAddress = null;
        
        if (order.getShippingAddressId() != null) {
            shippingAddress = addressesDao.findById(order.getShippingAddressId());
        }
        
        return new OrderDetails(order, customer, shippingAddress);
    }
    
    /**
     * Delete order by ID
     */
    public void deleteOrder(Integer orderId) {
        if (orderId == null) {
            throw new IllegalArgumentException("Order ID cannot be null");
        }
        
        Orders order = ordersDao.findById(orderId);
        if (order == null) {
            throw new IllegalStateException("Order not found with ID: " + orderId);
        }
        
        ordersDao.delete(orderId);
    }
    
    /**
     * Check if order exists
     */
    public boolean orderExists(Integer orderId) {
        return ordersDao.findById(orderId) != null;
    }
    
    /**
     * Validate order data
     */
    private void validateOrder(Orders order) {
        if (order == null) {
            throw new IllegalArgumentException("Order cannot be null");
        }
        if (order.getCustomerId() == null) {
            throw new IllegalArgumentException("Customer ID is required");
        }
        if (order.getOrderDate() == null) {
            throw new IllegalArgumentException("Order date is required");
        }
        if (order.getStatus() == null || order.getStatus().trim().isEmpty()) {
            throw new IllegalArgumentException("Order status is required");
        }
        if (order.getTotalAmount() == null) {
            throw new IllegalArgumentException("Total amount is required");
        }
        if (order.getTotalAmount().signum() < 0) {
            throw new IllegalArgumentException("Total amount cannot be negative");
        }
    }
    
    /**
     * Inner class to hold order details
     */
    public static class OrderDetails {
        private final Orders order;
        private final Customers customer;
        private final Addresses shippingAddress;
        
        public OrderDetails(Orders order, Customers customer, Addresses shippingAddress) {
            this.order = order;
            this.customer = customer;
            this.shippingAddress = shippingAddress;
        }
        
        public Orders getOrder() {
            return order;
        }
        
        public Customers getCustomer() {
            return customer;
        }
        
        public Addresses getShippingAddress() {
            return shippingAddress;
        }
    }
}
