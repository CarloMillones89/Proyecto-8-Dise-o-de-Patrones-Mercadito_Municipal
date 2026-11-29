/*
 MERCADITO MUNICIPAL - 03
 Procedimientos usados por DAO y pantallas.
*/
USE Mercadito_Municipal;
GO

CREATE OR ALTER PROCEDURE dbo.sp_consultar_productos_disponibles
AS
BEGIN
 SET NOCOUNT ON;
 SELECT p.id_producto,p.codigo_barras,p.nombre,p.precio_venta,p.stock_actual,
        c.nombre AS categoria,t.nombre AS tienda
 FROM dbo.productos p
 INNER JOIN dbo.categorias c ON c.id_categoria=p.id_categoria
 LEFT JOIN dbo.tiendas t ON t.id_tienda=p.id_tienda
 WHERE p.activo=1 AND p.stock_actual>0
 ORDER BY p.nombre;
END;
GO

CREATE OR ALTER PROCEDURE dbo.sp_registrar_producto
 @p_codigo_barras VARCHAR(50),@p_nombre VARCHAR(150),@p_descripcion VARCHAR(MAX),
 @p_precio_venta DECIMAL(10,2),@p_id_categoria INT,@p_id_tienda INT
AS
BEGIN
 SET NOCOUNT ON;
 IF @p_precio_venta<=0 THROW 52001,'El precio debe ser mayor que cero.',1;
 INSERT dbo.productos(codigo_barras,nombre,descripcion,precio_venta,stock_actual,id_categoria,id_tienda)
 VALUES(@p_codigo_barras,@p_nombre,@p_descripcion,@p_precio_venta,0,@p_id_categoria,@p_id_tienda);
 SELECT CAST(SCOPE_IDENTITY() AS INT) id_producto;
END;
GO

CREATE OR ALTER PROCEDURE dbo.sp_ingresar_stock
 @id_producto INT,@cantidad INT,@precio_compra DECIMAL(10,2)
AS
BEGIN
 SET NOCOUNT ON;
 IF @cantidad<=0 OR @precio_compra<=0 THROW 52002,'Cantidad y precio de compra deben ser positivos.',1;
 UPDATE dbo.productos SET stock_actual=stock_actual+@cantidad WHERE id_producto=@id_producto AND activo=1;
 IF @@ROWCOUNT=0 THROW 52003,'Producto no encontrado o inactivo.',1;
END;
GO

CREATE OR ALTER PROCEDURE dbo.sp_descontar_stock
 @id_producto INT,@cantidad INT
AS
BEGIN
 SET NOCOUNT ON;
 IF @cantidad<=0 THROW 52004,'Cantidad inválida.',1;
 UPDATE dbo.productos WITH(UPDLOCK,ROWLOCK)
 SET stock_actual=stock_actual-@cantidad
 WHERE id_producto=@id_producto AND activo=1 AND stock_actual>=@cantidad;
 IF @@ROWCOUNT=0 THROW 52005,'Stock insuficiente o producto no disponible.',1;
END;
GO

CREATE OR ALTER PROCEDURE dbo.sp_procesar_venta_producto
 @id_producto INT,@cantidad INT
AS
BEGIN
 SET NOCOUNT ON;
 EXEC dbo.sp_descontar_stock @id_producto,@cantidad;
END;
GO

CREATE OR ALTER PROCEDURE dbo.sp_verificar_stock @id_producto INT
AS
BEGIN
 SET NOCOUNT ON;
 SELECT p.id_producto,p.codigo_barras,p.nombre,p.precio_venta,p.stock_actual,p.stock_minimo,c.nombre categoria
 FROM dbo.productos p JOIN dbo.categorias c ON c.id_categoria=p.id_categoria
 WHERE p.id_producto=@id_producto;
END;
GO

CREATE OR ALTER PROCEDURE dbo.sp_consultar_stock
AS
BEGIN
 SET NOCOUNT ON;
 SELECT p.id_producto,p.codigo_barras,p.nombre,p.precio_venta,p.stock_actual,p.stock_minimo,c.nombre categoria
 FROM dbo.productos p JOIN dbo.categorias c ON c.id_categoria=p.id_categoria
 WHERE p.activo=1 ORDER BY p.nombre;
END;
GO

CREATE OR ALTER PROCEDURE dbo.sp_registrar_pedido
 @nombre_cliente VARCHAR(100),@dni_cliente VARCHAR(8),@producto VARCHAR(120),
 @cantidad INT,@precio_unitario DECIMAL(10,2),@tipo_pedido VARCHAR(20),
 @direccion_entrega VARCHAR(200)=NULL,@costo_envio DECIMAL(10,2)=0
