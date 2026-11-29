/*
 MERCADITO MUNICIPAL - 02
 Esquema desde cero. Ejecutar después de 01_CREAR_BASE_DE_DATOS.sql.
*/
USE Mercadito_Municipal;
GO

IF OBJECT_ID('dbo.categorias','U') IS NULL
CREATE TABLE dbo.categorias(
 id_categoria INT IDENTITY(1,1) PRIMARY KEY,
 nombre VARCHAR(80) NOT NULL UNIQUE,
 descripcion VARCHAR(250) NULL,
 activo BIT NOT NULL CONSTRAINT DF_categorias_activo DEFAULT 1
);
GO

IF OBJECT_ID('dbo.tiendas','U') IS NULL
CREATE TABLE dbo.tiendas(
 id_tienda INT IDENTITY(1,1) PRIMARY KEY,
 nombre VARCHAR(100) NOT NULL UNIQUE,
 descripcion VARCHAR(255) NULL,
 direccion VARCHAR(200) NULL,
 activo BIT NOT NULL CONSTRAINT DF_tiendas_activo DEFAULT 1
);
GO

IF OBJECT_ID('dbo.productos','U') IS NULL
CREATE TABLE dbo.productos(
 id_producto INT IDENTITY(1,1) PRIMARY KEY,
 codigo_barras VARCHAR(50) NOT NULL UNIQUE,
 nombre VARCHAR(150) NOT NULL,
 descripcion VARCHAR(MAX) NULL,
 precio_venta DECIMAL(10,2) NOT NULL,
 stock_actual INT NOT NULL CONSTRAINT DF_productos_stock DEFAULT 0,
 stock_minimo INT NOT NULL CONSTRAINT DF_productos_minimo DEFAULT 5,
 id_categoria INT NOT NULL,
 id_tienda INT NULL,
 activo BIT NOT NULL CONSTRAINT DF_productos_activo DEFAULT 1,
 fecha_registro DATETIME2 NOT NULL CONSTRAINT DF_productos_fecha DEFAULT SYSDATETIME(),
 CONSTRAINT CK_productos_precio CHECK(precio_venta>0),
 CONSTRAINT CK_productos_stock CHECK(stock_actual>=0),
 CONSTRAINT CK_productos_minimo CHECK(stock_minimo>=0),
 CONSTRAINT FK_productos_categoria FOREIGN KEY(id_categoria) REFERENCES dbo.categorias(id_categoria),
 CONSTRAINT FK_productos_tienda FOREIGN KEY(id_tienda) REFERENCES dbo.tiendas(id_tienda)
);
GO

IF OBJECT_ID('dbo.usuarios_app','U') IS NULL
CREATE TABLE dbo.usuarios_app(
 id_usuario INT IDENTITY(1,1) PRIMARY KEY,
 nombre_completo VARCHAR(120) NOT NULL,
 usuario VARCHAR(60) NOT NULL UNIQUE,
 password_hash VARBINARY(32) NOT NULL,
 password_salt VARBINARY(16) NOT NULL,
 rol VARCHAR(20) NOT NULL,
 dni VARCHAR(8) NULL,
 correo VARCHAR(150) NULL,
 id_tienda INT NULL,
 activo BIT NOT NULL CONSTRAINT DF_usuarios_activo DEFAULT 1,
 fecha_registro DATETIME2 NOT NULL CONSTRAINT DF_usuarios_fecha DEFAULT SYSDATETIME(),
 CONSTRAINT CK_usuarios_rol CHECK(rol IN('CLIENTE','ADMIN')),
 CONSTRAINT CK_usuarios_dni CHECK(dni IS NULL OR LEN(dni)=8),
 CONSTRAINT FK_usuarios_tienda FOREIGN KEY(id_tienda) REFERENCES dbo.tiendas(id_tienda)
);
GO

