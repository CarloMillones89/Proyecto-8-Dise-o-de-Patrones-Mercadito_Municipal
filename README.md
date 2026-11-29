# MERCADITO MUNICIPAL — Proyecto integrado

Aplicación de escritorio Java Swing que simula una tienda web para un mercado municipal. Incluye inicio de sesión por rol, catálogo, carrito, compra, delivery/recojo, registro de pago simulado y panel administrativo de pedidos.

## 1. Requisitos
- Apache NetBeans 17 o superior.
- JDK 17 o superior.
- Microsoft SQL Server.
- Microsoft JDBC Driver for SQL Server compatible con el JDK (archivo `mssql-jdbc.jar`).
- SQL Server Authentication o Windows Integrated Authentication configurada.

## 2. Crear la base desde cero
Ejecutar en SQL Server Management Studio, en este orden:
1. `SQL_SCRIPTS_DESDE_CERO/01_CREAR_BASE_DE_DATOS.sql`
2. `SQL_SCRIPTS_DESDE_CERO/02_TABLAS_Y_RELACIONES.sql`
3. `SQL_SCRIPTS_DESDE_CERO/03_PROCEDIMIENTOS_ALMACENADOS.sql`
4. `SQL_SCRIPTS_DESDE_CERO/04_DATOS_DE_PRUEBA.sql`
5. `SQL_SCRIPTS_DESDE_CERO/05_USUARIOS_PAGOS_Y_CONSULTAS.sql`

Los scripts son idempotentes en creación de tablas y datos de muestra; los procedimientos usan `CREATE OR ALTER`.

## 3. Usuarios de demostración
- Cliente: `cliente.demo` / `Cliente123!`
- Administrador: `admin.demo` / `Admin123!`

Las contraseñas demo se almacenan como hash SHA-256 con salt aleatorio. Es una implementación académica de demostración, no una recomendación para un sistema comercial de producción.

## 4. Configurar SQL Server
Editar `src/Controller/ConexionSQLServer.java` o establecer propiedades de JVM:
- `-Ddb.server=localhost`
- `-Ddb.instance=SQLEXPRESS`
- `-Ddb.name=Mercadito_Municipal`
- `-Ddb.user=usuario_sql`
- `-Ddb.password=clave_sql`

Si se usan credenciales SQL, completar `db.user` y `db.password`. Si se usa autenticación integrada de Windows, dejar `db.user` vacío y configurar el driver nativo de autenticación de Microsoft JDBC en el equipo.

Copiar el archivo JDBC `mssql-jdbc.jar` dentro de `Mercado_Municipal/lib/` y agregarlo a Libraries del proyecto en NetBeans. El controlador no se redistribuye dentro de este ZIP.

## 5. Ejecutar
Abrir la carpeta `Mercado_Municipal` como proyecto Java con Ant en NetBeans y ejecutar `Vista.Main`.

## 6. Flujo de demostración
1. Iniciar sesión como `cliente.demo`.
2. Buscar productos y agregarlos al carrito.
3. Continuar con la compra, ingresar DNI y elegir recojo o delivery.
4. Elegir efectivo, Yape o tarjeta. La aprobación es simulada y queda registrada en `dbo.Pago`.
5. Cerrar sesión.
6. Iniciar sesión como `admin.demo`.
7. Revisar el pedido en el panel administrativo y cambiar su estado.
8. Verificar en SQL Server las tablas `Pedido`, `DetallePedido` y `Pago`.

## 7. Patrones que conserva el proyecto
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
- Decorator y Composite: revisar sus implementaciones complementarias y completar evidencias en el informe según la versión entregada por el equipo.

## 8. Nota de integración y límites
Este ZIP integra el flujo principal de login, catálogo, carrito, compra, registro de pago y panel de pedidos. Los pagos son simulados: no se conecta con bancos, Yape ni pasarelas reales. La aplicación requiere ejecutar los scripts y configurar el driver SQL Server antes de abrirla. No se puede verificar la conexión a tu servidor local desde este entorno.


## Conexión SQL Server de tu equipo

El proyecto queda configurado por defecto para `DESKTOP-3CC4J98\SQLEXPRESS`, base `Mercadito_Municipal` y autenticación de Windows. Agrega `mssql-jdbc.jar` en `lib` y la DLL nativa `mssql-jdbc_auth-<versión>-x64.dll` requerida por el driver para habilitar `integratedSecurity=true`. Consulta `lib/LEER_AQUI.txt`.
