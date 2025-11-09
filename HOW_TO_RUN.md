# 🚀 Cómo Ejecutar el Proyecto

## Método 1: Usar IntelliJ IDEA (Recomendado)

1. **Abrir el proyecto**:
   - `File` → `Open` → Selecciona la carpeta `javaFrom_Db`
   - IntelliJ detectará automáticamente el proyecto Maven

2. **Esperar a que las dependencias se descarguen**:
   - IntelliJ descargará todas las dependencias de Maven automáticamente
   - Espera a que termine el proceso (puedes ver el progreso en la barra inferior)

3. **Ejecutar Main.java**:
   - Navega a `src/main/java/es/fempa/acd/Main.java`
   - Click derecho sobre el archivo
   - Selecciona `Run 'Main.main()'`
   - O presiona `Ctrl + Shift + F10`

## Método 2: Usar Maven (Línea de Comandos)

### Instalar Maven

**Windows (con Chocolatey)**:
```powershell
choco install maven -y
```

**Windows (Manual)**:
1. Descarga Maven de: https://maven.apache.org/download.cgi
2. Extrae el archivo ZIP
3. Agrega `bin` al PATH del sistema
4. Reinicia PowerShell

### Ejecutar el Proyecto

```powershell
# Navegar al directorio del proyecto
cd "c:\Users\melan\Downloads\javaFrom_Db"

# Compilar el proyecto
mvn clean compile

# Ejecutar Main
mvn exec:java -Dexec.mainClass="es.fempa.acd.Main"
```

## Método 3: Usar el Script PowerShell Incluido

```powershell
cd "c:\Users\melan\Downloads\javaFrom_Db"
.\run.ps1
```

El script verificará si Maven está instalado y te guiará en el proceso.

## Método 4: Usar Eclipse

1. **Abrir Eclipse**
2. **Importar proyecto**:
   - `File` → `Import` → `Maven` → `Existing Maven Projects`
   - Selecciona la carpeta `javaFrom_Db`
   - Click en `Finish`

3. **Ejecutar**:
   - Click derecho sobre `Main.java`
   - `Run As` → `Java Application`

## Método 5: Usar VS Code con Extensiones

1. **Instalar extensiones**:
   - Extension Pack for Java (Microsoft)
   - Maven for Java

2. **Abrir proyecto**: 
   - `File` → `Open Folder` → Selecciona `javaFrom_Db`

3. **Ejecutar**:
   - Abre `Main.java`
   - Click en el botón `Run` que aparece arriba del método `main()`
   - O presiona `F5`

## ⚠️ Requisitos Previos

- **Java JDK 21** instalado
- **Base de datos MySQL** ejecutándose en `localhost:3306`
- **Base de datos `acd_shop_db`** creada

### Verificar Java

```powershell
java -version
```

Debe mostrar: `java version "21.x.x"`

### Configurar Base de Datos

Si tu base de datos tiene configuración diferente, edita:
`src/main/resources/META-INF/persistence.xml`

```xml
<property name="jakarta.persistence.jdbc.url" value="jdbc:mysql://localhost:3306/acd_shop_db?useSSL=false&amp;serverTimezone=UTC"/>
<property name="jakarta.persistence.jdbc.user" value="root"/>
<property name="jakarta.persistence.jdbc.password" value=""/>
```

## 📋 Menú Principal

Una vez que el programa se ejecute, verás:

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

**Opción 4** es la funcionalidad principal del proyecto que permite:
- Buscar una orden por número
- Ver detalles de la orden y dirección actual
- Cambiar la dirección de envío (existente o crear nueva)
- Guardar los cambios automáticamente

## 🐛 Solución de Problemas

### Error: "Cannot connect to database"
- Verifica que MySQL esté ejecutándose
- Verifica el puerto (3306)
- Verifica usuario y contraseña en `persistence.xml`

### Error: "Class not found"
- Ejecuta `mvn clean compile` para recompilar
- Verifica que todas las dependencias se descargaron

### Error: "Port 3306 in use"
- Otro servicio está usando el puerto MySQL
- Cambia el puerto en `persistence.xml` o detén el otro servicio

## 📚 Estructura del Proyecto

```
javaFrom_Db/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── es/fempa/acd/
│   │   │       ├── Main.java           ← PUNTO DE ENTRADA
│   │   │       ├── Dao/                ← Capa de acceso a datos
│   │   │       ├── entities/           ← Entidades JPA
│   │   │       └── service/            ← Capa de servicios (NUEVA)
│   │   └── resources/
│   │       └── META-INF/
│   │           └── persistence.xml     ← Configuración DB
│   └── test/
├── pom.xml                              ← Configuración Maven
└── run.ps1                              ← Script de ejecución
```

## ✅ Servicios Implementados

- **CustomerService**: Gestión de clientes con validaciones
- **AddressesService**: Gestión de direcciones con reglas de negocio
- **OrderService**: Gestión de órdenes y cambio de direcciones

Consulta `SERVICE_LAYER_README.md` para más detalles sobre los servicios.
