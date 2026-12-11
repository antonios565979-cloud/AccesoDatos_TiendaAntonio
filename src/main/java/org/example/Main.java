package org.example;

import org.example.Services.HibernateServices;
import org.example.Services.JDBCService;
import org.example.models.Cita;
import org.example.models.Cliente;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class Main {

    public static void main(String[] args) throws SQLException {

        String url = "jdbc:mysql://localhost:3307/taller";
        String user = "root";
        String password = "pwd";

        JDBCService jdbcService = new JDBCService(url, user, password);

        SessionFactory sessionFactory = new Configuration().configure().buildSessionFactory();
        HibernateServices hibernateServices = new HibernateServices(sessionFactory);

        try {

            Cliente nuevoCliente = new Cliente();
            nuevoCliente.setTipo("Particular");
            nuevoCliente.setContacto("600123123");
            nuevoCliente.setHistorial(LocalDate.now());

            Cita cita1 = new Cita();
            cita1.setFecha(LocalDate.now());
            cita1.setMotivo("Revisión de frenos");
            cita1.setImporte(120.0);

            Cita cita2 = new Cita();
            cita2.setFecha(LocalDate.now().plusDays(7));
            cita2.setMotivo("Alineación de dirección");
            cita2.setImporte(60.0);

            Cliente guardado = hibernateServices.guardarClienteConCitas(nuevoCliente, List.of(cita1, cita2));
            System.out.println("Cliente guardado con ID: " + guardado.getId());


            jdbcService.registrarCitas(guardado.getId(), "Cambio de aceite y filtros", 85.50, LocalDate.now());
            System.out.println("Cita registrada por JDBC correctamente.");


            Cliente ficha = hibernateServices.buscarFichaCompleta(guardado.getId());
            if (ficha != null) {
                System.out.println("Ficha cliente #" + ficha.getId() + " | Citas: " + ficha.getCitas().size());
            }


            if (cita1.getId() != null) {
                hibernateServices.moverCita(cita1.getId(), guardado.getId());
                System.out.println("Cita #" + cita1.getId() + " movida al cliente #" + guardado.getId());
            }


            double importeMinimo = 70.0;
            List<Cita> caras = hibernateServices.citasCaras(importeMinimo);

            System.out.println("Citas con importe superior a " + importeMinimo + "€");
            for (Cita c : caras) {
                System.out.println(
                        "Fecha: " + c.getFecha() +
                                " | Motivo: " + c.getMotivo() +
                                " | Importe: " + c.getImporte() + "€" +
                                " | Cliente: " + c.getCliente().getTipo() +
                                " | Contacto: " + c.getCliente().getContacto()
                );
            }

        } catch (SQLException e) {
            System.err.println("Error en operación JDBC: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("Error en operación Hibernate: " + e.getMessage());
            e.printStackTrace();
        } finally {
            sessionFactory.close();
        }

        jdbcService.mostrarFacturacionPorCliente();
    }
}