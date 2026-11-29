/*
 MERCADITO MUNICIPAL - 05
 Funciones complementarias de usuarios, pagos y consulta de detalle.
 Ejecutar después de los scripts 01 a 04.
*/
USE Mercadito_Municipal;
GO

CREATE OR ALTER PROCEDURE dbo.sp_registrar_usuario
 @nombre_completo VARCHAR(120), @usuario VARCHAR(60), @contrasena VARCHAR(200),
 @rol VARCHAR(20), @dni VARCHAR(8)=NULL, @correo VARCHAR(150)=NULL, @id_tienda INT=NULL
AS
BEGIN
 SET NOCOUNT ON;
 SET @rol=UPPER(LTRIM(RTRIM(@rol)));
 IF NULLIF(LTRIM(RTRIM(@nombre_completo)),'') IS NULL THROW 53001,'Nombre obligatorio.',1;
 IF NULLIF(LTRIM(RTRIM(@usuario)),'') IS NULL OR LEN(@contrasena)<8 THROW 53002,'Usuario y contraseña mínima de 8 caracteres obligatorios.',1;
 IF @rol NOT IN('CLIENTE','ADMIN') THROW 53003,'Rol inválido.',1;
 IF @dni IS NOT NULL AND LEN(@dni)<>8 THROW 53004,'DNI debe tener 8 caracteres.',1;
 IF EXISTS(SELECT 1 FROM dbo.usuarios_app WHERE usuario=@usuario) THROW 53005,'El usuario ya existe.',1;
 DECLARE @salt VARBINARY(16)=CRYPT_GEN_RANDOM(16);
 INSERT dbo.usuarios_app(nombre_completo,usuario,password_hash,password_salt,rol,dni,correo,id_tienda)
 VALUES(@nombre_completo,@usuario,
        HASHBYTES('SHA2_256',@salt+CONVERT(VARBINARY(MAX),@contrasena)),
        @salt,@rol,@dni,@correo,@id_tienda);
 SELECT CAST(SCOPE_IDENTITY() AS INT) id_usuario;
END;
GO

CREATE OR ALTER PROCEDURE dbo.sp_consultar_detalle_pedido @id_pedido INT
AS
BEGIN
 SET NOCOUNT ON;
 SELECT dp.id_detalle,dp.id_pedido,p.id_producto,p.nombre,
        dp.cantidad,dp.precio_unitario,dp.subtotal
 FROM dbo.DetallePedido dp
 JOIN dbo.productos p ON p.id_producto=dp.id_producto
 WHERE dp.id_pedido=@id_pedido
 ORDER BY dp.id_detalle;
END;
GO

CREATE OR ALTER PROCEDURE dbo.sp_consultar_pagos
AS
BEGIN
 SET NOCOUNT ON;
 SELECT pg.id_pago,pg.id_pedido,pg.metodo_pago,pg.monto,pg.estado_pago,
        pg.codigo_operacion,pg.observacion,pg.fecha_pago,
        p.nombre_cliente,p.dni_cliente
 FROM dbo.Pago pg JOIN dbo.Pedido p ON p.id_pedido=pg.id_pedido
 ORDER BY pg.fecha_pago DESC;
END;
GO

CREATE OR ALTER PROCEDURE dbo.sp_actualizar_pago
 @id_pago INT,@estado_pago VARCHAR(20),@observacion VARCHAR(250)=NULL
AS
BEGIN
 SET NOCOUNT ON;
 SET @estado_pago=UPPER(LTRIM(RTRIM(@estado_pago)));
 IF @estado_pago NOT IN('PENDIENTE','APROBADO','RECHAZADO') THROW 53006,'Estado de pago inválido.',1;
 UPDATE dbo.Pago SET estado_pago=@estado_pago,
        observacion=COALESCE(@observacion,observacion)
 WHERE id_pago=@id_pago;
 IF @@ROWCOUNT=0 THROW 53007,'Pago no encontrado.',1;
END;
GO
