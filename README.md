# EcoModa

EcoModa es una tienda web de ropa desarrollada para el curso Aplicaciones Web y Patrones de la Universidad Fidélitas. La aplicación permite explorar prendas, elegir una talla, guardar favoritos, gestionar el carrito y consultar los pedidos desde el perfil. También incluye herramientas de administración para gestionar el catálogo, el inventario, los cupones y las promociones.

## Demo local

1. Abre [EcoModa en tu navegador](http://localhost:8080/) y explora el catálogo.
2. Abre una prenda, elige una talla con existencias y agrégala al carrito.
3. Crea una cuenta o inicia sesión. Prueba la lista de deseos y completa los datos de envío y el método de pago desde el flujo de compra.
4. Finaliza el pedido y consulta su detalle en **Perfil → Órdenes**.

## Cómo está construida

El proyecto usa **Java 21** y **Spring Boot**. Los controladores reciben las solicitudes web, los servicios aplican las reglas de negocio y los repositorios usan **Spring Data JPA** para acceder a **MySQL**. Las páginas se generan en el servidor con **Thymeleaf** y usan **Bootstrap** para la interfaz. **Spring Security** gestiona el inicio de sesión y el acceso según el rol. Las imágenes de las prendas se guardan en un directorio local configurable.

## Cómo ejecutarla

**Requisitos:** JDK 21, Maven y un servidor MySQL en ejecución.

1. Desde MySQL, ejecuta [`crear_tablas.sql`](src/main/resources/sql/crear_tablas.sql) con una cuenta que pueda crear el esquema `ecomoda`. Para probar la tienda con prendas y tallas, ejecuta después [`catalogo_prueba.sql`](src/main/resources/sql/catalogo_prueba.sql) sobre ese esquema.
2. Copia `src/main/resources/application-example.properties` a `src/main/resources/application-local.properties`. Configura ahí la URL, el usuario y la contraseña de MySQL. Usa una cuenta con permisos de lectura y escritura sobre `ecomoda`. El archivo local está excluido de Git.
3. Desde la raíz del proyecto, inicia la aplicación con el perfil `local`:

   ```bash
   mvn spring-boot:run "-Dspring-boot.run.profiles=local"
   ```

4. Abre [http://localhost:8080/](http://localhost:8080/).
