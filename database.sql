IF DB_ID(N'GameDB') IS NULL CREATE DATABASE GameDB;
GO
USE GameDB;
GO
IF OBJECT_ID(N'dbo.Games', N'U') IS NULL
BEGIN
 CREATE TABLE dbo.Games (
 ID INT IDENTITY(1,1) PRIMARY KEY,
 Title NVARCHAR(100) NOT NULL,
 Genre NVARCHAR(50) NOT NULL,
 Platform NVARCHAR(50) NOT NULL,
 ReleaseYear INT NOT NULL CHECK (ReleaseYear BETWEEN 1950 AND 2100),
 Price DECIMAL(10,2) NOT NULL CHECK (Price >= 0));
 INSERT INTO dbo.Games (Title, Genre, Platform, ReleaseYear, Price) VALUES
 (N'Minecraft',N'Sandbox',N'PC',2011,29.99),
 (N'The Sims 4',N'Simulation',N'PC',2014,0.00),
 (N'Forza Horizon 5',N'Racing',N'Xbox',2021,59.99),
 (N'Hogwarts Legacy',N'RPG',N'PS5',2023,69.99);
END;
GO
SELECT * FROM dbo.Games;
