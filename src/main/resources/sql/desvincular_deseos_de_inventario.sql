-- Conserva los deseos y las tallas ya guardadas.
USE ecomoda;

SET @ddl_deseos = IF(
    EXISTS (
        SELECT 1 FROM information_schema.table_constraints
        WHERE constraint_schema = DATABASE() AND table_name = 'lista_deseos'
            AND constraint_name = 'fk_deseos_inventario' AND constraint_type = 'FOREIGN KEY'
    ),
    'ALTER TABLE lista_deseos DROP FOREIGN KEY fk_deseos_inventario,
        ADD CONSTRAINT fk_deseos_prenda FOREIGN KEY (id_prenda)
        REFERENCES prenda (id_prenda) ON DELETE RESTRICT',
    'DO 0'
);

PREPARE ddl_deseos FROM @ddl_deseos;
EXECUTE ddl_deseos;
DEALLOCATE PREPARE ddl_deseos;
