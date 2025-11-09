package es.fempa.acd;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Scanner;

import es.fempa.acd.Dao.AdressesDao;
import es.fempa.acd.Dao.CustomersDao;
import es.fempa.acd.Dao.ordersDAo;
import es.fempa.acd.entities.Addresses;
import es.fempa.acd.entities.Customers;
import es.fempa.acd.entities.Orders;
import es.fempa.acd.service.AddressesService;
import es.fempa.acd.service.CustomerService;
import es.fempa.acd.service.OrderService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public class Main {
    private static EntityManagerFactory emf;
    private static EntityManager em;
    private static Scanner scanner;
    
    // DAOs (for backward compatibility)
    private static CustomersDao customersDao;
    private static AdressesDao addressesDao;
    private static ordersDAo ordersDao;
    
    // Services (new layer)
    private static CustomerService customerService;
    private static AddressesService addressesService;
    private static OrderService orderService;

    public static void main(String[] args) {
        // Inicializar EntityManagerFactory y EntityManager
        emf = Persistence.createEntityManagerFactory("projectAmazonShopPU");
        em = emf.createEntityManager();
        scanner = new Scanner(System.in);
        
        // Inicializar DAOs
        customersDao = new CustomersDao(em);
        addressesDao = new AdressesDao(em);
        ordersDao = new ordersDAo(em);
        
        // Inicializar Services
        customerService = new CustomerService(em);
        addressesService = new AddressesService(em);
        orderService = new OrderService(em);

        boolean salir = false;

        while (!salir) {
            mostrarMenuPrincipal();
            int opcion = leerEntero("Seleccione una opción: ");

            switch (opcion) {
                case 1:
                    menuCustomers();
                    break;
                case 2:
                    menuAdresses();
                    break;
                case 3:
                    menuOrders();
                    break;
                case 4:
                    modificarDireccionEntregaOrden();
                    break;
                case 0:
                    salir = true;
                    System.out.println("¡Hasta luego!");
                    break;
                default:
                    System.out.println("Opción no válida. Intente de nuevo.");
            }
        }

        // Cerrar recursos
        em.close();
        emf.close();
        scanner.close();
    }

    private static void mostrarMenuPrincipal() {
        System.out.println("\n");
        System.out.println("     SISTEMA DE GESTIÓN - SHOP DB             ");
        System.out.println(" 1. Gestionar Customers                       ");
        System.out.println(" 2. Gestionar Addresses                       ");
        System.out.println(" 3. Gestionar Orders                          ");
        System.out.println(" 4. Modificar Dirección de Entrega de Orden   ");
        System.out.println(" 0. Salir                                     ");
       
    }

    // ===================== MENÚ CUSTOMERS =====================
    private static void menuCustomers() {
        boolean volver = false;
        while (!volver) {
            System.out.println("\n--- GESTIÓN DE CUSTOMERS ---");
            System.out.println("1. Listar todos los customers");
            System.out.println("2. Buscar customer por ID");
            System.out.println("3. Buscar customer por email");
            System.out.println("4. Crear nuevo customer");
            System.out.println("5. Actualizar customer");
            System.out.println("6. Eliminar customer");
            System.out.println("0. Volver al menú principal");

            int opcion = leerEntero("Seleccione una opción: ");

            switch (opcion) {
                case 1:
                    listarCustomers();
                    break;
                case 2:
                    buscarCustomerPorId();
                    break;
                case 3:
                    buscarCustomerPorEmail();
                    break;
                case 4:
                    crearCustomer();
                    break;
                case 5:
                    actualizarCustomer();
                    break;
                case 6:
                    eliminarCustomer();
                    break;
                case 0:
                    volver = true;
                    break;
                default:
                    System.out.println("Opción no válida.");
            }
        }
    }

    private static void listarCustomers() {
        List<Customers> customers = customersDao.findAll();
        System.out.println("\n=== LISTADO DE CUSTOMERS ===");
        if (customers.isEmpty()) {
            System.out.println("No hay customers registrados.");
        } else {
            customers.forEach(c -> System.out.println(c));
        }
    }

    private static void buscarCustomerPorId() {
        int id = leerEntero("Ingrese el ID del customer: ");
        Customers customer = customersDao.findById(id);
        if (customer != null) {
            System.out.println("Customer encontrado: " + customer);
        } else {
            System.out.println("Customer no encontrado.");
        }
    }

    private static void buscarCustomerPorEmail() {
        String email = leerTexto("Ingrese el email del customer: ");
        Customers customer = customersDao.findByEmail(email);
        if (customer != null) {
            System.out.println("Customer encontrado: " + customer);
        } else {
            System.out.println("Customer no encontrado.");
        }
    }

    private static void crearCustomer() {
        System.out.println("\n--- CREAR NUEVO CUSTOMER ---");
        String email = leerTexto("Email: ");
        String fullName = leerTexto("Nombre completo: ");

        Customers customer = new Customers();
        customer.setEmail(email);
        customer.setFullName(fullName);

        try {
            customersDao.create(customer);
            System.out.println("Customer creado exitosamente con ID: " + customer.getCustomerId());
        } catch (Exception e) {
            System.out.println("Error al crear customer: " + e.getMessage());
        }
    }

    private static void actualizarCustomer() {
        int id = leerEntero("Ingrese el ID del customer a actualizar: ");
        Customers customer = customersDao.findById(id);

        if (customer == null) {
            System.out.println("Customer no encontrado.");
            return;
        }

        System.out.println("Customer actual: " + customer);
        String nuevoEmail = leerTexto("Nuevo email (Enter para mantener): ");
        String nuevoNombre = leerTexto("Nuevo nombre (Enter para mantener): ");

        try {
            if (!nuevoEmail.isEmpty()) customer.setEmail(nuevoEmail);
            if (!nuevoNombre.isEmpty()) customer.setFullName(nuevoNombre);
            customersDao.update(customer);
            System.out.println("Customer actualizado exitosamente.");
        } catch (Exception e) {
            System.out.println("Error al actualizar: " + e.getMessage());
        }
    }

    private static void eliminarCustomer() {
        int id = leerEntero("Ingrese el ID del customer a eliminar: ");
        Customers customer = customersDao.findById(id);

        if (customer == null) {
            System.out.println("Customer no encontrado.");
            return;
        }

        System.out.println("Customer a eliminar: " + customer);
        String confirmacion = leerTexto("¿Confirma la eliminación? (S/N): ");

        if (confirmacion.equalsIgnoreCase("S")) {
            try {
                customersDao.delete(customer);
                System.out.println("Customer eliminado exitosamente.");
            } catch (Exception e) {
                System.out.println("Error al eliminar: " + e.getMessage());
            }
        }
    }

    // ===================== MENÚ ADDRESSES =====================
    private static void menuAdresses() {
        boolean volver = false;
        while (!volver) {
            System.out.println("\n--- GESTIÓN DE ADDRESSES ---");
            System.out.println("1. Listar todas las addresses");
            System.out.println("2. Buscar address por ID");
            System.out.println("3. Buscar addresses por customer ID");
            System.out.println("4. Crear nueva address");
            System.out.println("5. Actualizar address");
            System.out.println("6. Eliminar address");
            System.out.println("0. Volver al menú principal");

            int opcion = leerEntero("Seleccione una opción: ");

            switch (opcion) {
                case 1:
                    listarAddresses();
                    break;
                case 2:
                    buscarAddressPorId();
                    break;
                case 3:
                    buscarAddressesPorCustomerId();
                    break;
                case 4:
                    crearAddress();
                    break;
                case 5:
                    actualizarAddress();
                    break;
                case 6:
                    eliminarAddress();
                    break;
                case 0:
                    volver = true;
                    break;
                default:
                    System.out.println("Opción no válida.");
            }
        }
    }

    private static void listarAddresses() {
        List<Addresses> addresses = addressesDao.findAll();
        System.out.println("\n=== LISTADO DE ADDRESSES ===");
        if (addresses.isEmpty()) {
            System.out.println("No hay addresses registradas.");
        } else {
            addresses.forEach(a -> System.out.println(a));
        }
    }

    private static void buscarAddressPorId() {
        int id = leerEntero("Ingrese el ID de la address: ");
        Addresses address = addressesDao.findById(id);
        if (address != null) {
            System.out.println("Address encontrada: " + address);
        } else {
            System.out.println("Address no encontrada.");
        }
    }

    private static void buscarAddressesPorCustomerId() {
        int customerId = leerEntero("Ingrese el ID del customer: ");
        List<Addresses> addresses = addressesDao.findByCustomerId(customerId);
        System.out.println("\n=== ADDRESSES DEL CUSTOMER " + customerId + " ===");
        if (addresses.isEmpty()) {
            System.out.println("No hay addresses para este customer.");
        } else {
            addresses.forEach(a -> System.out.println(a));
        }
    }

    private static void crearAddress() {
        System.out.println("\n--- CREAR NUEVA ADDRESS ---");
        int customerId = leerEntero("ID del customer: ");
        
        // Verificar que el customer existe
        Customers customer = customersDao.findById(customerId);
        if (customer == null) {
            System.out.println("Customer no encontrado.");
            return;
        }

        String line1 = leerTexto("Dirección línea 1: ");
        String city = leerTexto("Ciudad: ");
        String country = leerTexto("País (2 letras): ");
        String defaultStr = leerTexto("¿Es dirección por defecto? (S/N): ");
        boolean isDefault = defaultStr.equalsIgnoreCase("S");

        Addresses address = new Addresses();
        address.setCustomer(customer);
        address.setLine1(line1);
        address.setCity(city);
        address.setCountry(country);
        address.setIsDefault(isDefault);

        try {
            addressesDao.create(address);
            System.out.println("Address creada exitosamente con ID: " + address.getAddressId());
        } catch (Exception e) {
            System.out.println("Error al crear address: " + e.getMessage());
        }
    }

    private static void actualizarAddress() {
        int id = leerEntero("Ingrese el ID de la address a actualizar: ");
        Addresses address = addressesDao.findById(id);

        if (address == null) {
            System.out.println("Address no encontrada.");
            return;
        }

        System.out.println("Address actual: " + address);
        String nuevaLinea1 = leerTexto("Nueva dirección línea 1 (Enter para mantener): ");
        String nuevaCiudad = leerTexto("Nueva ciudad (Enter para mantener): ");
        String nuevoPais = leerTexto("Nuevo país (Enter para mantener): ");

        try {
            if (!nuevaLinea1.isEmpty()) address.setLine1(nuevaLinea1);
            if (!nuevaCiudad.isEmpty()) address.setCity(nuevaCiudad);
            if (!nuevoPais.isEmpty()) address.setCountry(nuevoPais);
            addressesDao.update(address);
            System.out.println("Address actualizada exitosamente.");
        } catch (Exception e) {
            System.out.println("Error al actualizar: " + e.getMessage());
        }
    }

    private static void eliminarAddress() {
        int id = leerEntero("Ingrese el ID de la address a eliminar: ");
        Addresses address = addressesDao.findById(id);

        if (address == null) {
            System.out.println("Address no encontrada.");
            return;
        }

        System.out.println("Address a eliminar: " + address);
        String confirmacion = leerTexto("¿Confirma la eliminación? (S/N): ");

        if (confirmacion.equalsIgnoreCase("S")) {
            try {
                addressesDao.delete(address);
                System.out.println("Address eliminada exitosamente.");
            } catch (Exception e) {
                System.out.println("Error al eliminar: " + e.getMessage());
            }
        }
    }

    // ===================== MENÚ ORDERS =====================
    private static void menuOrders() {
        boolean volver = false;
        while (!volver) {
            System.out.println("\n--- GESTIÓN DE ORDERS ---");
            System.out.println("1. Listar todas las orders");
            System.out.println("2. Buscar order por ID");
            System.out.println("3. Buscar orders por customer ID");
            System.out.println("4. Buscar orders por status");
            System.out.println("5. Crear nueva order");
            System.out.println("6. Actualizar order");
            System.out.println("7. Eliminar order");
            System.out.println("0. Volver al menú principal");

            int opcion = leerEntero("Seleccione una opción: ");

            switch (opcion) {
                case 1:
                    listarOrders();
                    break;
                case 2:
                    buscarOrderPorId();
                    break;
                case 3:
                    buscarOrdersPorCustomerId();
                    break;
                case 4:
                    buscarOrdersPorStatus();
                    break;
                case 5:
                    crearOrder();
                    break;
                case 6:
                    actualizarOrder();
                    break;
                case 7:
                    eliminarOrder();
                    break;
                case 0:
                    volver = true;
                    break;
                default:
                    System.out.println("Opción no válida.");
            }
        }
    }

    private static void listarOrders() {
        List<Orders> orders = ordersDao.findAll();
        System.out.println("\n=== LISTADO DE ORDERS ===");
        if (orders.isEmpty()) {
            System.out.println("No hay orders registradas.");
        } else {
            orders.forEach(o -> System.out.println(o));
        }
    }

    private static void buscarOrderPorId() {
        int id = leerEntero("Ingrese el ID de la order: ");
        Orders order = ordersDao.findById(id);
        if (order != null) {
            System.out.println("Order encontrada: " + order);
        } else {
            System.out.println("Order no encontrada.");
        }
    }

    private static void buscarOrdersPorCustomerId() {
        int customerId = leerEntero("Ingrese el ID del customer: ");
        List<Orders> orders = ordersDao.findByCustomerId(customerId);
        System.out.println("\n=== ORDERS DEL CUSTOMER " + customerId + " ===");
        if (orders.isEmpty()) {
            System.out.println("No hay orders para este customer.");
        } else {
            orders.forEach(o -> System.out.println(o));
        }
    }

    private static void buscarOrdersPorStatus() {
        String status = leerTexto("Ingrese el status a buscar: ");
        List<Orders> orders = ordersDao.findByStatus(status);
        System.out.println("\n=== ORDERS CON STATUS: " + status + " ===");
        if (orders.isEmpty()) {
            System.out.println("No hay orders con ese status.");
        } else {
            orders.forEach(o -> System.out.println(o));
        }
    }

    private static void crearOrder() {
        System.out.println("\n--- CREAR NUEVA ORDER ---");
        int customerId = leerEntero("ID del customer: ");
        
        // Verificar que el customer existe
        Customers customer = customersDao.findById(customerId);
        if (customer == null) {
            System.out.println("Customer no encontrado.");
            return;
        }

        String status = leerTexto("Status (PENDING/PROCESSING/SHIPPED/DELIVERED/CANCELLED): ");
        BigDecimal totalAmount = leerDecimal("Monto total: ");
        
        String employeeIdStr = leerTexto("ID del empleado (opcional, Enter para omitir): ");
        Integer employeeId = null;
        if (!employeeIdStr.isEmpty()) {
            try {
                employeeId = Integer.parseInt(employeeIdStr);
            } catch (NumberFormatException e) {
                System.out.println("ID de empleado inválido, se omitirá.");
            }
        }
        
        String shippingAddressIdStr = leerTexto("ID de dirección de envío (opcional, Enter para omitir): ");
        Integer shippingAddressId = null;
        if (!shippingAddressIdStr.isEmpty()) {
            try {
                shippingAddressId = Integer.parseInt(shippingAddressIdStr);
            } catch (NumberFormatException e) {
                System.out.println("ID de dirección inválido, se omitirá.");
            }
        }

        Orders order = new Orders();
        order.setCustomerId(customerId);
        order.setStatus(status);
        order.setTotalAmount(totalAmount);
        order.setOrderDate(new Date());
        order.setEmployeeId(employeeId);
        order.setShippingAddressId(shippingAddressId);

        try {
            ordersDao.create(order);
            System.out.println("Order creada exitosamente con ID: " + order.getOrderId());
        } catch (Exception e) {
            System.out.println("Error al crear order: " + e.getMessage());
        }
    }

    private static void actualizarOrder() {
        int id = leerEntero("Ingrese el ID de la order a actualizar: ");
        Orders order = ordersDao.findById(id);

        if (order == null) {
            System.out.println("Order no encontrada.");
            return;
        }

        System.out.println("Order actual: " + order);
        String nuevoStatus = leerTexto("Nuevo status (Enter para mantener): ");
        String nuevoMontoStr = leerTexto("Nuevo monto total (Enter para mantener): ");

        try {
            if (!nuevoStatus.isEmpty()) order.setStatus(nuevoStatus);
            if (!nuevoMontoStr.isEmpty()) order.setTotalAmount(new BigDecimal(nuevoMontoStr));
            ordersDao.update(order);
            System.out.println("Order actualizada exitosamente.");
        } catch (Exception e) {
            System.out.println("Error al actualizar: " + e.getMessage());
        }
    }

    private static void eliminarOrder() {
        int id = leerEntero("Ingrese el ID de la order a eliminar: ");
        Orders order = ordersDao.findById(id);

        if (order == null) {
            System.out.println("Order no encontrada.");
            return;
        }

        System.out.println("Order a eliminar: " + order);
        String confirmacion = leerTexto("¿Confirma la eliminación? (S/N): ");

        if (confirmacion.equalsIgnoreCase("S")) {
            try {
                ordersDao.delete(order);
                System.out.println("Order eliminada exitosamente.");
            } catch (Exception e) {
                System.out.println("Error al eliminar: " + e.getMessage());
            }
        }
    }

    // ===================== UTILIDADES =====================
    private static int leerEntero(String mensaje) {
        System.out.print(mensaje);
        while (!scanner.hasNextInt()) {
            System.out.print("Por favor ingrese un número válido: ");
            scanner.next();
        }
        int valor = scanner.nextInt();
        scanner.nextLine();
        return valor;
    }

    private static String leerTexto(String mensaje) {
        System.out.print(mensaje);
        return scanner.nextLine();
    }

    private static BigDecimal leerDecimal(String mensaje) {
        System.out.print(mensaje);
        while (!scanner.hasNextBigDecimal()) {
            System.out.print("Por favor ingrese un número decimal válido: ");
            scanner.next();
        }
        BigDecimal valor = scanner.nextBigDecimal();
        scanner.nextLine();
        return valor;
    }

    // ===================== MODIFICAR DIRECCIÓN DE ENTREGA =====================
    private static void modificarDireccionEntregaOrden() {
        System.out.println("\n===== MODIFICAR DIRECCIÓN DE ENTREGA DE ORDEN =====");
        
        boolean continuar = true;
        while (continuar) {
            System.out.print("Ingrese el número de orden: ");
            Integer numeroOrden = leerEntero("");
            
            try {
                // Buscar la orden usando el servicio
                Orders orden = orderService.findOrderById(numeroOrden);
                
                if (orden == null) {
                    System.out.println("No se encontró ninguna orden con el número: " + numeroOrden);
                    System.out.println("1. Intentar con otro número");
                    System.out.println("2. Finalizar");
                    int opcion = leerEntero("Seleccione una opción: ");
                    
                    if (opcion == 2) {
                        continuar = false;
                    }
                } else {
                    mostrarDetallesOrden(orden);
                    if (confirmarCambiarDireccion()) {
                        procesarCambioDireccion(orden);
                        continuar = false;
                    }
                }
            } catch (Exception e) {
                System.out.println("Error al buscar la orden: " + e.getMessage());
                System.out.println("1. Intentar con otro número");
                System.out.println("2. Finalizar");
                int opcion = leerEntero("Seleccione una opción: ");
                
                if (opcion == 2) {
                    continuar = false;
                }
            }
        }
    }
    
    private static void mostrarDetallesOrden(Orders orden) {
        System.out.println("\n===== DETALLES DE LA ORDEN =====");
        System.out.println("Número de orden: " + orden.getOrderId());
        System.out.println("Cliente: " + orden.getCustomer().getFullName());
        System.out.println("Email: " + orden.getCustomer().getEmail());
        System.out.println("Fecha de orden: " + orden.getOrderDate());
        System.out.println("Estado: " + orden.getStatus());
        System.out.println("Total: $" + orden.getTotalAmount());
        
        // Mostrar dirección de envío actual usando el servicio
        if (orden.getShippingAddressId() != null) {
            try {
                Addresses direccionActual = addressesService.findAddressById(orden.getShippingAddressId());
                if (direccionActual != null) {
                    System.out.println("\n--- Dirección de envío actual ---");
                    System.out.println("Dirección: " + direccionActual.getLine1());
                    System.out.println("Ciudad: " + direccionActual.getCity());
                    System.out.println("País: " + direccionActual.getCountry());
                } else {
                    System.out.println("\n--- Sin dirección de envío asignada ---");
                }
            } catch (Exception e) {
                System.out.println("\n--- Error al obtener dirección de envío ---");
            }
        } else {
            System.out.println("\n--- Sin dirección de envío asignada ---");
        }
    }
    
    private static boolean confirmarCambiarDireccion() {
        System.out.println("\n¿Desea cambiar la dirección de entrega?");
        System.out.println("1. Sí, cambiar dirección");
        System.out.println("2. No, volver al menú principal");
        
        int opcion = leerEntero("Seleccione una opción: ");
        return opcion == 1;
    }
    
    private static void procesarCambioDireccion(Orders orden) {
        System.out.println("\n===== CAMBIAR DIRECCIÓN DE ENTREGA =====");
        System.out.println("1. Seleccionar dirección existente del cliente");
        System.out.println("2. Crear nueva dirección");
        
        int opcion = leerEntero("Seleccione una opción: ");
        
        switch (opcion) {
            case 1:
                seleccionarDireccionExistente(orden);
                break;
            case 2:
                crearNuevaDireccion(orden);
                break;
            default:
                System.out.println("Opción no válida.");
        }
    }
    
    private static void seleccionarDireccionExistente(Orders orden) {
        try {
            // Usar el servicio para obtener direcciones del cliente
            List<Addresses> direcciones = addressesService.findAddressesByCustomer(orden.getCustomer());
            
            if (direcciones.isEmpty()) {
                System.out.println("El cliente no tiene direcciones registradas.");
                System.out.println("¿Desea crear una nueva dirección? (1: Sí, 2: No)");
                int opcion = leerEntero("");
                if (opcion == 1) {
                    crearNuevaDireccion(orden);
                }
                return;
            }
            
            System.out.println("\n--- Direcciones disponibles ---");
            for (int i = 0; i < direcciones.size(); i++) {
                Addresses direccion = direcciones.get(i);
                System.out.printf("%d. %s, %s, %s %s\n", 
                    i + 1, 
                    direccion.getLine1(),
                    direccion.getCity(),
                    direccion.getCountry(),
                    direccion.getIsDefault() ? "(Por defecto)" : "");
            }
            
            int seleccion = leerEntero("Seleccione el número de dirección: ");
            
            if (seleccion > 0 && seleccion <= direcciones.size()) {
                Addresses nuevaDireccion = direcciones.get(seleccion - 1);
                actualizarDireccionOrden(orden, nuevaDireccion.getAddressId());
            } else {
                System.out.println("Selección no válida.");
            }
        } catch (Exception e) {
            System.out.println("Error al obtener direcciones: " + e.getMessage());
        }
    }
    
    private static void crearNuevaDireccion(Orders orden) {
        System.out.println("\n--- Crear nueva dirección ---");
        
        scanner.nextLine(); // Limpiar el buffer
        System.out.print("Dirección (línea 1): ");
        String line1 = scanner.nextLine();
        
        System.out.print("Ciudad: ");
        String city = scanner.nextLine();
        
        System.out.print("País (código de 2 letras, ej: ES, US): ");
        String country = scanner.nextLine().toUpperCase();
        
        if (country.length() != 2) {
            System.out.println("El código de país debe tener exactamente 2 letras.");
            return;
        }
        
        System.out.print("¿Establecer como dirección por defecto? (1: Sí, 2: No): ");
        int esDefault = leerEntero("");
        
        try {
            // Usar el servicio para crear la nueva dirección
            Addresses nuevaDireccion = addressesService.createAddressForCustomer(
                orden.getCustomer().getCustomerId(),
                line1,
                city,
                country,
                esDefault == 1
            );
            
            System.out.println("Nueva dirección creada exitosamente.");
            
            // Actualizar la orden con la nueva dirección
            actualizarDireccionOrden(orden, nuevaDireccion.getAddressId());
            
        } catch (Exception e) {
            System.out.println("Error al crear la dirección: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private static void actualizarDireccionOrden(Orders orden, Integer nuevaDireccionId) {
        try {
            Integer direccionAnterior = orden.getShippingAddressId();
            
            // Usar el servicio para cambiar la dirección de envío
            orderService.changeShippingAddress(orden.getOrderId(), nuevaDireccionId);
            
            System.out.println("\n===== DIRECCIÓN ACTUALIZADA EXITOSAMENTE =====");
            System.out.println("Orden #" + orden.getOrderId() + " ha sido actualizada.");
            
            if (direccionAnterior != null) {
                Addresses direccionAnt = addressesService.findAddressById(direccionAnterior);
                if (direccionAnt != null) {
                    System.out.println("Dirección anterior: " + direccionAnt.getLine1() + ", " + direccionAnt.getCity());
                }
            }
            
            Addresses nuevaDireccion = addressesService.findAddressById(nuevaDireccionId);
            if (nuevaDireccion != null) {
                System.out.println("Nueva dirección: " + nuevaDireccion.getLine1() + ", " + nuevaDireccion.getCity());
            }
            
        } catch (IllegalStateException e) {
            System.out.println("Error de validación: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Error al actualizar la orden: " + e.getMessage());
            e.printStackTrace();
        }
    }
}