/* Diagnóstico de solo lectura para revisar las tablas usadas al comprar.
   Ejecutar en SSMS con la base Mercadito_Municipal seleccionada.
   Este script NO modifica tablas ni datos.
*/
USE Mercadito_Municipal;
GO

-- 1) Columnas reales de las tablas usadas por CompraDAO.
SELECT
    s.name AS esquema,
    t.name AS tabla,
    c.column_id,
    c.name AS columna,
    TYPE_NAME(c.user_type_id) AS tipo_dato,
    c.max_length,
    c.is_nullable,
    c.is_identity
FROM sys.tables t
JOIN sys.schemas s ON s.schema_id = t.schema_id
JOIN sys.columns c ON c.object_id = t.object_id
WHERE t.name IN ('Pedido', 'DetallePedido', 'Pago', 'productos')
ORDER BY t.name, c.column_id;
GO

-- 2) Verifica los procedimientos que usan otros módulos de inventario/catálogo.
SELECT
    p.name AS procedimiento,
    CASE WHEN p.object_id IS NULL THEN 'FALTA' ELSE 'OK' END AS estado
FROM (VALUES
    ('sp_consultar_productos_disponibles'),
    ('sp_ingresar_stock'),
    ('sp_procesar_venta_producto'),
    ('sp_descontar_stock'),
    ('sp_verificar_stock'),
    ('sp_consultar_stock')
) esperados(nombre)
LEFT JOIN sys.procedures p
    ON p.name = esperados.nombre
   AND SCHEMA_NAME(p.schema_id) = 'dbo'
ORDER BY esperados.nombre;
GO

-- 3) Restricciones y claves foráneas relevantes.
SELECT
    OBJECT_NAME(f.parent_object_id) AS tabla,
    f.name AS restriccion,
    OBJECT_NAME(f.referenced_object_id) AS tabla_referenciada
FROM sys.foreign_keys f
WHERE OBJECT_NAME(f.parent_object_id) IN ('Pedido', 'DetallePedido', 'Pago')
ORDER BY tabla, restriccion;
GO
