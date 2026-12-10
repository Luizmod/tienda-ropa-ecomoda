-- Catálogo de ejemplo. Conserva las prendas y las cantidades ya registradas.
INSERT INTO categoria (nombre, descripcion) VALUES
    ('Básicos', 'Camisetas y prendas de uso diario.'),
    ('Abrigos', 'Capas ligeras para clima fresco.'),
    ('Pantalones', 'Pantalones de mezclilla y gabardina.'),
    ('Vestidos y faldas', 'Prendas de corte fluido.')
ON DUPLICATE KEY UPDATE nombre = categoria.nombre;

INSERT INTO prenda (id_categoria, nombre, descripcion, precio)
SELECT c.id_categoria, muestra.nombre, muestra.descripcion, muestra.precio
FROM (
    SELECT 'Básicos' AS categoria, 'Camiseta de algodón' AS nombre,
        'Camiseta de corte recto.' AS descripcion, 8500.00 AS precio
    UNION ALL SELECT 'Básicos', 'Camisa de lino',
        'Camisa de manga larga con botones y cuello clásico.', 16500.00
    UNION ALL SELECT 'Abrigos', 'Chaqueta ligera',
        'Chaqueta con cierre y dos bolsillos.', 24900.00
    UNION ALL SELECT 'Abrigos', 'Sudadera con capucha',
        'Sudadera de algodón con bolsillo delantero.', 18900.00
    UNION ALL SELECT 'Pantalones', 'Jeans de corte recto',
        'Jeans de tiro medio en mezclilla azul.', 22900.00
    UNION ALL SELECT 'Pantalones', 'Pantalón cargo',
        'Pantalón de gabardina con bolsillos laterales.', 21500.00
    UNION ALL SELECT 'Vestidos y faldas', 'Vestido midi',
        'Vestido sin mangas con falda de caída fluida.', 27500.00
    UNION ALL SELECT 'Vestidos y faldas', 'Falda plisada',
        'Falda de largo medio con cintura elástica.', 15900.00
) AS muestra
JOIN categoria c ON c.nombre = muestra.categoria
WHERE NOT EXISTS (SELECT 1 FROM prenda p WHERE p.nombre = muestra.nombre);

-- Fotos ilustrativas para las prendas de ejemplo. Conserva cualquier imagen ya asignada.
-- Camiseta de algodón: https://unsplash.com/@jonathan_mg
-- Camisa de lino: https://www.lexingtoncompany.com/classic-linen-shirt-beige
-- Chaqueta ligera: https://www.fatface.com/style/su218539/449094
-- Sudadera con capucha: https://www.houseofblanks.com/products/pullover-hooded-sweatshirt-heather-grey
-- Jeans de corte recto: https://www.everlane.com/products/mens-classic-straight-fit-jean-dark-indigo
-- Pantalón cargo: https://www.gap.co.jp/gap/essential-straight-cargo-pants/566374066.html
-- Vestido midi: https://www.endource.com/product/and-other-stories-strappy-linen-midi-dress/ZjiC2sD4EAAB6fwR
-- Falda plisada: https://www.pinkbox.com.pl/pl/p/Spodnica-damska-plisowana-midi-ruda-rozmiar-XL-/4402
UPDATE prenda p
JOIN (
    SELECT 'Camiseta de algodón' AS nombre, '/img/catalogo/camiseta-algodon.webp' AS ruta
    UNION ALL SELECT 'Camisa de lino', '/img/catalogo/camisa-lino.webp'
    UNION ALL SELECT 'Chaqueta ligera', '/img/catalogo/chaqueta-ligera.webp'
    UNION ALL SELECT 'Sudadera con capucha', '/img/catalogo/sudadera-capucha.webp'
    UNION ALL SELECT 'Jeans de corte recto', '/img/catalogo/jeans-corte-recto.webp'
    UNION ALL SELECT 'Pantalón cargo', '/img/catalogo/pantalon-cargo.webp'
    UNION ALL SELECT 'Vestido midi', '/img/catalogo/vestido-midi.webp'
    UNION ALL SELECT 'Falda plisada', '/img/catalogo/falda-plisada.webp'
) AS foto ON foto.nombre = p.nombre
SET p.ruta_imagen = foto.ruta
WHERE NULLIF(TRIM(p.ruta_imagen), '') IS NULL;

INSERT INTO inventario (id_prenda, talla, cantidad)
SELECT prendas.id_prenda, variantes.talla, variantes.cantidad
FROM (
    SELECT 'Camiseta de algodón' AS nombre, 'S' AS talla, 12 AS cantidad
    UNION ALL SELECT 'Camiseta de algodón', 'M', 8
    UNION ALL SELECT 'Camiseta de algodón', 'L', 0
    UNION ALL SELECT 'Camisa de lino', 'S', 4
    UNION ALL SELECT 'Camisa de lino', 'M', 7
    UNION ALL SELECT 'Camisa de lino', 'L', 3
    UNION ALL SELECT 'Chaqueta ligera', 'M', 5
    UNION ALL SELECT 'Chaqueta ligera', 'L', 6
    UNION ALL SELECT 'Sudadera con capucha', 'M', 6
    UNION ALL SELECT 'Sudadera con capucha', 'L', 4
    UNION ALL SELECT 'Sudadera con capucha', 'XL', 2
    UNION ALL SELECT 'Jeans de corte recto', 'S', 5
    UNION ALL SELECT 'Jeans de corte recto', 'M', 8
    UNION ALL SELECT 'Jeans de corte recto', 'L', 3
    UNION ALL SELECT 'Pantalón cargo', 'M', 6
    UNION ALL SELECT 'Pantalón cargo', 'L', 4
    UNION ALL SELECT 'Vestido midi', 'S', 3
    UNION ALL SELECT 'Vestido midi', 'M', 5
    UNION ALL SELECT 'Vestido midi', 'L', 2
    UNION ALL SELECT 'Falda plisada', 'S', 4
    UNION ALL SELECT 'Falda plisada', 'M', 6
) AS variantes
JOIN (SELECT nombre, MIN(id_prenda) AS id_prenda FROM prenda GROUP BY nombre) AS prendas
    ON prendas.nombre = variantes.nombre
ON DUPLICATE KEY UPDATE talla = inventario.talla;
