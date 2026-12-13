package ecogo;

import ecogo.controller.MainController;
import ecogo.dao.ClienteBDDAO;
import ecogo.dao.MaterialBDDAO;
import ecogo.repository.MaterialRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.net.URL;

public class App extends Application {

    private static final String VISTA_PRINCIPAL = "/ecogo/view/main-view.fxml";

    @Override
    public void start(Stage stage) throws Exception{
        URL vista = App.class.getResource(VISTA_PRINCIPAL);
        if (vista == null){
            throw new IllegalStateException("No se encontró la vista principal: " + VISTA_PRINCIPAL);
        }
        FXMLLoader loader = new FXMLLoader(vista);
        Parent root = loader.load();

        MaterialRepository repository = new MaterialRepository(new MaterialBDDAO(), new ClienteBDDAO());
        MainController controller = loader.getController();
        controller.setRepository(repository);

        stage.setTitle("ECO GO");
        stage.setScene(new Scene(root));
        stage.show();
    }
}
