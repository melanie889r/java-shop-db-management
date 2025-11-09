# 🛒 Java Shop Database Management System

Sistema de gestión de base de datos para una tienda online desarrollado en Java con JPA/Hibernate y MySQL.

## 📋 Descripción del Proyecto

Este proyecto permite gestionar clientes, direcciones y órdenes de una tienda online. La funcionalidad principal es **modificar la dirección de entrega de una orden**, permitiendo seleccionar una dirección existente del cliente o crear una nueva.

### Características Principales

- ✅ Gestión completa de **Clientes** (CRUD)
- ✅ Gestión completa de **Direcciones** (CRUD)
- ✅ Gestión completa de **Órdenes** (CRUD)
- ✅ **Modificación de dirección de entrega** de órdenes (funcionalidad principal)
- ✅ Capa de servicios con validaciones de negocio
- ✅ Arquitectura en capas (UI → Services → DAO → JPA)

## 🏗️ Arquitectura

```
┌─────────────────────────────────────┐
│   Main.java (Presentation Layer)   │
└─────────────────┬───────────────────┘
                  │
┌─────────────────▼───────────────────┐
│   Services (Business Logic Layer)  │
│  - CustomerService                  │
│  - AddressesService                 │
│  - OrderService                     │
└─────────────────┬───────────────────┘
                  │
┌─────────────────▼───────────────────┐
│   DAOs (Data Access Layer)         │
│  - CustomersDao                     │
│  - AdressesDao                      │
│  - ordersDAo                        │
└─────────────────┬───────────────────┘
                  │
┌─────────────────▼───────────────────┐
│   JPA/Hibernate (Persistence)      │
└─────────────────┬───────────────────┘
                  │
┌─────────────────▼───────────────────┐
│   MySQL Database                    │
└─────────────────────────────────────┘
```

## 🛠️ Tecnologías Utilizadas

- **Java 21**
- **Jakarta Persistence API (JPA) 3.1.0**
- **Hibernate ORM 6.5.2**
- **MySQL Connector/J 8.4.0**
- **Maven** (gestión de dependencias)

## 📦 Estructura del Proyecto

```
javaFrom_Db/
├── src/
│   ├── main/
│   │   ├── java/es/fempa/acd/
│   │   │   ├── Main.java              # Punto de entrada
│   │   │   ├── Dao/                   # Capa de acceso a datos
│   │   │   │   ├── CustomersDao.java
│   │   │   │   ├── AdressesDao.java
│   │   │   │   └── ordersDAo.java
│   │   │   ├── entities/              # Entidades JPA
│   │   │   │   ├── Customers.java
│   │   │   │   ├── Addresses.java
│   │   │   │   ├── Orders.java
│   │   │   │   └── ... (otras entidades)
│   │   │   └── service/               # Capa de servicios
│   │   │       ├── CustomerService.java
│   │   │       ├── AddressesService.java
│   │   │       └── OrderService.java
│   │   └── resources/
│   │       └── META-INF/
│   │           └── persistence.xml    # Configuración JPA
│   └── test/
├── pom.xml                            # Configuración Maven
├── run.ps1                            # Script de ejecución
├── HOW_TO_RUN.md                      # Guía de ejecución
└── SERVICE_LAYER_README.md            # Documentación servicios
```

## ⚙️ Requisitos Previos

- **Java JDK 21** o superior
- **MySQL Server 8.0** o superior
- **Maven 3.6+** (opcional, pero recomendado)
- **IntelliJ IDEA** / **Eclipse** / **VS Code** (recomendado)

## 🚀 Instalación y Configuración

### 1. Clonar el Repositorio

```bash
git clone https://github.com/TU_USUARIO/javaFrom_Db.git
cd javaFrom_Db
```

### 2. Configurar Base de Datos

Crea la base de datos en MySQL:

```sql
CREATE DATABASE acd_shop_db;
```

Configura las credenciales en `src/main/resources/META-INF/persistence.xml`:

```xml
<property name="jakarta.persistence.jdbc.url" 
          value="jdbc:mysql://localhost:3306/acd_shop_db?useSSL=false&amp;serverTimezone=UTC"/>
<property name="jakarta.persistence.jdbc.user" value="root"/>
<property name="jakarta.persistence.jdbc.password" value="TU_PASSWORD"/>
```

