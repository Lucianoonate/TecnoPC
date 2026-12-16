package org.example.tecnopc.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.example.tecnopc.model.ComponentePC;
import org.example.tecnopc.model.EstadoComponente;
import org.example.tecnopc.model.Garantizable;
import org.example.tecnopc.model.Procesador;
import org.example.tecnopc.model.TarjetaGrafica;
import org.example.tecnopc.repository.ComponenteRepository;
import org.example.tecnopc.util.ImagenUtil;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class MainController {

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroTipo;
    @FXML private Button btnNuevo;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;
    @FXML private TableView<ComponentePC> tablaComponentes;
    @FXML private TableColumn<ComponentePC, String> colId;
    @FXML private TableColumn<ComponentePC, String> colTipo;
    @FXML private TableColumn<ComponentePC, String> colModelo;
    @FXML private TableColumn<ComponentePC, String> colCliente;
    @FXML private TableColumn<ComponentePC, String> colEstado;
    @FXML private TableColumn<ComponentePC, String> colValorFinal;

    @FXML private ImageView imgVistaPrevia;
    @FXML private Label lblDetalleComponente;
    @FXML private Label lblDetalleGarantia;
    @FXML private Label lblCantidad;
    @FXML private Label lblSumaValores;
    @FXML private Label lblMensaje;

    private static final String TODOS = "Todos";

    private ComponenteRepository repository;
    private final ObservableList<ComponentePC> listaObservable = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        configurarColumnas();

        tablaComponentes.setPlaceholder(new Label("No hay componentes de PC para mostrar."));
        tablaComponentes.getSelectionModel().selectedItemProperty().addListener((obs, anterior, actual) -> {
            actualizarVistaPrevia(actual);
        });

        cmbFiltroTipo.setItems(FXCollections.observableArrayList(TODOS, Procesador.TIPO, TarjetaGrafica.TIPO));
        cmbFiltroTipo.setValue(TODOS);
        cmbFiltroTipo.valueProperty().addListener((obs, anterior, actual) -> filtrar());
        txtBuscar.textProperty().addListener((obs, anterior, actual) -> filtrar());
        tablaComponentes.setOnKeyPressed(event -> {
            if (event.getCode() == javafx.scene.input.KeyCode.DELETE && !btnEliminar.isDisabled()) {
                eliminarSeleccionado();
            }
        });
        actualizarVistaPrevia(null);
    }

    public void setRepository(ComponenteRepository repository) {
        this.repository = repository;
        filtrar();
        actualizarIndicadores();
        mostrarInfo("Inventario cargado correctamente (" + repository.obtenerTodos().size() + " componentes en sistema).");
    }

    private void configurarColumnas() {
        colId.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getId()));
        colTipo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTipo()));
        colModelo.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getMarca() + " " + d.getValue().getModelo()));
        colCliente.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getCliente().getNombre()));
        colEstado.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getEstado().name()));
        colValorFinal.setCellValueFactory(d -> new SimpleStringProperty(
                formatearPrecio(d.getValue().calcularPrecioFinal())));

        tablaComponentes.setItems(listaObservable);

        tablaComponentes.setRowFactory(tabla -> {
            TableRow<ComponentePC> fila = new TableRow<>() {
                @Override
                protected void updateItem(ComponentePC componente, boolean vacio) {
                    super.updateItem(componente, vacio);
                    getStyleClass().removeIf(clase -> clase.startsWith("fila-"));
                    if (!vacio && componente != null) {
                        getStyleClass().add(claseDeEstado(componente.getEstado()));
                    }
                }
            };
            fila.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !fila.isEmpty() && !fila.getItem().getEstado().esFinal()) {
                    abrirModal(fila.getItem());
                }
            });
            return fila;
        });
    }

    private String claseDeEstado(EstadoComponente estado) {
        return "fila-" + estado.name().toLowerCase().replace('_', '-');
    }

    private void actualizarIndicadores() {
        List<ComponentePC> todos = repository.obtenerTodos();
        double suma = 0;
        for (ComponentePC c : todos) {
            suma += c.calcularPrecioFinal();
        }
        lblCantidad.setText(String.valueOf(todos.size()));
        lblSumaValores.setText(formatearPrecio(suma));
    }

    private void filtrar() {
        if (repository == null) {
            return;
        }
        ComponentePC seleccionadoPrevio = tablaComponentes.getSelectionModel().getSelectedItem();
        String texto = txtBuscar.getText().trim().toLowerCase();
        String tipo = cmbFiltroTipo.getValue();
        List<ComponentePC> filtrados = new ArrayList<>();

        for (ComponentePC c : repository.obtenerTodos()) {
            boolean coincideTipo = TODOS.equals(tipo) || c.getTipo().equals(tipo);
            boolean coincideTexto = c.getId().toLowerCase().contains(texto)
                    || c.getMarca().toLowerCase().contains(texto)
                    || c.getModelo().toLowerCase().contains(texto)
                    || c.getCliente().getNombre().toLowerCase().contains(texto)
                    || c.getCliente().getCorreo().toLowerCase().contains(texto);

            if (coincideTipo && coincideTexto) {
                filtrados.add(c);
            }
        }
        listaObservable.setAll(filtrados);

        if (seleccionadoPrevio != null) {
            for (ComponentePC c : listaObservable) {
                if (c.getId().equals(seleccionadoPrevio.getId())) {
                    tablaComponentes.getSelectionModel().select(c);
                    break;
                }
            }
        }
        if (!listaObservable.isEmpty() && tablaComponentes.getSelectionModel().getSelectedItem() == null) {
            tablaComponentes.getSelectionModel().selectFirst();
        }
    }
    private void actualizarVistaPrevia(ComponentePC componente) {
        boolean bloqueado = componente == null || componente.getEstado().esFinal();
        btnEditar.setDisable(bloqueado);
        btnEliminar.setDisable(bloqueado);

        if (componente == null) {
            imgVistaPrevia.setImage(null);
            lblDetalleComponente.setText("Seleccione un componente de la tabla.");
            lblDetalleGarantia.setText("");
            return;
        }

        imgVistaPrevia.setImage(ImagenUtil.cargar(componente));

        String detalle = componente.getId() + " — " + componente.getMarca() + " " + componente.getModelo()
                + "\nEstado: " + componente.getEstado().name()
                + "\nPrecio final: " + formatearPrecio(componente.calcularPrecioFinal());
        if (componente.getEstado() == EstadoComponente.DISPONIBLE) {
            detalle += "\nPrecio oferta (10% dcto.): " + formatearPrecio(componente.calcularPrecioFinal(10));
        }
        if (componente.getEstado().esFinal()) {
            detalle += "\n(Vendido: no se puede editar ni eliminar)";
        }
        lblDetalleComponente.setText(detalle);

        if (componente instanceof Garantizable garantizable) {
            lblDetalleGarantia.setText(garantizable.obtenerDetalleGarantia());
        } else {
            lblDetalleGarantia.setText("");
        }
    }

    @FXML
    private void abrirFormularioNuevo() {
        abrirModal(null);
    }

    @FXML
    private void abrirFormularioEditar() {
        ComponentePC seleccionado = tablaComponentes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un componente de la tabla para editar.");
            return;
        }
        abrirModal(seleccionado);
    }

    @FXML
    private void eliminarSeleccionado() {
        ComponentePC seleccionado = tablaComponentes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un componente de la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar componente " + seleccionado.getId() + "?");
        confirmacion.setContentText("Se eliminará " + seleccionado.getMarca() + " " + seleccionado.getModelo()
                + " asociado a " + seleccionado.getCliente().getNombre() + ".");

        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                boolean eliminado = repository.eliminar(seleccionado.getId());
                if (eliminado) {
                    filtrar();
                    actualizarIndicadores();
                    mostrarExito("Componente " + seleccionado.getId() + " eliminado correctamente.");
                }
            } catch (IllegalArgumentException | SQLException e) {
                mostrarError("No fue posible eliminar el componente: " + e.getMessage());
            }
        }
    }

    private void abrirModal(ComponentePC componenteAEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/formulario-view.fxml"));
            Parent root = loader.load();

            FormularioController controller = loader.getController();
            controller.inicializarDatos(repository, componenteAEditar);

            Stage modalStage = new Stage();
            modalStage.setTitle(componenteAEditar == null ? "Registrar Componente PC" : "Editar Componente PC");
            modalStage.initModality(Modality.APPLICATION_MODAL);
            modalStage.initOwner(tablaComponentes.getScene().getWindow());
            modalStage.setResizable(false);
            modalStage.setScene(new Scene(root));
            modalStage.showAndWait();

            if (controller.isGuardadoExitoso()) {
                filtrar();
                actualizarIndicadores();
                actualizarVistaPrevia(tablaComponentes.getSelectionModel().getSelectedItem());
                String accion = (componenteAEditar == null) ? "registrado" : "actualizado";
                mostrarExito("Componente " + accion + " correctamente.");
            }
        } catch (IOException e) {
            mostrarError("No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    private String formatearPrecio(double precio) {
        return String.format(LOCALE_CL, "$%,.0f", precio);
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "mensaje-exito");
    }

    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, "mensaje-info");
    }

    public void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "mensaje-error");
    }

    private void mostrarMensaje(String mensaje, String estilo) {
        lblMensaje.getStyleClass().removeAll("mensaje-exito", "mensaje-info", "mensaje-error");
        lblMensaje.getStyleClass().add(estilo);
        lblMensaje.setText(mensaje);
    }
}
