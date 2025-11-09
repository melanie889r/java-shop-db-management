# Capa de Servicios (Service Layer)

## Descripción General

Se ha implementado una **capa de servicios** completa para el proyecto Java Shop DB. Esta capa proporciona una abstracción entre la capa de presentación (Main.java) y la capa de acceso a datos (DAOs), encapsulando la lógica de negocio y las validaciones.

## Arquitectura

```
Main.java (UI Layer)
    ↓
Services (Business Logic Layer)
    ↓
DAOs (Data Access Layer)
    ↓
JPA/Hibernate (Persistence Layer)
    ↓
Database (MySQL)
```

## Servicios Implementados

### 1. CustomerService

**Ubicación:** `es.fempa.acd.service.CustomerService`

**Responsabilidades:**
- Gestión completa de clientes
- Validación de datos de clientes
- Verificación de emails únicos
- Validación de formato de email

**Métodos principales:**
- `findCustomerById(Integer customerId)` - Buscar cliente por ID
- `findCustomerByEmail(String email)` - Buscar cliente por email
- `getAllCustomers()` - Obtener todos los clientes
- `createCustomer(Customers customer)` - Crear nuevo cliente con validaciones
- `updateCustomer(Customers customer)` - Actualizar cliente existente
- `deleteCustomer(Integer customerId)` - Eliminar cliente
- `customerExists(Integer customerId)` - Verificar existencia

**Validaciones:**
- Email no puede ser nulo o vacío
- Formato válido de email
- Email único en el sistema
- Nombre completo requerido

### 2. AddressesService

**Ubicación:** `es.fempa.acd.service.AddressesService`

**Responsabilidades:**
- Gestión de direcciones de clientes
- Validación de direcciones
- Manejo de direcciones por defecto
- Verificación de pertenencia al cliente

**Métodos principales:**
- `findAddressById(Integer addressId)` - Buscar dirección por ID
- `getAllAddresses()` - Obtener todas las direcciones
- `findAddressesByCustomer(Customers customer)` - Direcciones por cliente
- `findAddressesByCustomerId(Integer customerId)` - Direcciones por ID de cliente
- `getDefaultAddressForCustomer(Integer customerId)` - Obtener dirección por defecto
- `createAddress(Addresses address)` - Crear nueva dirección con validaciones
- `createAddressForCustomer(...)` - Crear dirección directamente para un cliente
- `updateAddress(Addresses address)` - Actualizar dirección existente
- `setAsDefault(Integer addressId)` - Establecer como dirección por defecto
- `deleteAddress(Integer addressId)` - Eliminar dirección
- `addressBelongsToCustomer(Integer addressId, Integer customerId)` - Verificar pertenencia

**Validaciones:**
- Cliente debe existir
- Dirección (line1) requerida
- Ciudad requerida
- País requerido (código de 2 letras)
- Solo una dirección por defecto por cliente

### 3. OrderService

**Ubicación:** `es.fempa.acd.service.OrderService`

**Responsabilidades:**
- Gestión de órdenes
- Cambio de dirección de envío (funcionalidad principal del proyecto)
- Validación de relaciones entre órdenes, clientes y direcciones
- Verificación de pertenencia de direcciones

**Métodos principales:**
- `findOrderById(Integer orderId)` - Buscar orden por ID
- `getAllOrders()` - Obtener todas las órdenes
- `findOrdersByCustomerId(Integer customerId)` - Órdenes por cliente
- `findOrdersByStatus(String status)` - Órdenes por estado
- `createOrder(Orders order)` - Crear nueva orden con validaciones
- `updateOrder(Orders order)` - Actualizar orden existente
- `changeShippingAddress(Integer orderId, Integer newAddressId)` - **Método principal del proyecto**
- `getOrderDetails(Integer orderId)` - Obtener detalles completos de orden
- `deleteOrder(Integer orderId)` - Eliminar orden
- `orderExists(Integer orderId)` - Verificar existencia

**Validaciones:**
- Cliente debe existir
- Fecha de orden requerida
- Estado requerido
- Monto total requerido y no negativo
- Dirección de envío debe pertenecer al cliente de la orden
- Dirección de envío debe existir

