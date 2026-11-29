# MERCADITO MUNICIPAL — Proyecto integrado

Aplicación de escritorio Java Swing que simula una tienda para un mercado municipal. Incluye inicio de sesión por rol, catálogo de productos, carrito, compra, delivery/recojo, registro de pago simulado y panel administrativo.

El panel de administración contiene tres secciones:
- **Pedidos:** consulta de pedidos y gestión separada del estado de entrega y del estado del pago.
- **Inventario:** consulta de stock, verificación por producto, ingreso y retiro de stock.
- **Reportes:** indicadores de pedidos, pagos e inventario.

---

## 1. Requisitos

- Apache NetBeans 17 o superior.
- JDK 17 o superior (el proyecto también puede ejecutarse con JDK 23).
- Microsoft SQL Server y SQL Server Management Studio (SSMS).
- Microsoft JDBC Driver for SQL Server compatible con la versión de Java.
- Para autenticación de Windows: DLL nativa `mssql-jdbc_auth` de la misma versión del driver y de la misma arquitectura que la JVM (normalmente x64).

## 2. Crear la base de datos desde cero

Abrir SQL Server Management Studio y ejecutar los scripts en el siguiente orden. Los archivos están dentro de `SQL_SCRIPTS_DESDE_CERO/`.

1. `01_CREAR_BASE_DE_DATOS.sql`
2. `02_TABLAS_Y_RELACIONES.sql`
3. `03_PROCEDIMIENTOS_ALMACENADOS.sql`
4. `04_DATOS_DE_PRUEBA.sql`
5. `05_USUARIOS_PAGOS_Y_CONSULTAS.sql`
6. `09_AJUSTAR_COLUMNAS_PRODUCTOS.sql`
7. `08_CORREGIR_PROCEDIMIENTOS_ADMIN_STOCK.sql`
8. `07_ESTADOS_PEDIDO_Y_PAGO.sql`

**Importante sobre el orden:** los pasos 6 y 7 agregan las columnas `activo` y `stock_minimo` que utiliza el inventario, y después crean/actualizan los procedimientos almacenados de stock. No ejecutar el paso 7 antes del paso 6.

El script `06_DIAGNOSTICO_COMPRA.sql`, si está incluido en la carpeta, es opcional: sirve para revisar las tablas y columnas relacionadas con la compra. No reemplaza los scripts anteriores.

Los scripts principales utilizan `CREATE OR ALTER` o comprobaciones de existencia donde corresponde. Aun así, se recomienda hacer una copia de seguridad si la base ya contiene información importante antes de ejecutar scripts de actualización.

## 3. Si la base de datos YA existe

**No vuelvas a ejecutar los scripts 01 a 05** sobre una base que ya tiene pedidos, productos y usuarios, salvo que sepas que necesitas recrear o completar esa estructura.

Para la base existente que ya se está utilizando en el equipo, ejecutar en SSMS, en este orden:

1. `09_AJUSTAR_COLUMNAS_PRODUCTOS.sql`
2. `08_CORREGIR_PROCEDIMIENTOS_ADMIN_STOCK.sql`
3. `07_ESTADOS_PEDIDO_Y_PAGO.sql`

Después de ejecutarlos, comprobar que existan estos procedimientos:

- `dbo.sp_consultar_stock`
- `dbo.sp_verificar_stock`
- `dbo.sp_ingresar_stock`
- `dbo.sp_descontar_stock`
- `dbo.sp_procesar_venta_producto`
- `dbo.sp_actualizar_estado_pago_pedido`

El script 09 agrega, si no existen, las columnas:
- `productos.activo`, con valor inicial `1`.
- `productos.stock_minimo`, con valor inicial `5`.

No elimina productos ni modifica las cantidades existentes de `stock_actual`.

## 4. Usuarios de demostración

- Cliente: `cliente.demo` / `Cliente123!`
- Administrador: `admin.demo` / `Admin123!`

Las contraseñas de demostración se almacenan como hash SHA-256 con salt. Es una implementación académica y no una recomendación para un sistema comercial de producción.

## 5. Configurar la conexión con SQL Server

La conexión predeterminada del equipo está configurada para:

- Servidor: `DESKTOP-3CC4J98\\SQLEXPRESS`
- Base de datos: `Mercadito_Municipal`
- Autenticación: Windows (integrada).

La configuración se encuentra en `src/Controller/ConexionSQLServer.java`. También puede ajustarse mediante propiedades de JVM:

- `-Ddb.server=DESKTOP-3CC4J98`
- `-Ddb.instance=SQLEXPRESS`
- `-Ddb.name=Mercadito_Municipal`
- `-Ddb.user=usuario_sql`
- `-Ddb.password=clave_sql`

Para usar autenticación de SQL Server, establecer `db.user` y `db.password` y configurar la conexión según el código del proyecto. Para autenticación integrada de Windows, dejar el usuario SQL vacío y configurar el driver nativo de Microsoft JDBC.

### Agregar el controlador JDBC

1. Descargar Microsoft JDBC Driver for SQL Server desde la página oficial de Microsoft.
2. Elegir el JAR compatible con el JDK. Por ejemplo, el controlador `mssql-jdbc-13.6.0.jre11.jar` es compatible con Java 11 o superior.
3. Copiarlo en `Mercado_Municipal/lib/` y agregarlo a **Libraries** en las propiedades del proyecto NetBeans. Si el proyecto espera el nombre `mssql-jdbc.jar`, renombrar el archivo o actualizar la referencia en las propiedades.
4. Para autenticación de Windows, localizar `mssql-jdbc_auth-<versión>-x64.dll` dentro del paquete del driver.
5. En NetBeans, abrir **Project Properties → Run → VM Options** y agregar la ruta real de la carpeta que contiene la DLL:

   `-Djava.library.path="C:\\ruta\\real\\a\\mssql-jdbc\\auth\\x64"`

