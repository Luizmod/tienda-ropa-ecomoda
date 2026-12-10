# Ecomoda

Tienda web de ropa para el curso Aplicaciones Web y Patrones de la Universidad Fidélitas. Permite explorar el catálogo y gestionar el carrito, las cuentas de cliente y las promociones. Está desarrollada con Spring Boot, Thymeleaf y MySQL, y almacena localmente las imágenes de las prendas.

Ejecuta [crear_tablas.sql](src/main/resources/sql/crear_tablas.sql) con una cuenta administradora de MySQL para crear o actualizar el esquema. El script permite guardar prendas sin tallas en la lista de deseos y conserva los registros existentes. Para aplicar solo ese cambio, usa [la migración de la lista de deseos](src/main/resources/sql/desvincular_deseos_de_inventario.sql).