AS
BEGIN
 SET NOCOUNT ON;
 IF LEN(@dni_cliente)<>8 OR @cantidad<=0 OR @precio_unitario<=0 THROW 52006,'Datos de pedido inválidos.',1;
 IF @tipo_pedido='DELIVERY' AND NULLIF(LTRIM(RTRIM(@direccion_entrega)),'') IS NULL
  THROW 52007,'La dirección es obligatoria para delivery.',1;
 INSERT dbo.Pedido(nombre_cliente,dni_cliente,producto,cantidad,precio_unitario,total,estado,tipo_pedido,direccion_entrega,costo_envio)
 VALUES(@nombre_cliente,@dni_cliente,@producto,@cantidad,@precio_unitario,
        (@cantidad*@precio_unitario)+@costo_envio,'Pendiente',@tipo_pedido,
        CASE WHEN @tipo_pedido='DELIVERY' THEN @direccion_entrega ELSE NULL END,
        CASE WHEN @tipo_pedido='DELIVERY' THEN @costo_envio ELSE 0 END);
 SELECT CAST(SCOPE_IDENTITY() AS INT) id_pedido;
END;
GO

CREATE OR ALTER PROCEDURE dbo.sp_consultar_pedidos
AS
BEGIN
 SET NOCOUNT ON;
 SELECT * FROM dbo.Pedido ORDER BY fecha_pedido DESC;
END;
GO

CREATE OR ALTER PROCEDURE dbo.sp_consultar_pedido_por_dni @dni_cliente VARCHAR(8)
AS
BEGIN
 SET NOCOUNT ON;
 SELECT * FROM dbo.Pedido WHERE dni_cliente=@dni_cliente ORDER BY fecha_pedido DESC;
END;
GO

CREATE OR ALTER PROCEDURE dbo.sp_actualizar_estado @id_pedido INT,@nuevo_estado VARCHAR(30)
AS
BEGIN
 SET NOCOUNT ON;
 EXEC dbo.sp_actualizar_estado_pedido @id_pedido,@nuevo_estado;
END;
GO

CREATE OR ALTER PROCEDURE dbo.sp_actualizar_estado_pedido @id_pedido INT,@nuevo_estado VARCHAR(30)
AS
BEGIN
 SET NOCOUNT ON;
 IF @nuevo_estado NOT IN('Pendiente','Preparando','Listo para recoger','En camino','Enviado','Entregado','Cancelado')
  THROW 52008,'Estado de pedido no válido.',1;
 UPDATE dbo.Pedido SET estado=@nuevo_estado WHERE id_pedido=@id_pedido;
 IF @@ROWCOUNT=0 THROW 52009,'Pedido no encontrado.',1;
END;
GO

CREATE OR ALTER PROCEDURE dbo.sp_registrar_pago_simulado
 @id_pedido INT,@metodo_pago VARCHAR(20),@monto DECIMAL(10,2),@estado_pago VARCHAR(20),
 @codigo_operacion VARCHAR(40),@observacion VARCHAR(250)=NULL
AS
BEGIN
 SET NOCOUNT ON;
 INSERT dbo.Pago(id_pedido,metodo_pago,monto,estado_pago,codigo_operacion,observacion)
 VALUES(@id_pedido,@metodo_pago,@monto,@estado_pago,@codigo_operacion,@observacion);
 SELECT CAST(SCOPE_IDENTITY() AS INT) id_pago;
END;
GO


/*
  Actualización independiente del estado del pago.
  No modifica el estado logístico/entrega almacenado en dbo.Pedido.estado.
*/
CREATE OR ALTER PROCEDURE dbo.sp_actualizar_estado_pago_pedido
    @id_pedido INT,
    @nuevo_estado_pago VARCHAR(20)
AS
BEGIN
    SET NOCOUNT ON;

    IF @nuevo_estado_pago NOT IN ('PENDIENTE', 'APROBADO', 'RECHAZADO')
        THROW 52010, 'Estado de pago no válido.', 1;

    DECLARE @id_pago INT;

    SELECT TOP 1 @id_pago = id_pago
    FROM dbo.Pago
    WHERE id_pedido = @id_pedido
    ORDER BY fecha_pago DESC, id_pago DESC;

    IF @id_pago IS NULL
        THROW 52011, 'El pedido no tiene un registro de pago.', 1;

    UPDATE dbo.Pago
    SET estado_pago = @nuevo_estado_pago
    WHERE id_pago = @id_pago;
END;
GO
