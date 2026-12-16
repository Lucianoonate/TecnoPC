package org.example.tecnopc.repository;

import org.example.tecnopc.dao.ComponenteDAO;
import org.example.tecnopc.model.Cliente;
import org.example.tecnopc.model.ComponentePC;
import org.example.tecnopc.model.EstadoComponente;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ComponenteRepository {
    private final ComponenteDAO componenteDAO;
    private final List<ComponentePC> componentesEnMemoria;

    public ComponenteRepository(ComponenteDAO componenteDAO) throws SQLException {
        this.componenteDAO = componenteDAO;
        this.componentesEnMemoria = new ArrayList<>();
        recargarDesdeBaseDatos();
    }

    public void recargarDesdeBaseDatos() throws SQLException {
        componentesEnMemoria.clear();
        componentesEnMemoria.addAll(componenteDAO.listarTodos());
    }

    public List<ComponentePC> obtenerTodos() {
        return new ArrayList<>(componentesEnMemoria);
    }

    public ComponentePC buscarPorId(String id) {
        if (id == null) {
            return null;
        }
        String buscado = id.trim().toUpperCase();
        for (ComponentePC c : componentesEnMemoria) {
            if (c.getId().equalsIgnoreCase(buscado)) {
                return c;
            }
        }
        return null;
    }

    public boolean registrar(ComponentePC componente) throws SQLException {
        if (buscarPorId(componente.getId()) != null) {
            throw new IllegalArgumentException("Ya existe un componente registrado con el ID: " + componente.getId());
        }
        boolean guardado = componenteDAO.guardar(componente);
        if (guardado) {
            componentesEnMemoria.add(componente);
        }
        return guardado;
    }

    public boolean modificar(ComponentePC componente) throws SQLException {
        ComponentePC actual = buscarPorId(componente.getId());
        validarNoVendido(actual);
        EstadoComponente nuevoEstado = componente.getEstado();
        if (nuevoEstado != actual.getEstado() && nuevoEstado != actual.getEstado().siguiente()) {
            throw new IllegalArgumentException("El estado solo puede avanzar a " + actual.getEstado().siguiente() + ".");
        }

        boolean actualizado = componenteDAO.actualizar(componente);
        if (actualizado) {
            componentesEnMemoria.replaceAll(c -> c.getId().equals(componente.getId()) ? componente : c);
        }
        return actualizado;
    }

    public boolean eliminar(String id) throws SQLException {
        validarNoVendido(buscarPorId(id));
        boolean eliminado = componenteDAO.eliminar(id);
        if (eliminado) {
            componentesEnMemoria.removeIf(c -> c.getId().equals(id));
        }
        return eliminado;
    }

    private void validarNoVendido(ComponentePC componente) {
        if (componente == null) {
            throw new IllegalArgumentException("El componente ya no existe.");
        }
        if (componente.getEstado().esFinal()) {
            throw new IllegalArgumentException("Un componente VENDIDO no se puede editar ni eliminar.");
        }
    }

    public List<Cliente> obtenerClientes() throws SQLException {
        return componenteDAO.listarClientes();
    }

    public Cliente registrarCliente(Cliente cliente) throws SQLException {
        return componenteDAO.guardarCliente(cliente);
    }
}
