package org.example.Services;

import org.example.models.Cita;
import org.example.models.Cliente;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class HibernateServices {

    private SessionFactory sessionFactory;


    public HibernateServices(SessionFactory sessionFactory)
    {
        this.sessionFactory = sessionFactory;
    }




    public Cliente guardarClienteConCitas(Cliente cliente, List<Cita> citas) {
        if (cliente == null) {
            throw new IllegalArgumentException("El cliente no puede ser nulo.");
        }


        if (cliente.getCitas() == null) {
            cliente.setCitas(new ArrayList<>());
        }

        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();

            if (citas != null) {
                for (Cita cita : citas) {
                    if (cita != null) {

                        cita.setCliente(cliente);
                        if (cita.getFecha() == null) {
                            cita.setFecha(LocalDate.now());
                        }
                        cliente.getCitas().add(cita);
                    }
                }
            }


            session.persist(cliente);
            tx.commit();
            return cliente;
        } catch (Exception e) {

            if (tx != null && tx.getStatus().canRollback()) {
                tx.rollback();
            }
            throw e;
        }
    }


    public Cliente buscarFichaCompleta(int clienteId) {
        String sql = """
            SELECT c.*
            FROM Cliente c
            WHERE c.id = :id
            """;

        try (Session session = sessionFactory.openSession()) {
            Cliente cliente = session.createNativeQuery(sql, Cliente.class)
                    .setParameter("id", clienteId)
                    .uniqueResult();

            if (cliente != null && cliente.getCitas() != null) {
                cliente.getCitas().size();
            }
            return cliente;
        }
    }



    public void moverCita(Long citaId, int clienteDestinoId) {
        if (citaId == null) {
            throw new IllegalArgumentException("El id de la cita no puede ser nulo.");
        }

        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();

            Cita cita = session.find(Cita.class, citaId);
            if (cita == null) {
                throw new IllegalArgumentException("No existe la cita con id: " + citaId);
            }

            Cliente clienteDestino = session.find(Cliente.class, clienteDestinoId);
            if (clienteDestino == null) {
                throw new IllegalArgumentException("No existe el cliente destino con id: " + clienteDestinoId);
            }

            Cliente clienteOrigen = cita.getCliente();
            if (clienteOrigen != null && clienteOrigen.getId() != clienteDestino.getId()) {
                clienteOrigen.getCitas().remove(cita);
            }


            cita.setCliente(clienteDestino);
            if (!clienteDestino.getCitas().contains(cita)) {
                clienteDestino.getCitas().add(cita);
            }

            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.getStatus().canRollback()) {
                tx.rollback();
            }
            throw e;
        }
    }


    public List<Cita> citasCaras(double importeMinimo) {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery(
                            "SELECT c FROM Cita c JOIN FETCH c.cliente WHERE c.importe > :minimo ORDER BY c.importe DESC",
                            Cita.class
                    )
                    .setParameter("minimo", importeMinimo)
                    .getResultList();
        }
    }


}
