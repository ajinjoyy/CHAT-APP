import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import client.Client;
import controller.Chatcontroller;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {
            //  Load the FXML UI Layout
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/resources/chatGUI.fxml"));
            Parent root = loader.load();

            // Access the Controller created by the FXMLLoader
            Chatcontroller guiController = loader.getController();


            Client networkClient = new Client("127.0.0.1", 9988, guiController);

            guiController.setClient(networkClient);

            //  Start the Networking Thread
            Thread networkThread = new Thread(networkClient);
            // setDaemon(true) ensures the thread closes when the window is closed
            networkThread.setDaemon(true); 
            networkThread.start();

            //  Display the Window
            primaryStage.setTitle("Java Secure Chat");
            primaryStage.setScene(new Scene(root));
            primaryStage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {

        launch(args);
    }
}