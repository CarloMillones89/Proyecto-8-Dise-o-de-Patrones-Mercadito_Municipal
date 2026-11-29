/*
  MERCADITO MUNICIPAL - 08
  Corrección de procedimientos faltantes para Administración y Stock.
  Ejecutar UNA SOLA VEZ en SSMS, conectado a Mercadito_Municipal.
  Compatible con tablas productos que tengan o no la columna activo.
*/
USE Mercadito_Municipal;
GO

CREATE OR ALTER PROCEDURE dbo.sp_consultar_stock
AS
BEGIN
    SET NOCOUNT ON;
    IF COL_LENGTH('dbo.productos', 'activo') IS NOT NULL
    BEGIN
        SELECT p.id_producto, p.codigo_barras, p.nombre, p.precio_venta,
               p.stock_actual, p.stock_minimo,
               ISNULL(c.nombre, 'Sin categoría') AS categoria
        FROM dbo.productos p
        LEFT JOIN dbo.categorias c ON c.id_categoria = p.id_categoria
        WHERE p.activo = 1 ORDER BY p.nombre;
    END
    ELSE
    BEGIN
        SELECT p.id_producto, p.codigo_barras, p.nombre, p.precio_venta,
               p.stock_actual, p.stock_minimo,
               ISNULL(c.nombre, 'Sin categoría') AS categoria
        FROM dbo.productos p
        LEFT JOIN dbo.categorias c ON c.id_categoria = p.id_categoria
        ORDER BY p.nombre;
    END
END;
GO

CREATE OR ALTER PROCEDURE dbo.sp_verificar_stock @id_producto INT
AS
BEGIN
    SET NOCOUNT ON;
    IF COL_LENGTH('dbo.productos', 'activo') IS NOT NULL
    BEGIN
        SELECT p.id_producto, p.codigo_barras, p.nombre, p.precio_venta,
               p.stock_actual, p.stock_minimo,
               ISNULL(c.nombre, 'Sin categoría') AS categoria
        FROM dbo.productos p
        LEFT JOIN dbo.categorias c ON c.id_categoria = p.id_categoria
        WHERE p.id_producto=@id_producto AND p.activo=1;
    END
    ELSE
    BEGIN
        SELECT p.id_producto, p.codigo_barras, p.nombre, p.precio_venta,
               p.stock_actual, p.stock_minimo,
               ISNULL(c.nombre, 'Sin categoría') AS categoria
        FROM dbo.productos p
        LEFT JOIN dbo.categorias c ON c.id_categoria = p.id_categoria
        WHERE p.id_producto=@id_producto;
    END
END;
GO

CREATE OR ALTER PROCEDURE dbo.sp_ingresar_stock
    @id_producto INT, @cantidad INT, @precio_compra DECIMAL(10,2)
AS
BEGIN
    SET NOCOUNT ON;
    IF @cantidad<=0 OR @precio_compra<=0
        THROW 52101, 'Cantidad y precio de compra deben ser mayores que cero.', 1;
    DECLARE @filas INT=0;
    IF COL_LENGTH('dbo.productos','activo') IS NOT NULL
    BEGIN
        UPDATE dbo.productos SET stock_actual=stock_actual+@cantidad
        WHERE id_producto=@id_producto AND activo=1;
        SET @filas=@@ROWCOUNT;
    END
    ELSE
    BEGIN
        UPDATE dbo.productos SET stock_actual=stock_actual+@cantidad
        WHERE id_producto=@id_producto;
        SET @filas=@@ROWCOUNT;
    END
    IF @filas=0 THROW 52102, 'Producto no encontrado o no disponible.', 1;
END;
GO

CREATE OR ALTER PROCEDURE dbo.sp_descontar_stock
    @id_producto INT, @cantidad INT
AS
BEGIN
    SET NOCOUNT ON;
    IF @cantidad<=0 THROW 52103, 'La cantidad debe ser mayor que cero.', 1;
    DECLARE @filas INT=0;
    IF COL_LENGTH('dbo.productos','activo') IS NOT NULL
    BEGIN
        UPDATE dbo.productos WITH (UPDLOCK, ROWLOCK)
        SET stock_actual=stock_actual-@cantidad
        WHERE id_producto=@id_producto AND activo=1 AND stock_actual>=@cantidad;
        SET @filas=@@ROWCOUNT;
    END
    ELSE
    BEGIN
        UPDATE dbo.productos WITH (UPDLOCK, ROWLOCK)
        SET stock_actual=stock_actual-@cantidad
        WHERE id_producto=@id_producto AND stock_actual>=@cantidad;
        SET @filas=@@ROWCOUNT;
    END
    IF @filas=0 THROW 52104, 'Stock insuficiente o producto no encontrado.', 1;
END;
GO

CREATE OR ALTER PROCEDURE dbo.sp_procesar_venta_producto
    @id_producto INT, @cantidad INT
AS
BEGIN
    SET NOCOUNT ON;
    EXEC dbo.sp_descontar_stock @id_producto, @cantidad;
END;
GO

CREATE OR ALTER PROCEDURE dbo.sp_actualizar_estado_pago_pedido
    @id_pedido INT, @nuevo_estado_pago VARCHAR(20)
AS
BEGIN
    SET NOCOUNT ON;
    IF @nuevo_estado_pago NOT IN ('PENDIENTE','APROBADO','RECHAZADO')
        THROW 52105, 'Estado de pago no válido.', 1;
    DECLARE @id_pago INT;
    SELECT TOP (1) @id_pago=id_pago FROM dbo.Pago
    WHERE id_pedido=@id_pedido ORDER BY fecha_pago DESC,id_pago DESC;
    IF @id_pago IS NULL THROW 52106, 'El pedido no tiene un registro de pago.', 1;
    UPDATE dbo.Pago SET estado_pago=@nuevo_estado_pago WHERE id_pago=@id_pago;
END;
GO

SELECT nombre, CASE WHEN OBJECT_ID('dbo.'+nombre,'P') IS NULL THEN 'FALTA' ELSE 'OK' END AS resultado
FROM (VALUES ('sp_consultar_stock'),('sp_verificar_stock'),('sp_ingresar_stock'),
('sp_descontar_stock'),('sp_procesar_venta_producto'),('sp_actualizar_estado_pago_pedido')) x(nombre);
GO
