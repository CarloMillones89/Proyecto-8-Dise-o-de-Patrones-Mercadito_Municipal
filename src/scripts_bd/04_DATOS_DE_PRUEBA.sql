/*
 MERCADITO MUNICIPAL - 04
 Datos demo e inicio de sesión.
 Cliente: cliente.demo / Cliente123!
 Administrador: admin.demo / Admin123!
*/
USE Mercadito_Municipal;
GO

IF NOT EXISTS(SELECT 1 FROM dbo.categorias)
BEGIN
 INSERT dbo.categorias(nombre,descripcion) VALUES
 ('Abarrotes','Productos de primera necesidad'),
 ('Frutas y verduras','Productos frescos'),
 ('Lácteos','Leche y derivados'),
 ('Bebidas','Bebidas y refrescos');
END;
GO

IF NOT EXISTS(SELECT 1 FROM dbo.tiendas)
BEGIN
 INSERT dbo.tiendas(nombre,descripcion,direccion) VALUES
 ('Bodega Central','Tienda de productos de primera necesidad','Mercado Municipal'),
 ('Mercado San José','Puesto de abarrotes y alimentos','Mercado Municipal'),
 ('Tienda El Ahorro','Productos de consumo diario','Mercado Municipal');
END;
GO

IF NOT EXISTS(SELECT 1 FROM dbo.productos)
BEGIN
 INSERT dbo.productos(codigo_barras,nombre,descripcion,precio_venta,stock_actual,stock_minimo,id_categoria,id_tienda)
 SELECT '775000000001','Arroz extra 1 kg','Arroz extra seleccionado',4.50,80,10,c.id_categoria,t.id_tienda
 FROM dbo.categorias c CROSS JOIN dbo.tiendas t WHERE c.nombre='Abarrotes' AND t.nombre='Bodega Central';
 INSERT dbo.productos(codigo_barras,nombre,descripcion,precio_venta,stock_actual,stock_minimo,id_categoria,id_tienda)
 SELECT '775000000002','Azúcar rubia 1 kg','Azúcar rubia',4.20,65,10,c.id_categoria,t.id_tienda
 FROM dbo.categorias c CROSS JOIN dbo.tiendas t WHERE c.nombre='Abarrotes' AND t.nombre='Bodega Central';
 INSERT dbo.productos(codigo_barras,nombre,descripcion,precio_venta,stock_actual,stock_minimo,id_categoria,id_tienda)
 SELECT '775000000003','Leche evaporada','Lata de leche evaporada',4.80,50,8,c.id_categoria,t.id_tienda
 FROM dbo.categorias c CROSS JOIN dbo.tiendas t WHERE c.nombre='Lácteos' AND t.nombre='Mercado San José';
 INSERT dbo.productos(codigo_barras,nombre,descripcion,precio_venta,stock_actual,stock_minimo,id_categoria,id_tienda)
 SELECT '775000000004','Manzana roja 1 kg','Manzana fresca',6.90,35,5,c.id_categoria,t.id_tienda
 FROM dbo.categorias c CROSS JOIN dbo.tiendas t WHERE c.nombre='Frutas y verduras' AND t.nombre='Tienda El Ahorro';
 INSERT dbo.productos(codigo_barras,nombre,descripcion,precio_venta,stock_actual,stock_minimo,id_categoria,id_tienda)
 SELECT '775000000005','Agua mineral 625 ml','Agua sin gas',2.00,100,15,c.id_categoria,t.id_tienda
 FROM dbo.categorias c CROSS JOIN dbo.tiendas t WHERE c.nombre='Bebidas' AND t.nombre='Mercado San José';
END;
GO

IF NOT EXISTS(SELECT 1 FROM dbo.usuarios_app WHERE usuario='cliente.demo')
BEGIN
 DECLARE @saltC VARBINARY(16)=CRYPT_GEN_RANDOM(16);
 INSERT dbo.usuarios_app(nombre_completo,usuario,password_hash,password_salt,rol,dni,correo)
 VALUES('Cliente de Demostración','cliente.demo',
 HASHBYTES('SHA2_256',@saltC+CONVERT(VARBINARY(MAX),'Cliente123!')),@saltC,
 'CLIENTE','00000001','cliente@mercadito.local');
END;
GO
IF NOT EXISTS(SELECT 1 FROM dbo.usuarios_app WHERE usuario='admin.demo')
BEGIN
 DECLARE @saltA VARBINARY(16)=CRYPT_GEN_RANDOM(16);
 INSERT dbo.usuarios_app(nombre_completo,usuario,password_hash,password_salt,rol,correo)
 VALUES('Administrador de Demostración','admin.demo',
 HASHBYTES('SHA2_256',@saltA+CONVERT(VARBINARY(MAX),'Admin123!')),@saltA,
 'ADMIN','admin@mercadito.local');
END;
GO

SELECT 'Categorias' entidad,COUNT(*) cantidad FROM dbo.categorias
UNION ALL SELECT 'Tiendas',COUNT(*) FROM dbo.tiendas
UNION ALL SELECT 'Productos',COUNT(*) FROM dbo.productos
UNION ALL SELECT 'Usuarios',COUNT(*) FROM dbo.usuarios_app;
GO
