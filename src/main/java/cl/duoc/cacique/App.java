package cl.duoc.cacique;

import cl.duoc.cacique.controller.MainController;
import cl.duoc.cacique.dao.CamisetaDAOImpl;
import cl.duoc.cacique.repository.CamisetaRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {

    @Override
    public void start(Stage stage) throws IOException {
          //   Único lugar que conoce la implementación concreta del DAO: se inyecta al Repository
        CamisetaRepository repositorio = new CamisetaRepository(new CamisetaDAOImpl());

        FXMLLoader loader = new FXMLLoader(App.class.getResource("view/main-view.fxml"));
        loader.setControllerFactory(tipo -> crearControlador(tipo, repositorio));
        Scene scene = new Scene(loader.load());
        stage.setTitle("Indumentaria del Cacique — Pedidos de estampado");
        stage.setScene(scene);
        stage.show();
    }

    /** Fábrica de controladores: al principal le entrega el Repository ya construido. */
    private static Object crearControlador(Class<?> tipo, CamisetaRepository repositorio) {
        if (tipo == MainController.class) {
            return new MainController(repositorio);
        }
        try {
            return tipo.getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("No se pudo crear el controlador " + tipo.getName(), e);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
