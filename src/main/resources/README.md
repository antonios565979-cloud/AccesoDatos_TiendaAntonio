# Gestión de Taller — JDBC e Hibernate

Proyecto Java orientado al acceso a datos para la gestión de **clientes** y **citas** de un taller, combinando **JDBC** (transacciones manuales y SQL directo) e **Hibernate / JPA** (entidades, relaciones y consultas sobre sesiones).

## Estructura actual del proyecto

- `org.example.models`: entidades `Cliente` y `Cita` (anotadas con JPA y Lombok).
- `org.example.Services.JDBCService`: operaciones con JDBC (`registrarCitas` con control transaccional `setAutoCommit(false)`, `commit()` y `rollback()`).
- `org.example.Services.HibernateServices`: operaciones con Hibernate (`guardarClienteConCitas`, `buscarFichaCompleta` y `moverCita` usando `SessionFactory`, `Session` y `Transaction`).

## Estado de las funcionalidades

### JDBC (`JDBCService`)
- **`registrarCitas`**: comprueba si el cliente existe, inserta la cita y actualiza la fecha de última cita (`historial`) del cliente dentro de una misma transacción (o se hacen ambas operaciones o ninguna).

### Hibernate (`HibernateServices`)
- **`guardarClienteConCitas`**: guarda un cliente nuevo junto con sus citas en una sola transacción, sincronizando la relación (`cita.setCliente(cliente)` y `cliente.getCitas()`) y asignando fecha por defecto si no viene informada.
- **`buscarFichaCompleta`**: obtiene la ficha de un cliente junto con sus citas asociadas.
- **`moverCita`**: reasigna una cita existente a otro cliente dentro de una transacción, conservando su fecha, motivo e importe.
- **`citasCaras`**: consulta en HQL las citas cuyo importe supera un mínimo indicado como parámetro, cargando los datos del cliente asociado mediante `JOIN FETCH` y ordenándolas de mayor a menor importe.

## Puntos de revisión antes de ejecutar
- Revisa los nombres de tablas y columnas en SQL (por ejemplo, comprobar que en las consultas se escriba `cliente` y que las entidades tengan los campos y getters/setters esperados como `fecha` o `historial`).
- Configura los parámetros de conexión JDBC (`url`, `user`, `password`) y la configuración de `SessionFactory` de Hibernate.