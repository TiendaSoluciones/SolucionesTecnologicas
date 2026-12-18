# Soluciones Tecnológicas

## 1. Descripción del proyecto

Soluciones Tecnológicas es una aplicación web desarrollada para un negocio dedicado a la venta de productos tecnológicos, accesorios y servicios de reparación de celulares y computadoras.

El sistema permite centralizar la gestión comercial del negocio, facilitando la administración de productos, categorías, usuarios, pedidos y solicitudes de reparación.

Entre sus principales funcionalidades se encuentran:

- Consulta de productos y categorías.
- Administración de productos y disponibilidad.
- Registro y gestión de usuarios.
- Carrito de compras.
- Gestión y seguimiento de pedidos.
- Solicitud y seguimiento de reparaciones.
- Administración de servicios de reparación.
- Control de acceso según los roles de usuario.
- Interfaz con soporte para diferentes idiomas.

## 2. Roles del sistema

El sistema cuenta con tres roles principales:

- **Cliente:** puede consultar productos, utilizar el carrito, gestionar sus pedidos y solicitar reparaciones.
- **Técnico:** puede gestionar las solicitudes de reparación, actualizar sus estados y dar seguimiento a los servicios técnicos.
- **Administrador:** tiene acceso a las funciones administrativas, incluyendo la gestión de productos, categorías, usuarios y operaciones del negocio.

## 3. Tecnologías utilizadas

Para el desarrollo del proyecto se utilizaron las siguientes tecnologías y herramientas:

- Java 21.
- Spring Boot.
- Spring MVC.
- Spring Data JPA.
- Thymeleaf.
- HTML5.
- CSS3.
- Bootstrap 5.
- MySQL.
- Apache NetBeans.
- Maven.
- Git y GitHub.

## 4. Requisitos de instalación

Para ejecutar el proyecto se necesita tener instalado:

- JDK 21.
- Apache NetBeans.
- MySQL Server.
- MySQL Workbench (opcional).
- Maven.
- Un navegador web.

## 5. Configuración de la base de datos

Antes de ejecutar la aplicación, es necesario iniciar el servidor MySQL y crear la base de datos:

```sql
CREATE DATABASE tienda_soluciones_tecnologicas;
```

Posteriormente, se deben configurar los datos de conexión en el archivo `application.properties`, ubicado en:

`src/main/resources/application.properties`

Ejemplo de configuración:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/tienda_soluciones_tecnologicas?zeroDateTimeBehavior=CONVERT_TO_NULL
spring.datasource.username=TU_USUARIO
spring.datasource.password=TU_CONTRASEÑA

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

server.port=8081
```

Cada integrante debe configurar sus propias credenciales de MySQL.

La propiedad `spring.jpa.hibernate.ddl-auto=update` permite que Hibernate actualice la estructura de las tablas según las entidades del proyecto al iniciar la aplicación.

## 6. Instalación y ejecución

1. Descargar o clonar el repositorio desde GitHub.
2. Abrir el proyecto utilizando Apache NetBeans.
3. Iniciar el servidor MySQL.
4. Crear la base de datos siguiendo las instrucciones anteriores.
5. Configurar las credenciales de conexión en `application.properties`.
6. Esperar a que Maven descargue las dependencias necesarias.
7. Ejecutar la clase principal `SolucionestecnologicasApplication.java`.
8. Abrir el navegador e ingresar a:

`http://localhost:8081/`

## 7. Usuarios y credenciales de prueba

El sistema contempla tres roles para comprobar los permisos y funcionalidades correspondientes.

| Rol | Usuario | Contraseña |
|---|---|---|
| Administrador | [Completar] | [Completar] |
| Técnico | [Completar] | [Completar] |
| Cliente | [Completar] | [Completar] |

**Importante:** completar esta tabla con las credenciales reales de las cuentas de prueba antes de entregar el proyecto.

## 8. Módulos del sistema

La aplicación está organizada en diferentes módulos:

- **Catálogo:** permite consultar los productos disponibles y organizarlos por categorías.
- **Administración de productos:** permite gestionar los artículos y su disponibilidad.
- **Usuarios:** permite administrar las cuentas y sus respectivos permisos.
- **Carrito de compras:** permite agregar productos y gestionar las cantidades seleccionadas.
- **Pedidos:** permite registrar y consultar los pedidos realizados por los clientes.
- **Reparaciones:** permite registrar solicitudes y dar seguimiento a los servicios técnicos.
- **Perfil personal:** permite acceder a las opciones personales del usuario, incluyendo sus pedidos y reparaciones.
- **Administración:** proporciona herramientas para gestionar las operaciones generales del negocio.

## 9. Organización y colaboración

El desarrollo del proyecto se realizó de manera colaborativa mediante Git y GitHub.

Se utilizaron ramas de trabajo, commits y pull requests para organizar las tareas, integrar funcionalidades y mantener un historial de los cambios realizados por los integrantes.

El repositorio permite consultar el historial de contribuciones y las modificaciones realizadas durante el desarrollo.

Repositorio oficial:

https://github.com/TiendaSoluciones/SolucionesTecnologicas

## 10. Integrantes del proyecto

**Universidad:** Universidad Fidélitas.

**Curso:** Desarrollo de Aplicaciones Web y Patrones.

**Integrantes:**

- Sebastián Felipe Sánchez Meneses.
- Hellen Mariana Gómez Rocha.
- Joshua Mitchell Navarro.
- Kendall Andrés Orozco Gómez.
