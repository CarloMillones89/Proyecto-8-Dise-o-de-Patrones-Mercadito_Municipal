/*
 MERCADITO MUNICIPAL - 01
 Ejecutar conectado al servidor SQL Server (no dentro de otra transacción).
*/
IF DB_ID(N'Mercadito_Municipal') IS NULL
BEGIN
    CREATE DATABASE Mercadito_Municipal;
END;
GO
USE Mercadito_Municipal;
GO
