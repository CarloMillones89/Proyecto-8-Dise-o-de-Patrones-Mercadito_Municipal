/*
 MERCADITO MUNICIPAL
 09 - Ajustar columnas faltantes para inventario
 Ejecutar en SSMS sobre la base Mercadito_Municipal.
 No elimina tablas ni registros existentes.
*/
USE Mercadito_Municipal;
GO

/* Agregar activo si no existe */
IF COL_LENGTH('dbo.productos', 'activo') IS NULL
BEGIN
    ALTER TABLE dbo.productos
    ADD activo BIT NOT NULL
        CONSTRAINT DF_productos_activo_migracion DEFAULT (1) WITH VALUES;
END;
GO

/* Agregar stock_minimo si no existe */
IF COL_LENGTH('dbo.productos', 'stock_minimo') IS NULL
BEGIN
    ALTER TABLE dbo.productos
    ADD stock_minimo INT NOT NULL
        CONSTRAINT DF_productos_stock_minimo_migracion DEFAULT (5) WITH VALUES;
END;
GO

/* Comprobar columnas */
SELECT
    c.name AS columna,
    TYPE_NAME(c.user_type_id) AS tipo,
    c.is_nullable AS permite_null
FROM sys.columns c
WHERE c.object_id = OBJECT_ID('dbo.productos')
  AND c.name IN ('activo', 'stock_minimo', 'stock_actual')
ORDER BY c.name;
GO

/*
 IMPORTANTE:
 Después de ejecutar este archivo, vuelve a ejecutar completo:
 SQL_SCRIPTS_DESDE_CERO/08_CORREGIR_PROCEDIMIENTOS_ADMIN_STOCK.sql
 Esto recompila los procedimientos que antes fallaron.
*/
