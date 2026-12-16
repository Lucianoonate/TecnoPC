package org.example.tecnopc.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.example.tecnopc.model.Cliente;
import org.example.tecnopc.model.ComponentePC;
import org.example.tecnopc.model.EstadoComponente;
import org.example.tecnopc.model.Procesador;
import org.example.tecnopc.model.TarjetaGrafica;
import org.example.tecnopc.repository.ComponenteRepository;
import org.example.tecnopc.util.ImagenUtil;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class FormularioController {

    @FXML private Label lblTituloFormulario;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtId;
    @FXML private TextField txtMarca;
    @FXML private TextField txtModelo;
    @FXML private TextField txtPrecioBase;
    @FXML private ComboBox<Cliente> cmbCliente;
    @FXML private ComboBox<EstadoComponente> cmbEstado;

    @FXML private VBox panelNuevoCliente;
    @FXML private TextField txtNuevoClienteNombre;
    @FXML private TextField txtNuevoClienteCorreo;
    @FXML private TextField txtNuevoClienteTelefono;

    @FXML private TextField txtNucleos;
    @FXML private TextField txtFrecuencia;

    @FXML private TextField txtVram;
    @FXML private ComboBox<String> cmbTipoMemoria;

    @FXML private ImageView imgProducto;
    @FXML private Button btnImagen;
    @FXML private Button btnNuevoCliente;
    @FXML private Button btnGuardarCliente;
    @FXML private Button btnCancelar;
    @FXML private Button btnGuardar;

    private ComponenteRepository repository;
    private ComponentePC componenteEdicion;
    private boolean guardadoExitoso = false;
    private File imagenSeleccionada;

    @FXML
    public void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList(Procesador.TIPO, TarjetaGrafica.TIPO));
        cmbEstado.setItems(FXCollections.observableArrayList(EstadoComponente.values()));

        cmbTipoMemoria.setItems(FXCollections.observableArrayList(TarjetaGrafica.TIPOS_MEMORIA));

        cmbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo(actual));

        cmbTipo.setValue(Procesador.TIPO);
    }

    public void inicializarDatos(ComponenteRepository repository, ComponentePC componenteAEditar) {
        this.repository = repository;
        this.componenteEdicion = componenteAEditar;

        try {
            cmbCliente.setItems(FXCollections.observableArrayList(repository.obtenerClientes()));
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos",
                    "No se pudieron cargar los clientes: " + e.getMessage());
        }

        if (componenteAEditar == null) {
            lblTituloFormulario.setText("Registrar componente de PC");
            btnGuardar.setText("Registrar");
            cmbEstado.setValue(EstadoComponente.estadoInicial());
            cmbEstado.setDisable(true);
            if (!cmbCliente.getItems().isEmpty()) {
                cmbCliente.getSelectionModel().selectFirst();
            }
        } else {
            lblTituloFormulario.setText("Editar componente " + componenteAEditar.getId());
            btnGuardar.setText("Guardar cambios");
            txtId.setText(componenteAEditar.getId());
            txtId.setEditable(false);
            txtId.setDisable(true);

            cmbTipo.setValue(componenteAEditar.getTipo());
            cmbTipo.setDisable(true);

            txtMarca.setText(componenteAEditar.getMarca());
            txtModelo.setText(componenteAEditar.getModelo());
            txtPrecioBase.setText(BigDecimal.valueOf(componenteAEditar.getPrecioBase()).stripTrailingZeros().toPlainString());
            EstadoComponente actual = componenteAEditar.getEstado();
            cmbEstado.setItems(FXCollections.observableArrayList(
                    actual.esFinal() ? List.of(actual) : List.of(actual, actual.siguiente())));
            cmbEstado.setValue(actual);
            cmbEstado.setDisable(false);
            imgProducto.setImage(ImagenUtil.cargar(componenteAEditar));

            for (Cliente c : cmbCliente.getItems()) {
                if (c.getIdCliente() == componenteAEditar.getCliente().getIdCliente()) {
                    cmbCliente.setValue(c);
                    break;
                }
            }

            if (componenteAEditar instanceof Procesador cpu) {
                txtNucleos.setText(String.valueOf(cpu.getNucleos()));
                txtFrecuencia.setText(String.valueOf(cpu.getFrecuenciaGhz()));
            } else if (componenteAEditar instanceof TarjetaGrafica gpu) {
                txtVram.setText(String.valueOf(gpu.getMemoriaVram()));
                cmbTipoMemoria.setValue(gpu.getTipoMemoria());
            }
        }
    }

    private void actualizarCamposPorTipo(String tipo) {
        boolean esProcesador = Procesador.TIPO.equals(tipo);

        txtNucleos.setDisable(!esProcesador);
        txtFrecuencia.setDisable(!esProcesador);

        txtVram.setDisable(esProcesador);
        cmbTipoMemoria.setDisable(esProcesador);

        if (esProcesador) {
            txtVram.clear();
            cmbTipoMemoria.setValue(null);
            if (componenteEdicion == null) {
                txtId.setPromptText("Ej: CPU-005");
            }
        } else {
            txtNucleos.clear();
            txtFrecuencia.clear();
            if (componenteEdicion == null) {
                txtId.setPromptText("Ej: GPU-004");
            }
        }
    }

    @FXML
    private void seleccionarImagen() {
        FileChooser selector = new FileChooser();
        selector.setTitle("Seleccionar imagen del producto");
        selector.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Imágenes", "*.png", "*.jpg", "*.jpeg", "*.gif"));

        File archivo = selector.showOpenDialog(txtId.getScene().getWindow());
        if (archivo == null) {
            return;
        }
        Image imagen = new Image(archivo.toURI().toString());
        if (imagen.isError()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Imagen no válida", "No se pudo leer la imagen. Elija otro archivo.");
            return;
        }
        imagenSeleccionada = archivo;
        imgProducto.setImage(imagen);
    }

    @FXML
    private void togglePanelNuevoCliente() {
        mostrarPanelCliente(!panelNuevoCliente.isVisible());
    }

    private void mostrarPanelCliente(boolean visible) {
        panelNuevoCliente.setVisible(visible);
        panelNuevoCliente.setManaged(visible);
        txtId.getScene().getWindow().sizeToScene();
    }

    @FXML
    private void crearClienteRapido() {
        try {
            Cliente nuevo = new Cliente(
                    0,
                    txtNuevoClienteNombre.getText(),
                    txtNuevoClienteCorreo.getText(),
                    txtNuevoClienteTelefono.getText()
            );
            Cliente guardado = repository.registrarCliente(nuevo);
            cmbCliente.getItems().add(guardado);
            cmbCliente.setValue(guardado);

            txtNuevoClienteNombre.clear();
            txtNuevoClienteCorreo.clear();
            txtNuevoClienteTelefono.clear();
            mostrarPanelCliente(false);
        } catch (IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Datos de cliente inválidos", e.getMessage());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        }
    }

    @FXML
    private void guardarComponente() {
        try {
            String tipo = cmbTipo.getValue();
            if (tipo == null) {
                throw new IllegalArgumentException("Debe seleccionar el tipo de componente.");
            }

            String id = txtId.getText();
            String marca = txtMarca.getText();
            String modelo = txtModelo.getText();
            Cliente cliente = cmbCliente.getValue();
            EstadoComponente estado = cmbEstado.getValue();

            if (id == null || id.isBlank() || marca == null || marca.isBlank()
                    || modelo == null || modelo.isBlank() || txtPrecioBase.getText().isBlank()) {
                throw new IllegalArgumentException("Todos los campos obligatorios deben estar completos.");
            }

            double precioBase = leerDecimal(txtPrecioBase.getText(), "Precio base: debe ingresar un valor numérico válido.");

            ComponentePC componente;
            if (Procesador.TIPO.equals(tipo)) {
                if (txtNucleos.getText().isBlank() || txtFrecuencia.getText().isBlank()) {
                    throw new IllegalArgumentException("Debe ingresar núcleos y frecuencia GHz para el procesador.");
                }
                int nucleos = leerEntero(txtNucleos.getText(), "Núcleos: debe ingresar un número entero.");
                double frecuencia = leerDecimal(txtFrecuencia.getText(), "Frecuencia GHz: debe ingresar un número válido.");

                if (componenteEdicion == null) {
                    componente = new Procesador(id, marca, modelo, precioBase, cliente, nucleos, frecuencia);
                } else {
                    componente = new Procesador(componenteEdicion.getId(), marca, modelo, precioBase, estado, cliente, nucleos, frecuencia);
                }
            } else {
                if (txtVram.getText().isBlank() || cmbTipoMemoria.getValue() == null) {
                    throw new IllegalArgumentException("Debe ingresar memoria VRAM y tipo de memoria para la tarjeta gráfica.");
                }
                int vram = leerEntero(txtVram.getText(), "Memoria VRAM: debe ingresar un número entero.");
                String tipoMemoria = cmbTipoMemoria.getValue();

                if (componenteEdicion == null) {
                    componente = new TarjetaGrafica(id, marca, modelo, precioBase, cliente, vram, tipoMemoria);
                } else {
                    componente = new TarjetaGrafica(componenteEdicion.getId(), marca, modelo, precioBase, estado, cliente, vram, tipoMemoria);
                }
            }

            if (imagenSeleccionada != null) {
                componente.setImagen(ImagenUtil.leerArchivo(imagenSeleccionada));
            } else if (componenteEdicion == null) {
                throw new IllegalArgumentException("Debe seleccionar una imagen del producto.");
            } else {
                componente.setImagen(componenteEdicion.getImagen()); // al editar sin elegir otra, se mantiene
            }

            if (componenteEdicion == null) {
                repository.registrar(componente);
            } else {
                repository.modificar(componente);
            }

            guardadoExitoso = true;
            cerrarVentana();

        } catch (IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación de datos", e.getMessage());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de imagen", "No se pudo leer la imagen: " + e.getMessage());
        }
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private double leerDecimal(String texto, String mensajeError) {
        try {
            double valor = Double.parseDouble(texto.trim().replace(',', '.'));
            if (!Double.isFinite(valor)) {
                throw new IllegalArgumentException(mensajeError);
            }
            return valor;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    @FXML
    private void cancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtId.getScene().getWindow();
        stage.close();
    }

    public boolean isGuardadoExitoso() {
        return guardadoExitoso;
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
