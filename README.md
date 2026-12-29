# MiControl

MiControl es una aplicación web para registrar y consultar los ingresos y egresos de un negocio. Cada cuenta administra su propio negocio, con categorías y medios de pago, un historial con filtros y un resumen mensual.

Proyecto final de **Maximiliano Valle** para **Prácticas profesionalizantes III**, carrera de **Técnico en desarrollo de Software** del **Instituto Manuel Belgrano**.

## Qué permite hacer

- Registrarse, iniciar sesión y configurar el nombre, la moneda y el saldo inicial del negocio.
- Registrar, editar y anular ingresos y egresos. La anulación conserva el registro y lo excluye del historial habitual y de los cálculos.
- Clasificar movimientos por categoría y medio de pago, y consultar el historial con filtros y paginación.
- Ver los ingresos, egresos y el balance de un mes, comparar períodos y revisar los egresos por categoría.

El saldo acumulado estimado combina el saldo inicial con los movimientos vigentes. El balance mensual usa únicamente los ingresos y egresos del mes seleccionado.

## Tecnologías

- **Backend** con Java 17, Spring Boot, Spring Security, Spring Data JPA y Maven.
- **Frontend** con HTML, CSS y JavaScript. Spring Boot sirve la interfaz y la API REST desde el mismo origen.
- **Base de datos** PostgreSQL.
- **Pruebas de integración** con JUnit, MockMvc y una instancia temporal de PostgreSQL.

## Cómo ejecutarlo paso a paso

### 1. Preparar el entorno y clonar el repositorio

Instalá Git, el JDK 17, Maven y PostgreSQL. Podés usar pgAdmin 4 para administrar la base de datos y VS Code para ejecutar el proyecto desde el editor.

```sh
java -version
mvn -version
git clone https://github.com/MaximilianoValle5/MiControl.git
cd MiControl
```

Verificá que `mvn -version` también indique Java 17 y que el servicio de PostgreSQL esté iniciado. Los pasos siguientes usan el puerto local `5432`.

### 2. Crear el rol y la base de datos

En pgAdmin, conectate al servidor local con un usuario administrador y abrí **Query Tool** sobre la base `postgres`. Ejecutá estas dos sentencias por separado. Reemplazá `elegir_clave_local` por una contraseña para el rol de la aplicación.

```sql
CREATE ROLE micontrol_app WITH LOGIN PASSWORD 'elegir_clave_local';
```

```sql
CREATE DATABASE micontrol_db OWNER micontrol_app;
```

Si ya tenés una base `micontrol_db` y un rol con permisos sobre ella, usá esos datos en el siguiente paso.

### 3. Configurar la conexión

Creá un archivo llamado `application-local.properties` en la raíz del proyecto, junto a `pom.xml`, con estos valores.

```properties
DB_URL=jdbc:postgresql://localhost:5432/micontrol_db
DB_USER=micontrol_app
DB_PASSWORD=elegir_clave_local
```

Usá la contraseña del rol que configuraste en PostgreSQL. Git ignora este archivo. También podés definir `DB_URL`, `DB_USER` y `DB_PASSWORD` como variables de entorno.

### 4. Iniciar la aplicación

Ejecutá el siguiente comando desde la raíz del proyecto.

```sh
mvn spring-boot:run
```

Abrí [http://localhost:8080](http://localhost:8080). En el primer arranque, Spring Boot ejecuta [schema.sql](src/main/resources/schema.sql) para crear las tablas y los índices en la base configurada.

Desde VS Code, también podés abrir **Ejecutar y depurar**, elegir **MiControl** y pulsar **F5**.

### 5. Probar el flujo principal

1. Creá una cuenta y configurá un saldo inicial de **$500** en ARS.
2. Iniciá sesión y registrá un ingreso de **$1.000** y un egreso de **$250** en el mismo mes.
3. Consultá ese mes en **Inicio**. Con esos dos movimientos, el balance será **$750** y el saldo acumulado estimado será **$1.250**.
4. En **Movimientos**, filtrá los egresos y anulá el registro de **$250**. Al volver a **Inicio**, el balance del mes será **$1.000**.

## Pruebas

```sh
mvn test
```

La suite comprueba el registro y la sesión, los catálogos, los movimientos, el acceso entre negocios y las estadísticas. Usa un PostgreSQL temporal separado de `micontrol_db`. Los informes se generan en `target/surefire-reports`.

## Estructura del repositorio

| Ruta | Contenido |
| --- | --- |
| `src/main/java/com/micontrol` | Controladores, servicios, repositorios, entidades y configuración de la API. |
| `src/main/resources/static` | Páginas HTML, estilos, JavaScript e imágenes. |
| `src/main/resources/schema.sql` | Tablas, restricciones e índices de PostgreSQL. |
| `src/test/java/com/micontrol` | Pruebas del backend. |
| `Documentacion` | Manuales funcional y técnico del proyecto. |

## Documentación

- [Manual funcional](Documentacion/Manual%20funcional%20-%20MiControl.pdf)
- [Manual técnico](Documentacion/Manual%20t%C3%A9cnico%20-%20MiControl.pdf)
