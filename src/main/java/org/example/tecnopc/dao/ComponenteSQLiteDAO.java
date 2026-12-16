package org.example.tecnopc.dao;

import org.example.tecnopc.conexion.ConexionDB;
import org.example.tecnopc.model.Cliente;
import org.example.tecnopc.model.ComponentePC;
import org.example.tecnopc.model.EstadoComponente;
import org.example.tecnopc.model.Procesador;
import org.example.tecnopc.model.TarjetaGrafica;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class ComponenteSQLiteDAO implements ComponenteDAO {

    @Override
    public boolean guardar(ComponentePC componente) throws SQLException {
        String sql = """
                INSERT INTO componente_pc
                (id, tipo, marca, modelo, precio_base, estado, id_cliente, nucleos, frecuencia_ghz, memoria_vram, tipo_memoria, imagen)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = ConexionDB.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, componente.getId());
            ps.setString(2, componente.getTipo());
            ps.setString(3, componente.getMarca());
            ps.setString(4, componente.getModelo());
            ps.setDouble(5, componente.getPrecioBase());
            ps.setString(6, componente.getEstado().name());
            ps.setInt(7, componente.getCliente().getIdCliente());
            ps.setBytes(12, componente.getImagen());

            if (componente instanceof Procesador cpu) {
                ps.setInt(8, cpu.getNucleos());
                ps.setDouble(9, cpu.getFrecuenciaGhz());
                ps.setNull(10, Types.INTEGER);
                ps.setNull(11, Types.VARCHAR);
            } else if (componente instanceof TarjetaGrafica gpu) {
                ps.setNull(8, Types.INTEGER);
                ps.setNull(9, Types.REAL);
                ps.setInt(10, gpu.getMemoriaVram());
                ps.setString(11, gpu.getTipoMemoria());
            }

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new SQLException("Error al guardar el componente en SQLite: " + e.getMessage(), e);
        }
    }

    @Override
    public List<ComponentePC> listarTodos() throws SQLException {
        List<ComponentePC> lista = new ArrayList<>();
        String sql = """
                SELECT c.id, c.tipo, c.marca, c.modelo, c.precio_base, c.estado,
                       c.nucleos, c.frecuencia_ghz, c.memoria_vram, c.tipo_memoria, c.imagen,
                       cl.id_cliente, cl.nombre, cl.correo, cl.telefono
                FROM componente_pc c
                INNER JOIN cliente cl ON c.id_cliente = cl.id_cliente
                ORDER BY c.id ASC
                """;

        try (Connection conn = ConexionDB.conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Cliente cliente = new Cliente(
                        rs.getInt("id_cliente"),
                        rs.getString("nombre"),
                        rs.getString("correo"),
                        rs.getString("telefono")
                );

                String id = rs.getString("id");
                String tipo = rs.getString("tipo");
                String marca = rs.getString("marca");
                String modelo = rs.getString("modelo");
                double precioBase = rs.getDouble("precio_base");
                EstadoComponente estado = EstadoComponente.valueOf(rs.getString("estado"));

                ComponentePC componente;
                if (Procesador.TIPO.equals(tipo)) {
                    int nucleos = rs.getInt("nucleos");
                    double frecuencia = rs.getDouble("frecuencia_ghz");
                    componente = new Procesador(id, marca, modelo, precioBase, estado, cliente, nucleos, frecuencia);
                } else {
                    int vram = rs.getInt("memoria_vram");
                    String tipoMemoria = rs.getString("tipo_memoria");
                    componente = new TarjetaGrafica(id, marca, modelo, precioBase, estado, cliente, vram, tipoMemoria);
                }

                componente.setImagen(rs.getBytes("imagen"));
                lista.add(componente);
            }
        } catch (SQLException e) {
            throw new SQLException("Error al listar los componentes desde SQLite: " + e.getMessage(), e);
        }

        return lista;
    }

    @Override
    public boolean actualizar(ComponentePC componente) throws SQLException {
        String sql = """
                UPDATE componente_pc
                SET tipo = ?, marca = ?, modelo = ?, precio_base = ?, estado = ?, id_cliente = ?,
                    nucleos = ?, frecuencia_ghz = ?, memoria_vram = ?, tipo_memoria = ?, imagen = ?
                WHERE id = ?
                """;

        try (Connection conn = ConexionDB.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, componente.getTipo());
            ps.setString(2, componente.getMarca());
            ps.setString(3, componente.getModelo());
            ps.setDouble(4, componente.getPrecioBase());
            ps.setString(5, componente.getEstado().name());
            ps.setInt(6, componente.getCliente().getIdCliente());

            if (componente instanceof Procesador cpu) {
                ps.setInt(7, cpu.getNucleos());
                ps.setDouble(8, cpu.getFrecuenciaGhz());
                ps.setNull(9, Types.INTEGER);
                ps.setNull(10, Types.VARCHAR);
            } else if (componente instanceof TarjetaGrafica gpu) {
                ps.setNull(7, Types.INTEGER);
                ps.setNull(8, Types.REAL);
                ps.setInt(9, gpu.getMemoriaVram());
                ps.setString(10, gpu.getTipoMemoria());
            }

            ps.setBytes(11, componente.getImagen());
            ps.setString(12, componente.getId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new SQLException("Error al actualizar el componente en SQLite: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean eliminar(String id) throws SQLException {
        String sql = "DELETE FROM componente_pc WHERE id = ?";

        try (Connection conn = ConexionDB.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new SQLException("Error al eliminar el componente en SQLite: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Cliente> listarClientes() throws SQLException {
        List<Cliente> clientes = new ArrayList<>();
        String sql = "SELECT id_cliente, nombre, correo, telefono FROM cliente ORDER BY nombre ASC";

        try (Connection conn = ConexionDB.conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                clientes.add(new Cliente(
                        rs.getInt("id_cliente"),
                        rs.getString("nombre"),
                        rs.getString("correo"),
                        rs.getString("telefono")
                ));
            }
        } catch (SQLException e) {
            throw new SQLException("Error al consultar los clientes: " + e.getMessage(), e);
        }

        return clientes;
    }

    @Override
    public Cliente guardarCliente(Cliente cliente) throws SQLException {
        String sql = "INSERT INTO cliente (nombre, correo, telefono) VALUES (?, ?, ?)";

        try (Connection conn = ConexionDB.conectar();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, cliente.getNombre());
            ps.setString(2, cliente.getCorreo());
            ps.setString(3, cliente.getTelefono());

            if (ps.executeUpdate() > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        cliente.setIdCliente(keys.getInt(1));
                    }
                }
            }
            return cliente;
        } catch (SQLException e) {
            throw new SQLException("No se pudo registrar el cliente (verifique que el correo no esté duplicado): " + e.getMessage(), e);
        }
    }
}