**Clase interna:**
- `OrderDetails` - Contenedor para orden, cliente y dirección de envío completos

## Ventajas de la Capa de Servicios

### 1. Separación de Responsabilidades
- La lógica de negocio está separada de la UI y del acceso a datos
- Facilita el mantenimiento y las pruebas

### 2. Validaciones Centralizadas
- Todas las validaciones de negocio en un solo lugar
- Reduce duplicación de código

### 3. Transacciones y Consistencia
- Manejo de transacciones a nivel de servicio
- Garantiza la integridad de los datos

### 4. Reutilización
- Los servicios pueden ser usados desde diferentes puntos de entrada
- Facilita la creación de APIs REST en el futuro

### 5. Manejo de Errores
- Excepciones específicas para diferentes tipos de errores
- Mensajes de error claros y descriptivos

## Integración con Main.java

El archivo `Main.java` ha sido actualizado para usar los servicios en lugar de los DAOs directamente en los siguientes métodos:

### Funcionalidad Principal del Proyecto

**Modificar Dirección de Entrega de Orden:**
```java
// Usa OrderService para:
- Buscar orden por ID
- Cambiar dirección de envío con validaciones

// Usa AddressesService para:
- Buscar direcciones del cliente
- Crear nuevas direcciones
- Obtener detalles de direcciones

// Usa CustomerService para:
- Validar cliente (indirectamente a través de OrderService)
```

### Métodos Actualizados:
- `modificarDireccionEntregaOrden()` - Usa `OrderService.findOrderById()`
- `mostrarDetallesOrden()` - Usa `AddressesService.findAddressById()`
- `seleccionarDireccionExistente()` - Usa `AddressesService.findAddressesByCustomer()`
- `crearNuevaDireccion()` - Usa `AddressesService.createAddressForCustomer()`
- `actualizarDireccionOrden()` - Usa `OrderService.changeShippingAddress()`

## Ejemplo de Uso

```java
// Inicializar servicios
CustomerService customerService = new CustomerService(entityManager);
AddressesService addressesService = new AddressesService(entityManager);
OrderService orderService = new OrderService(entityManager);

// Cambiar dirección de envío de una orden
try {
    // Buscar orden
    Orders orden = orderService.findOrderById(123);
    
    // Buscar direcciones del cliente
    List<Addresses> direcciones = addressesService.findAddressesByCustomerId(orden.getCustomerId());
    
    // Cambiar dirección con validaciones automáticas
    orderService.changeShippingAddress(123, nuevaDireccionId);
    
    System.out.println("Dirección actualizada exitosamente");
} catch (IllegalArgumentException e) {
    System.out.println("Error de parámetros: " + e.getMessage());
} catch (IllegalStateException e) {
    System.out.println("Error de estado: " + e.getMessage());
} catch (Exception e) {
    System.out.println("Error inesperado: " + e.getMessage());
}
```

## Tipos de Excepciones

### IllegalArgumentException
Se lanza cuando los parámetros de entrada son inválidos:
- IDs nulos
- Strings vacíos
- Formato de email inválido
- Código de país incorrecto

### IllegalStateException
Se lanza cuando hay problemas de estado del negocio:
- Entidad no encontrada
- Email duplicado
- Dirección no pertenece al cliente
- Violación de reglas de negocio

## Mejoras Futuras Sugeridas

1. **Logging**: Agregar logs para auditoría
2. **Transacciones**: Implementar manejo de transacciones con `@Transactional`
3. **DTOs**: Crear objetos de transferencia de datos para desacoplar entidades
4. **Tests**: Agregar pruebas unitarias para cada servicio
5. **Cache**: Implementar caché para consultas frecuentes
6. **API REST**: Exponer servicios a través de endpoints REST

## Conclusión

La capa de servicios está completamente implementada y funcional. Proporciona una base sólida para el proyecto, con validaciones robustas, manejo de errores apropiado y separación clara de responsabilidades. El código está listo para ser usado y extendido según las necesidades del proyecto.
