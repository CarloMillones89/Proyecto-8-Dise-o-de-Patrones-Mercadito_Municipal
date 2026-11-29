/*
  MERCADITO MUNICIPAL - 07
  Separación de estados: estado de entrega en Pedido.estado y
  estado financiero en Pago.estado_pago.
  Ejecutar en Mercadito_Municipal desde SSMS.
*/
USE Mercadito_Municipal;
GO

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

/*
  Compatibilidad con registros antiguos:
  antes "Pago confirmado" se guardaba dentro del estado del pedido.
  Se mueve esa información al estado del pago cuando hay un pago registrado
  y se devuelve el pedido a su estado logístico inicial.
*/
BEGIN TRANSACTION;

;WITH PagosAntiguos AS (
    SELECT pg.id_pago,
           ROW_NUMBER() OVER (
               PARTITION BY pg.id_pedido
               ORDER BY pg.fecha_pago DESC, pg.id_pago DESC
           ) AS rn
    FROM dbo.Pago pg
    INNER JOIN dbo.Pedido p ON p.id_pedido = pg.id_pedido
    WHERE p.estado = 'Pago confirmado'
)
UPDATE pg
SET pg.estado_pago = 'APROBADO'
FROM dbo.Pago pg
INNER JOIN PagosAntiguos pa ON pa.id_pago = pg.id_pago
WHERE pa.rn = 1;

UPDATE dbo.Pedido
SET estado = 'Pendiente'
WHERE estado = 'Pago confirmado';

COMMIT TRANSACTION;
GO

/* Verificación */
SELECT OBJECT_ID('dbo.sp_actualizar_estado_pago_pedido', 'P')
       AS procedimiento_actualizar_pago;
GO
