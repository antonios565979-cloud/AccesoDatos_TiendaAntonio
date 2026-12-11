# AGENTS.md — Instrucciones para asistentes en este repositorio

## Propósito del proyecto
Este repositorio implementa operaciones de persistencia para un taller (`Cliente` y `Cita`) usando dos enfoques:
- **`JDBCService`**: acceso directo mediante `DriverManager`, `PreparedStatement`, `ResultSet` y transacciones explícitas (`setAutoCommit(false)`, `commit()`, `rollback()`).
- **`HibernateServices`**: acceso mediante `SessionFactory`, `Session` y `Transaction` trabajando sobre las entidades `Cliente` y `Cita`.

