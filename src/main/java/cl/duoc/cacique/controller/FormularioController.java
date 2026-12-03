package cl.duoc.cacique.controller;

import cl.duoc.cacique.exception.ReglaNegocioException;
import cl.duoc.cacique.model.*;
import cl.duoc.cacique.repository.CamisetaRepository;
import cl.duoc.cacique.util.Validador;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.Locale;

/** Vista secundaria: formulario para registrar o editar una camiseta. */
public class FormularioController {

    @FXML private Label lblTitulo;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;
    @FXML private ComboBox<TipoCamiseta> cmbTipo;
    @FXML private TextField txtIdentificador;
    @FXML private ComboBox<Talla> cmbTalla;
    @FXML private TextField txtAnio;
    @FXML private TextField txtDorsal;
    @FXML private VBox panelTitular;
    @FXML private ComboBox<Integer> cmbParches;
    @FXML private ComboBox<String> cmbTipografia;
    @FXML private VBox panelAlternativa;
    @FXML private ComboBox<String> cmbManga;
    @FXML private TextField txtNombreDorsal;
    @FXML private VBox panelEspecial;
    @FXML private TextField txtSerie;
    @FXML private ComboBox<String> cmbCaja;
    @FXML private Label lblPrecio;
    @FXML private Label lblMensaje;
    @FXML private Button btnGuardar;
    @FXML private Button btnGuardarOtra;

    private final NumberFormat formatoPesos = NumberFormat.getInstance(Locale.forLanguageTag("es-CL"));

    private CamisetaRepository repositorio;
    private Camiseta original;          // null = registro nuevo
    private boolean guardado;
    private int registradas;            // camisetas registradas en esta ventana
    private String mensajeResultado = "";
    private String ultimoPrecio = "";