### 3. Ejecutar el Proyecto

**Opción A: IntelliJ IDEA (Recomendado)**
1. `File` → `Open` → Selecciona la carpeta del proyecto
2. Espera a que Maven descargue las dependencias
3. Abre `Main.java` → Click derecho → `Run`

**Opción B: Maven (Línea de Comandos)**
```bash
mvn clean compile
mvn exec:java -Dexec.mainClass="es.fempa.acd.Main"
```

**Opción C: Script PowerShell**
```powershell
.\run.ps1
```

Para más detalles, consulta [HOW_TO_RUN.md](HOW_TO_RUN.md)

## 📖 Uso del Sistema

Al ejecutar el programa, verás el menú principal:

```
===============================================
     SISTEMA DE GESTIÓN - SHOP DB             
===============================================
 1. Gestionar Customers                       
 2. Gestionar Addresses                       
 3. Gestionar Orders                          
 4. Modificar Dirección de Entrega de Orden   
 0. Salir                                     
===============================================
```

### 🎯 Funcionalidad Principal: Modificar Dirección de Entrega

**Opción 4** del menú principal permite:

1. **Buscar orden**: Ingresa el número de orden
2. **Ver detalles**: Muestra cliente y dirección actual
3. **Cambiar dirección**:
   - Seleccionar dirección existente del cliente
   - Crear nueva dirección (se guarda automáticamente)
4. **Confirmar**: Los cambios se guardan en la base de datos

## 🔧 Capa de Servicios

El proyecto implementa una capa de servicios completa con validaciones de negocio:

### CustomerService
- Validación de emails (formato y unicidad)
- Gestión completa de clientes
- Verificaciones de existencia

### AddressesService
- Gestión de direcciones por cliente
- Manejo de direcciones por defecto
- Validación de códigos de país (2 letras)
- Verificación de pertenencia al cliente

### OrderService
- Gestión de órdenes
- **`changeShippingAddress()`**: Método principal del proyecto
- Validaciones de relaciones orden-cliente-dirección
- Verificación de pertenencia de direcciones

Para más información, consulta [SERVICE_LAYER_README.md](SERVICE_LAYER_README.md)

## 📊 Diagrama Entidad-Relación

```
┌─────────────┐       ┌──────────────┐       ┌──────────┐
│  Customers  │───┬───│  Addresses   │       │  Orders  │
│             │   │   │              │       │          │
│ customer_id │◄──┘   │  address_id  │◄──────│ order_id │
│ email       │       │  customer_id │       │ customer_id
│ full_name   │       │  line1       │       │ shipping_address_id
│ created_at  │       │  city        │       │ order_date
└─────────────┘       │  country     │       │ status
                      │  is_default  │       │ total_amount
                      └──────────────┘       └──────────┘
```

## 🧪 Validaciones Implementadas

### Customers
- ✅ Email requerido y formato válido
- ✅ Email único en el sistema
- ✅ Nombre completo requerido

### Addresses
- ✅ Cliente debe existir
- ✅ Dirección (line1) requerida
- ✅ Ciudad requerida
- ✅ País requerido (código ISO de 2 letras)
- ✅ Solo una dirección por defecto por cliente

### Orders
- ✅ Cliente debe existir
- ✅ Fecha de orden requerida
- ✅ Estado requerido
- ✅ Monto total no negativo
- ✅ Dirección de envío debe pertenecer al cliente

## 🤝 Contribuciones

Este es un proyecto académico desarrollado en parejas. Si deseas contribuir:

1. Fork el proyecto
2. Crea una rama para tu feature (`git checkout -b feature/nueva-funcionalidad`)
3. Commit tus cambios (`git commit -m 'Agregar nueva funcionalidad'`)
4. Push a la rama (`git push origin feature/nueva-funcionalidad`)
5. Abre un Pull Request

## 📝 Licencia

Este proyecto es de uso académico para el curso de Acceso a Datos.

## 👥 Autores

- **[Tu Nombre]** - *Desarrollo principal*
- **[Nombre Compañero]** - *Desarrollo principal*

## 📧 Contacto

Para preguntas o sugerencias, contacta a: [tu-email@ejemplo.com]

---

⭐ **Proyecto desarrollado con fines educativos** ⭐