IF OBJECT_ID('dbo.Pedido','U') IS NULL
CREATE TABLE dbo.Pedido(
 id_pedido INT IDENTITY(1,1) PRIMARY KEY,
 nombre_cliente VARCHAR(100) NOT NULL,
 dni_cliente VARCHAR(8) NOT NULL,
 producto VARCHAR(120) NULL,
 cantidad INT NOT NULL CONSTRAINT DF_Pedido_cantidad DEFAULT 1,
 precio_unitario DECIMAL(10,2) NOT NULL CONSTRAINT DF_Pedido_precio DEFAULT 0,
 total DECIMAL(10,2) NOT NULL,
 fecha_pedido DATETIME2 NOT NULL CONSTRAINT DF_Pedido_fecha DEFAULT SYSDATETIME(),
 estado VARCHAR(30) NOT NULL CONSTRAINT DF_Pedido_estado DEFAULT 'Pendiente',
 tipo_pedido VARCHAR(20) NOT NULL,
 direccion_entrega VARCHAR(200) NULL,
 costo_envio DECIMAL(10,2) NOT NULL CONSTRAINT DF_Pedido_envio DEFAULT 0,
 id_usuario INT NULL,
 CONSTRAINT CK_Pedido_dni CHECK(LEN(dni_cliente)=8),
 CONSTRAINT CK_Pedido_cantidad CHECK(cantidad>0),
 CONSTRAINT CK_Pedido_total CHECK(total>0),
 CONSTRAINT CK_Pedido_tipo CHECK(tipo_pedido IN('TIENDA','DELIVERY')),
 CONSTRAINT CK_Pedido_envio CHECK(costo_envio>=0),
 CONSTRAINT FK_Pedido_usuario FOREIGN KEY(id_usuario) REFERENCES dbo.usuarios_app(id_usuario)
);
GO

IF OBJECT_ID('dbo.DetallePedido','U') IS NULL
CREATE TABLE dbo.DetallePedido(
 id_detalle INT IDENTITY(1,1) PRIMARY KEY,
 id_pedido INT NOT NULL,
 id_producto INT NOT NULL,
 cantidad INT NOT NULL,
 precio_unitario DECIMAL(10,2) NOT NULL,
 subtotal DECIMAL(10,2) NOT NULL,
 CONSTRAINT FK_DetallePedido_Pedido FOREIGN KEY(id_pedido) REFERENCES dbo.Pedido(id_pedido),
 CONSTRAINT FK_DetallePedido_Producto FOREIGN KEY(id_producto) REFERENCES dbo.productos(id_producto),
 CONSTRAINT CK_DetallePedido_cantidad CHECK(cantidad>0),
 CONSTRAINT CK_DetallePedido_subtotal CHECK(subtotal>0)
);
GO

IF OBJECT_ID('dbo.Pago','U') IS NULL
CREATE TABLE dbo.Pago(
 id_pago INT IDENTITY(1,1) PRIMARY KEY,
 id_pedido INT NOT NULL,
 metodo_pago VARCHAR(20) NOT NULL,
 monto DECIMAL(10,2) NOT NULL,
 estado_pago VARCHAR(20) NOT NULL,
 codigo_operacion VARCHAR(40) NOT NULL,
 observacion VARCHAR(250) NULL,
 fecha_pago DATETIME2 NOT NULL CONSTRAINT DF_Pago_fecha DEFAULT SYSDATETIME(),
 CONSTRAINT FK_Pago_Pedido FOREIGN KEY(id_pedido) REFERENCES dbo.Pedido(id_pedido),
 CONSTRAINT CK_Pago_metodo CHECK(metodo_pago IN('EFECTIVO','YAPE','TARJETA')),
 CONSTRAINT CK_Pago_monto CHECK(monto>0),
 CONSTRAINT CK_Pago_estado CHECK(estado_pago IN('PENDIENTE','APROBADO','RECHAZADO'))
);
GO

CREATE INDEX IX_Pedido_fecha ON dbo.Pedido(fecha_pedido DESC);
CREATE INDEX IX_Pedido_dni ON dbo.Pedido(dni_cliente);
CREATE INDEX IX_DetallePedido_pedido ON dbo.DetallePedido(id_pedido);
GO
