package cl.duoc.cacique.controller;

import cl.duoc.cacique.App;
import cl.duoc.cacique.exception.ReglaNegocioException;
import cl.duoc.cacique.model.Camiseta;
import cl.duoc.cacique.model.TipoCamiseta;
import cl.duoc.cacique.repository.CamisetaRepository;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.function.Function;

/** Vista principal: tabla, búsqueda en tiempo real, filtro por tipo, indicadores y navegación al formulario. */
public class MainController {

    private static final String TODOS = "Todos";

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroTipo;
    @FXML private Button btnNuevo;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;
    @FXML private Button btnAvanzar;
    @FXML private Label lblIndicadores;
    @FXML private Label lblMensaje;
    @FXML private Label lblResumen;
    @FXML private TableView<Camiseta> tblCamisetas;
    @FXML private TableColumn<Camiseta, Integer> colId;
    @FXML private TableColumn<Camiseta, String> colIdentificador;
    @FXML private TableColumn<Camiseta, String> colTipo;
    @FXML private TableColumn<Camiseta, String> colTalla;
    @FXML private TableColumn<Camiseta, Integer> colAnio;
    @FXML private TableColumn<Camiseta, Integer> colDorsal;
    @FXML private TableColumn<Camiseta, String> colCliente;
    @FXML private TableColumn<Camiseta, String> colPersonalizacion;
    @FXML private TableColumn<Camiseta, Integer> colPrecio;
    @FXML private TableColumn<Camiseta, String> colEstado;

    private final CamisetaRepository repositorio;
    private final ObservableList<Camiseta> camisetas = FXCollections.observableArrayList();
    private final FilteredList<Camiseta> filtradas = new FilteredList<>(camisetas, c -> true);
    private final NumberFormat formatoPesos = NumberFormat.getInstance(Locale.forLanguageTag("es-CL"));

    /** El Repository se inyecta desde App (el controlador no conoce el DAO ni la base de datos). */
    public MainController(CamisetaRepository repositorio) {
        this.repositorio = repositorio;
    }

    @FXML
    private void initialize() {
        // I3: selector Todos + cada tipo
        cmbFiltroTipo.getItems().add(TODOS);
        for (TipoCamiseta t : TipoCamiseta.values()) {
            cmbFiltroTipo.getItems().add(t.toString());
        }
        cmbFiltroTipo.setValue(TODOS);

        // RF3 + I3: la búsqueda y el filtro por tipo se combinan y actualizan sin confirmar
        txtBuscar.textProperty().addListener((o, a, b) -> aplicarFiltro());
        cmbFiltroTipo.valueProperty().addListener((o, a, b) -> aplicarFiltro());

        configurarTabla();
        SortedList<Camiseta> ordenadas = new SortedList<>(filtradas);
        ordenadas.comparatorProperty().bind(tblCamisetas.comparatorProperty());
        tblCamisetas.setItems(ordenadas);
        tblCamisetas.setPlaceholder(new Label("No hay camisetas que coincidan."));
        configurarBotones();

        recargar();
    }

