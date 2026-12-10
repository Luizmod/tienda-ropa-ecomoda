-- Amplía la calificación sin cambiar las reseñas existentes.
USE ecomoda;

SET @ddl_resena = IF(
    EXISTS (
        SELECT 1 FROM information_schema.table_constraints
        WHERE constraint_schema = DATABASE() AND table_name = 'resena'
            AND constraint_name = 'ck_resena_calificacion' AND constraint_type = 'CHECK'
    ),
    'ALTER TABLE resena DROP CHECK ck_resena_calificacion,
        ADD CONSTRAINT ck_resena_calificacion_0_5 CHECK (calificacion BETWEEN 0 AND 5)',
    'DO 0'
);

PREPARE ddl_resena FROM @ddl_resena;
EXECUTE ddl_resena;
DEALLOCATE PREPARE ddl_resena;
