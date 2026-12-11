package org.example.Services;

import java.sql.*;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

public class JDBCService {


    private final String url;
    private final String user;
    private final String password;

    public JDBCService(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }


    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }


    public void registrarCitas(int clienteId, String motivo, double importe, LocalDate fecha) throws SQLException {
        String existeClienteSql = "SELECT id FROM Cliente WHERE id = ?";
        String insertarCitaSql = "INSERT INTO Cita (motivo, importe, cliente_id) VALUES (?, ?, ?)";
        String actualizarClienteSql = "UPDATE Cliente SET historial = ? WHERE id = ?";

        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement psExiste = conn.prepareStatement(existeClienteSql)) {
                    psExiste.setInt(1, clienteId);
                    try (ResultSet rs = psExiste.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Cliente no encontrado: " + clienteId);
                        }
                    }
                }

                try (PreparedStatement psCita = conn.prepareStatement(insertarCitaSql)) {
                    psCita.setString(1, motivo);
                    psCita.setDouble(2, importe);
                    psCita.setInt(3, clienteId);
                    psCita.executeUpdate();
                }

                try (PreparedStatement psCliente = conn.prepareStatement(actualizarClienteSql)) {
                    psCliente.setDate(1, Date.valueOf(fecha != null ? fecha : LocalDate.now()));
                    psCliente.setInt(2, clienteId);
                    psCliente.executeUpdate();
                }

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public void mostrarFacturacionPorCliente() throws SQLException {
        String sql = """
            SELECT c.id AS cliente_id,
                   c.tipo,
                   c.contacto,
                   COALESCE(SUM(ci.importe), 0) AS total_facturado
            FROM Cliente c
            LEFT JOIN Cita ci ON ci.cliente_id = c.id
            GROUP BY c.id, c.tipo, c.contacto
            ORDER BY c.id
            """;

        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("facturacion por cliente (gerencia - jdbc)");
            while (rs.next()) {
                int id = rs.getInt("cliente_id");
                String tipo = rs.getString("tipo");
                String contacto = rs.getString("contacto");
                double total = rs.getDouble("total_facturado");

                System.out.printf("Cliente ID: %d | Tipo: %s | Contacto: %s | Total facturado: %.2f€%n",
                        id, tipo, contacto, total);
            }
        }
    }




}