    // =====================================================================
    //  Tabla, filtro e indicadores
    // =====================================================================
    private void configurarTabla() {
        columna(colId, Camiseta::getId);
        columna(colIdentificador, Camiseta::getIdentificador);
        columna(colTipo, c -> c.getTipo().toString());
        columna(colTalla, c -> c.getTalla().name());
        columna(colAnio, Camiseta::getAnio);
        columna(colDorsal, Camiseta::getDorsal);
        columna(colCliente, c -> c.getHincha().getNombre() + " (" + c.getHincha().getRut() + ")");
        columna(colPersonalizacion, Camiseta::describirPersonalizacion);              // polimorfismo
        columna(colPrecio, Camiseta::calcularServicio);                               // polimorfismo
        colPrecio.setCellFactory(tc -> new TableCell<Camiseta, Integer>() {
            @Override
            protected void updateItem(Integer valor, boolean vacio) {
                super.updateItem(valor, vacio);
                setText(vacio || valor == null ? null : "$" + formatoPesos.format(valor));
            }
        });
        columna(colEstado, c -> c.getEstado().getTexto());

        // I2: estilo distinto por estado
        tblCamisetas.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(Camiseta c, boolean empty) {
                super.updateItem(c, empty);
                getStyleClass().removeAll("fila-recibida", "fila-estampado", "fila-lista", "fila-entregada");
                if (!empty && c != null) {
                    getStyleClass().add(switch (c.getEstado()) {
                        case RECIBIDA -> "fila-recibida";
                        case EN_ESTAMPADO -> "fila-estampado";
                        case LISTA_PARA_RETIRO -> "fila-lista";
                        case ENTREGADA -> "fila-entregada";
                    });
                }
            }
        });
    }

    private <T> void columna(TableColumn<Camiseta, T> col, Function<Camiseta, T> f) {
        col.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(f.apply(d.getValue())));
    }

    /** Editar, Eliminar y Avanzar solo están habilitados con una camiseta activa seleccionada. */
    private void configurarBotones() {
        BooleanBinding sinActiva = Bindings.createBooleanBinding(() -> {
            Camiseta c = tblCamisetas.getSelectionModel().getSelectedItem();
            return c == null || !c.estaActiva();
        }, tblCamisetas.getSelectionModel().selectedItemProperty());
        btnEditar.disableProperty().bind(sinActiva);
        btnEliminar.disableProperty().bind(sinActiva);
        btnAvanzar.disableProperty().bind(sinActiva);
    }

    private void aplicarFiltro() {
        String texto = txtBuscar.getText();
        TipoCamiseta tipo = tipoSeleccionado();
        filtradas.setPredicate(c -> tipo == null ? c.coincide(texto) : c.coincide(texto, tipo));
    }

    private TipoCamiseta tipoSeleccionado() {
        String elegido = cmbFiltroTipo.getValue();
        for (TipoCamiseta t : TipoCamiseta.values()) {
            if (t.toString().equals(elegido)) {
                return t;
            }
        }
        return null;   // Todos
    }

    /** Lee de la base de datos y refresca tabla e indicadores. */
    private void recargar() {
        try {
            repositorio.cargar();
            camisetas.setAll(repositorio.getCamisetas());
            actualizarIndicadores();
        } catch (SQLException e) {
            error("No se pudo cargar el listado. Revise que MySQL esté activo y la conexión configurada. Detalle: "
                    + e.getMessage());
        } catch (IllegalArgumentException e) {
            error("Hay datos inválidos en la base de datos. Detalle: " + e.getMessage());
        }
    }

    /** I4: cantidad de elementos registrados y suma de su valor calculado. */
    private void actualizarIndicadores() {
        lblIndicadores.setText("Camisetas registradas: " + repositorio.getCamisetas().size()
                + "\nValor total de servicios: $" + formatoPesos.format(repositorio.valorTotal()));

        StringBuilder sb = new StringBuilder();
        for (TipoCamiseta t : TipoCamiseta.values()) {
            sb.append(t.name().charAt(0)).append(t.name().substring(1).toLowerCase())
                    .append(": ").append(repositorio.cantidadActivas(t)).append("/").append(t.getMaxActivas())
                    .append("\n");
        }
        lblResumen.setText(sb.toString().stripTrailing());
    }

    // =====================================================================
    //  Acciones
    // =====================================================================
    @FXML
    private void onNuevo() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        Camiseta seleccionada = seleccionada("editar");
        if (seleccionada == null) return;
        if (!seleccionada.estaActiva()) {
            error("No se puede editar una camiseta ya entregada.");
            return;
        }
        abrirFormulario(seleccionada);
    }

    @FXML
    private void onEliminar() {
        Camiseta seleccionada = seleccionada("eliminar");
        if (seleccionada == null) return;
        if (!seleccionada.estaActiva()) {
            error("No se puede eliminar una camiseta ya entregada.");
            return;
        }
        Alert confirmar = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar la camiseta " + seleccionada.getIdentificador() + "?", ButtonType.YES, ButtonType.NO);
        confirmar.setHeaderText(null);
        if (confirmar.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) {
            return;
        }
        try {
            repositorio.eliminar(seleccionada);
            camisetas.setAll(repositorio.getCamisetas());
            actualizarIndicadores();
            ok("Camiseta eliminada.");
        } catch (ReglaNegocioException e) {
            error(e.getMessage());
        } catch (SQLException | IllegalArgumentException e) {
            error("No se pudo eliminar la camiseta. Detalle: " + e.getMessage());
        }
    }

    /** Recibida -> En estampado -> Lista para retiro -> Entregada. */
    @FXML
    private void onAvanzarEstado() {
        Camiseta seleccionada = seleccionada("avanzar de estado");
        if (seleccionada == null) return;
        try {
            repositorio.avanzarEstado(seleccionada);
            camisetas.setAll(repositorio.getCamisetas());
            actualizarIndicadores();
            ok("Estado actualizado correctamente.");
        } catch (ReglaNegocioException e) {
            error(e.getMessage());
        } catch (SQLException | IllegalArgumentException e) {
            error("No se pudo cambiar el estado. Detalle: " + e.getMessage());
        }
    }

    /** Abre la vista secundaria como ventana modal y le transfiere el repositorio y la camiseta a editar. */
    private void abrirFormulario(Camiseta camiseta) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("view/formulario-view.fxml"));
            Parent raiz = loader.load();
            FormularioController formulario = loader.getController();
            formulario.configurar(repositorio, camiseta);

            Stage ventana = new Stage();
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.initOwner(tblCamisetas.getScene().getWindow());
            ventana.setTitle(camiseta == null ? "Registrar camiseta" : "Editar camiseta");
            ventana.setScene(new Scene(raiz));
            ventana.showAndWait();

            if (formulario.isGuardado()) {
                camisetas.setAll(repositorio.getCamisetas());
                actualizarIndicadores();
                ok(formulario.getMensajeResultado());
            }
        } catch (IOException e) {
            Throwable causa = e.getCause() != null ? e.getCause() : e;
            error("No se pudo abrir el formulario: " + e.getMessage() + " (" + causa + ")");
        }
    }

    // =====================================================================
    //  Utilidades
    // =====================================================================
    private Camiseta seleccionada(String accion) {
        Camiseta c = tblCamisetas.getSelectionModel().getSelectedItem();
        if (c == null) {
            error("Seleccione una camiseta de la tabla para " + accion + ".");
        }
        return c;
    }

    private void ok(String mensaje) {
        lblMensaje.getStyleClass().setAll("label", "mensaje", "mensaje-ok");
        lblMensaje.setText(mensaje);
    }

    private void error(String mensaje) {
        lblMensaje.getStyleClass().setAll("label", "mensaje", "mensaje-error");
        lblMensaje.setText(mensaje);
    }
}