La DLL debe coincidir con la versión del JAR y con la arquitectura de Java. Si no se configura, puede aparecer el mensaje de que el controlador no está configurado para autenticación integrada.

## 6. Abrir y ejecutar en NetBeans

1. Descomprimir el proyecto.
2. En NetBeans, seleccionar **File → Open Project**.
3. Abrir la carpeta `Mercado_Municipal` (no la carpeta contenedora externa).
4. Verificar que el JAR de SQL Server aparezca en **Libraries**.
5. Verificar la conexión y la autenticación descritas en la sección anterior.
6. Seleccionar **Clean and Build**.
7. Ejecutar la clase principal `Vista.Main`.

## 7. Flujo de demostración del cliente

1. Iniciar sesión con `cliente.demo`.
2. Buscar productos y agregarlos al carrito.
3. Continuar con la compra e ingresar el DNI.
4. Elegir **Recojo en tienda** o **Delivery**.
   - Recojo en tienda: costo de delivery S/ 0.00.
   - Delivery: costo fijo S/ 5.00 y dirección obligatoria.
5. Elegir el medio de pago: efectivo, Yape o tarjeta.
6. Confirmar la compra.
7. Verificar el registro en las tablas `dbo.Pedido`, `dbo.DetallePedido` y `dbo.Pago`.

Los pagos son simulados. No se conecta con bancos, Yape ni pasarelas reales.

## 8. Flujo de demostración del administrador

Iniciar sesión con `admin.demo`. La ventana administrativa presenta las pestañas **Pedidos**, **Inventario** y **Reportes**.

### Pedidos

- Consultar los pedidos registrados.
- Actualizar por separado el **estado del pedido** y el **estado del pago**.
- Estados del pedido: `Pendiente`, `Preparando`, `Listo para recoger`, `En camino`, `Entregado` y `Cancelado`.
- Estados del pago: `PENDIENTE`, `APROBADO` y `RECHAZADO`.
- Cambiar el estado del pago no debe modificar el estado de entrega, y viceversa.

### Inventario

- Actualizar la lista de productos.
- Verificar el stock de un producto por su ID.
- Ingresar stock indicando cantidad y precio de compra.
- Retirar stock.
- El stock no debe quedar negativo; el procedimiento de descuento debe rechazar cantidades superiores a las disponibles.

### Reportes

- Pulsar **Actualizar reportes** para consultar los indicadores.
- Los indicadores dependen de los pedidos, pagos y productos realmente registrados en la base de datos.
- Si el total de pagos aprobados aparece en S/ 0.00, revisar el estado de los registros en `dbo.Pago`; el reporte suma únicamente los pagos aprobados.
- Los productos con stock crítico se calculan comparando `stock_actual` con `stock_minimo`.

## 9. Patrones de diseño del proyecto

- Singleton: `DatabaseSingleton`.
- Factory: `UsuarioFactory`, `PedidoFactory`.
- Prototype: `Pedido.clone()`.
- Proxy: `ProductoDAOProxy`, `PedidoDAOProxy`.
- Facade: `CompraFacade`.
- Adapter: `PagoAdapter`.
- State: estados de stock y pedido.
- Observer: observadores del pedido.
- Command: comandos de interfaz.
- Bridge: módulo de reportes complementario recibido.
- Decorator y Composite: revisar sus implementaciones complementarias y completar las evidencias en el informe según la versión entregada por el equipo.

## 10. Solución rápida de errores frecuentes

**`No suitable driver found for jdbc:sqlserver`**
- El JAR JDBC no está agregado a Libraries o no está disponible en el classpath.
- Revisar la referencia de `mssql-jdbc.jar` en NetBeans.

**`Este controlador no está configurado para la autenticación integrada`**
- Falta la DLL `mssql-jdbc_auth` o no coincide su versión/arquitectura con el JAR y la JVM.
- Revisar `-Djava.library.path`.

**`Could not find stored procedure`**
- Verificar que se ejecutaron los scripts 07, 08 y 09 en la base `Mercadito_Municipal`, respetando el orden indicado.
- Confirmar que los procedimientos se crearon en el esquema `dbo`.

**`Invalid column name 'activo'` o `Invalid column name 'stock_minimo'`**
- Ejecutar `09_AJUSTAR_COLUMNAS_PRODUCTOS.sql` y después `08_CORREGIR_PROCEDIMIENTOS_ADMIN_STOCK.sql`.

**`Invalid column name 'id_usuario'` o error de columna `producto` al registrar una compra**
- La estructura de `Pedido` puede diferir de la que espera el código. Revisar la definición de `dbo.Pedido` y el DAO de compra antes de alterar la tabla.

**El reporte de pagos aprobados muestra S/ 0.00**
- Comprobar los valores de `dbo.Pago.estado_pago`. Solo se suman los pagos con estado `APROBADO`.

## 11. Límites de la integración

Este proyecto es una aplicación académica de demostración. Los pagos son simulados y no se conectan con servicios financieros reales. La conexión depende de la configuración local de SQL Server, el driver JDBC y, si se utiliza autenticación integrada, la DLL nativa de Microsoft. La conexión y las operaciones deben probarse en el equipo donde se ejecutará el proyecto.