    @FXML
    private void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList(TipoCamiseta.values()));
        cmbTalla.setItems(FXCollections.observableArrayList(Talla.values()));
        cmbParches.setItems(FXCollections.observableArrayList(0, 1, 2, 3, 4));
        cmbTipografia.setItems(FXCollections.observableArrayList(Titular.TIPOGRAFIAS));
        cmbManga.setItems(FXCollections.observableArrayList(Alternativa.MANGAS));
        cmbCaja.setItems(FXCollections.observableArrayList(EdicionEspecial.CAJAS));
        cmbParches.setValue(0);

        // RF6: solo se habilitan los datos propios del tipo elegido
        cmbTipo.valueProperty().addListener((o, a, b) -> { mostrarPanelSegunTipo(); actualizarPrecio(); });
        cmbParches.valueProperty().addListener((o, a, b) -> actualizarPrecio());
        cmbManga.valueProperty().addListener((o, a, b) -> actualizarPrecio());
        cmbCaja.valueProperty().addListener((o, a, b) -> actualizarPrecio());

        txtRut.focusedProperty().addListener((o, antes, ahora) -> {
            if (!ahora && original == null) autocompletarCliente();
        });

        mostrarPanelSegunTipo();
        actualizarPrecio();
    }

    /** Recibe los datos desde el controlador principal: repositorio y camiseta a editar (o null). */
    public void configurar(CamisetaRepository repositorio, Camiseta camiseta) {
        this.repositorio = repositorio;
        this.original = camiseta;
        if (camiseta == null) {
            lblTitulo.setText("Registrar camiseta");
            return;
        }
        mostrar(btnGuardarOtra, false);    // al editar no se agregan pedidos nuevos
        lblTitulo.setText("Editar camiseta " + camiseta.getIdentificador());
        txtRut.setText(camiseta.getHincha().getRut());
        txtNombre.setText(camiseta.getHincha().getNombre());
        txtTelefono.setText(camiseta.getHincha().getTelefono());
        cmbTipo.setValue(camiseta.getTipo());
        txtIdentificador.setText(camiseta.getIdentificador());
        cmbTalla.setValue(camiseta.getTalla());
        txtAnio.setText(String.valueOf(camiseta.getAnio()));
        txtDorsal.setText(String.valueOf(camiseta.getDorsal()));

        if (camiseta instanceof Titular t) {
            cmbParches.setValue(t.getParches());
            cmbTipografia.setValue(t.getTipografia());
        } else if (camiseta instanceof Alternativa a) {
            cmbManga.setValue(a.getManga());
            txtNombreDorsal.setText(a.getNombreDorsal());
        } else if (camiseta instanceof EdicionEspecial e) {
            txtSerie.setText(String.valueOf(e.getSerie()));
            cmbCaja.setValue(e.getCaja());
        }
        // El identificador, el tipo y el RUT no se pueden modificar una vez registrada la camiseta
        txtIdentificador.setDisable(true);
        cmbTipo.setDisable(true);
        txtRut.setDisable(true);
        actualizarPrecio();
    }

    public boolean isGuardado() { return guardado; }

    public String getMensajeResultado() { return mensajeResultado; }

    // ---------- eventos ----------
    /** Guarda y cierra la ventana. */
    @FXML
    private void onGuardar() {
        if (guardarPedido()) {
            cerrar();
        }
    }

    /** Guarda el pedido y deja el formulario limpio (conservando al cliente) para registrar otro. */
    @FXML
    private void onGuardarYAgregarOtra() {
        if (guardarPedido()) {
            String resumen = ultimoPrecio;
            limpiarParaOtroPedido();
            ok("Pedido registrado (" + registradas + " en esta ventana). " + resumen
                    + " Puede ingresar otra camiseta.");
        }
    }

    /** Valida, registra o actualiza. Devuelve true si se guardó; si no, muestra el error en el formulario. */
    private boolean guardarPedido() {
        try {
            Camiseta c = construirDesdeFormulario();
            if (original == null) {
                repositorio.registrar(c);
                registradas++;
                ultimoPrecio = "Valor del servicio: $" + formatoPesos.format(c.calcularServicio()) + ".";
                mensajeResultado = registradas == 1
                        ? "Camiseta registrada. " + ultimoPrecio
                        : registradas + " camisetas registradas.";
            } else {
                c.setId(original.getId());
                c.setEstado(original.getEstado());
                repositorio.actualizar(c);
                mensajeResultado = "Camiseta actualizada correctamente.";
            }
            guardado = true;
            return true;
        } catch (ReglaNegocioException | IllegalArgumentException e) {
            error(e.getMessage());
        } catch (SQLException e) {
            error("No se pudo guardar. Revise que MySQL esté activo. Detalle: " + e.getMessage());
        }
        return false;
    }

    @FXML
    private void onCancelar() {
        cerrar();
    }

    // ---------- utilidades ----------
    private Camiseta construirDesdeFormulario() {
        TipoCamiseta tipo = requerido(cmbTipo.getValue(), "Seleccione el tipo de camiseta.");
        Hincha hincha = new Hincha(txtRut.getText(), txtNombre.getText(), txtTelefono.getText());
        String ident = txtIdentificador.getText();
        Talla talla = requerido(cmbTalla.getValue(), "Seleccione la talla.");
        int anio = entero(txtAnio, "El año del modelo");
        int dorsal = entero(txtDorsal, "El dorsal");

        return switch (tipo) {
            case TITULAR -> new Titular(ident, talla, anio, dorsal, hincha,
                    requerido(cmbParches.getValue(), "Seleccione la cantidad de parches."),
                    cmbTipografia.getValue());
            case ALTERNATIVA -> new Alternativa(ident, talla, anio, dorsal, hincha,
                    cmbManga.getValue(), txtNombreDorsal.getText());
            case ESPECIAL -> new EdicionEspecial(ident, talla, anio, dorsal, hincha,
                    entero(txtSerie, "La serie limitada"), cmbCaja.getValue());
        };
    }

    private void mostrarPanelSegunTipo() {
        TipoCamiseta t = cmbTipo.getValue();
        mostrar(panelTitular, t == TipoCamiseta.TITULAR);
        mostrar(panelAlternativa, t == TipoCamiseta.ALTERNATIVA);
        mostrar(panelEspecial, t == TipoCamiseta.ESPECIAL);
        if (btnGuardar.getScene() != null) {
            btnGuardar.getScene().getWindow().sizeToScene();
        }
    }

    private void mostrar(javafx.scene.Node panel, boolean visible) {
        panel.setVisible(visible);
        panel.setManaged(visible);
    }

    private void actualizarPrecio() {
        TipoCamiseta t = cmbTipo.getValue();
        int precio = 0;
        if (t != null) {
            precio = switch (t) {
                case TITULAR -> Titular.PRECIO_BASE
                        + Titular.PRECIO_PARCHE * (cmbParches.getValue() == null ? 0 : cmbParches.getValue());
                case ALTERNATIVA -> Alternativa.PRECIO_BASE
                        + ("larga".equals(cmbManga.getValue()) ? Alternativa.RECARGO_MANGA_LARGA : 0);
                case ESPECIAL -> EdicionEspecial.PRECIO_BASE
                        + ("de lujo".equals(cmbCaja.getValue()) ? EdicionEspecial.RECARGO_CAJA_LUJO : 0);
            };
        }
        lblPrecio.setText("$" + formatoPesos.format(precio));
    }

    /** Si el RUT ya está registrado, completa nombre y teléfono (RF1: asociar a un cliente existente). */
    private void autocompletarCliente() {
        if (repositorio == null) return;
        try {
            Hincha h = repositorio.buscarHincha(Validador.rut(txtRut.getText()));
            if (h != null) {
                txtNombre.setText(h.getNombre());
                txtTelefono.setText(h.getTelefono());
            }
        } catch (IllegalArgumentException | SQLException ignorado) {
            // la validación completa se hace al guardar
        }
    }

    private <T> T requerido(T valor, String mensaje) {
        if (valor == null) throw new IllegalArgumentException(mensaje);
        return valor;
    }

    private int entero(TextField campo, String nombre) {
        try {
            return Integer.parseInt(campo.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(nombre + " debe ser un número entero.");
        }
    }

    /** Deja en blanco los datos de la camiseta; el cliente (RUT, nombre y teléfono) se conserva. */
    private void limpiarParaOtroPedido() {
        cmbTipo.setValue(null);
        txtIdentificador.clear();
        cmbTalla.setValue(null);
        txtAnio.clear();
        txtDorsal.clear();
        cmbParches.setValue(0);
        cmbTipografia.setValue(null);
        cmbManga.setValue(null);
        txtNombreDorsal.clear();
        txtSerie.clear();
        cmbCaja.setValue(null);
        cmbTipo.requestFocus();
    }

    private void ok(String mensaje) {
        lblMensaje.getStyleClass().setAll("label", "mensaje-ok");
        lblMensaje.setText(mensaje);
    }

    private void error(String mensaje) {
        lblMensaje.getStyleClass().setAll("label", "mensaje-error");
        lblMensaje.setText(mensaje);
    }

    private void cerrar() {
        ((Stage) btnGuardar.getScene().getWindow()).close();
    }
}
