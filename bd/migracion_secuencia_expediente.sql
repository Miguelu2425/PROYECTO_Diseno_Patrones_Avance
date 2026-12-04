-- ============================================================
-- Script de Migracion Independiente y No Destructivo
-- Base de datos : Municipalidad
-- Archivo       : bd/migracion_secuencia_expediente.sql
-- Proposito     : Corrige dbo.sp_RegistrarTramite para calcular el correlativo
--                 mediante MAX() por anio en lugar de COUNT(*) + 1, evitando
--                 colisiones de clave UNIQUE tras operaciones sp_EliminarTramite.
-- Seguridad     : NO elimina tablas ni modifica ni borra datos existentes.
-- ============================================================

USE Municipalidad;
GO

IF OBJECT_ID('dbo.Expediente', 'U') IS NULL
BEGIN
    RAISERROR('La tabla dbo.Expediente no existe. Ejecute primero bd/script_municipalidad.sql.', 16, 1);
    RETURN;
END
GO

IF OBJECT_ID('dbo.sp_RegistrarTramite', 'P') IS NULL
BEGIN
    RAISERROR('El procedimiento dbo.sp_RegistrarTramite no existe. Ejecute primero bd/script_municipalidad.sql.', 16, 1);
    RETURN;
END
GO

ALTER PROCEDURE dbo.sp_RegistrarTramite
    @dni          CHAR(8),
    @nombre       VARCHAR(120),
    @correo       VARCHAR(120),
    @tipo_tramite VARCHAR(50)
AS
BEGIN
    SET NOCOUNT ON;
    DECLARE @id_ciudadano    INT;
    DECLARE @id_tipo_tramite INT;
    DECLARE @codigo          VARCHAR(20);
    DECLARE @id_expediente   INT;
    DECLARE @secuencia       INT;
    DECLARE @anio_actual     VARCHAR(4);
    DECLARE @prefijo         VARCHAR(10);

    BEGIN TRY
        BEGIN TRAN;

        -- Resolver o crear ciudadano
        SELECT @id_ciudadano = id_ciudadano FROM Ciudadano WHERE dni = @dni;
        IF @id_ciudadano IS NULL
        BEGIN
            INSERT INTO Ciudadano (dni, nombre, correo)
            VALUES (@dni, @nombre, @correo);
            SET @id_ciudadano = SCOPE_IDENTITY();
        END
        ELSE
        BEGIN
            UPDATE Ciudadano
            SET nombre = @nombre, correo = @correo
            WHERE id_ciudadano = @id_ciudadano;
        END

        -- Resolver tipo de tramite
        SELECT @id_tipo_tramite = id_tipo_tramite FROM TipoTramite WHERE nombre = @tipo_tramite;
        IF @id_tipo_tramite IS NULL
            RAISERROR('Tipo de tramite no encontrado: %s', 16, 1, @tipo_tramite);

        -- Calcular correlativo seguro por maximo anual con bloqueo exclusivo de lectura
        SET @anio_actual = CAST(YEAR(GETDATE()) AS VARCHAR(4));
        SET @prefijo     = 'EXP-' + @anio_actual + '-';

        SELECT @secuencia = ISNULL(MAX(TRY_CAST(SUBSTRING(codigo, LEN(@prefijo) + 1, 10) AS INT)), 0) + 1
        FROM Expediente WITH (UPDLOCK, HOLDLOCK)
        WHERE codigo LIKE @prefijo + '%';

        SET @codigo = @prefijo + CASE
            WHEN @secuencia < 10000 THEN RIGHT('0000' + CAST(@secuencia AS VARCHAR(10)), 4)
            ELSE CAST(@secuencia AS VARCHAR(10))
        END;

        INSERT INTO Expediente (codigo, id_ciudadano, id_tipo_tramite, estado)
        VALUES (@codigo, @id_ciudadano, @id_tipo_tramite, 'En Revision');
        SET @id_expediente = SCOPE_IDENTITY();

        INSERT INTO HistorialEstado (id_expediente, estado_anterior, estado_nuevo)
        VALUES (@id_expediente, NULL, 'En Revision');

        COMMIT TRAN;

        SELECT e.id_expediente, e.codigo, c.dni, c.nombre AS ciudadano,
               c.correo AS correo,
               t.nombre AS tipo_tramite, e.estado, e.fecha_registro
        FROM  Expediente  e
        JOIN  Ciudadano   c ON c.id_ciudadano    = e.id_ciudadano
        JOIN  TipoTramite t ON t.id_tipo_tramite = e.id_tipo_tramite
        WHERE e.id_expediente = @id_expediente;

    END TRY
    BEGIN CATCH
        IF @@TRANCOUNT > 0 ROLLBACK TRAN;
        DECLARE @msg   NVARCHAR(500) = ERROR_MESSAGE();
        DECLARE @sev   INT           = ERROR_SEVERITY();
        DECLARE @state INT           = ERROR_STATE();
        RAISERROR(@msg, @sev, @state);
    END CATCH
END
GO

-- Verificacion de solo lectura tras la migracion
SELECT name AS procedimiento_actualizado, modify_date AS fecha_modificacion
FROM sys.procedures
WHERE name = 'sp_RegistrarTramite';
GO
