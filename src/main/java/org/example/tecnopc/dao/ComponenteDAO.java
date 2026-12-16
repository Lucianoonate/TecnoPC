package org.example.tecnopc.dao;

import org.example.tecnopc.model.Cliente;
import org.example.tecnopc.model.ComponentePC;

import java.sql.SQLException;
import java.util.List;

public interface ComponenteDAO {
    boolean guardar(ComponentePC componente) throws SQLException;
    List<ComponentePC> listarTodos() throws SQLException;
    boolean actualizar(ComponentePC componente) throws SQLException;
    boolean eliminar(String id) throws SQLException;
    List<Cliente> listarClientes() throws SQLException;
    Cliente guardarCliente(Cliente cliente) throws SQLException;
}
