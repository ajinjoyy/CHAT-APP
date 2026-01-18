package controller;

import client.Client;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.paint.Color;
import javafx.scene.text.TextFlow;
import javafx.scene.text.Text;


public class Chatcontroller {
    
    @FXML private TextFlow chatArea;
    @FXML private TextField messageField;
    @FXML private ListView userList;
    @FXML private ScrollPane scrollPane;

    private Client client;

    
    public void setClient(Client client) {
        this.client = client;
    }

    
    @FXML private TextFlow chatFlow; // Replace TextArea with TextFlow

public void appendMessage(String colorHex, String name, String content) {
    Platform.runLater(() -> {
        chatFlow.setStyle("-fx-background-color: transparent;");
        // 1. Create the Name Text
        Text nameText = new Text(name + ": ");
        try {
            nameText.setFill(Color.web(colorHex));
        } catch (Exception e) {
            nameText.setFill(Color.BLACK); // Fallback if color code is weird
        }
        nameText.setStyle("-fx-font-weight: 800; -fx-font-size: 20px; -fx-font-family: 'Segoe UI Semibold';");

        // 2. Create the Message Text
        Text msgText = new Text(content + "\n");
        msgText.setStyle("-fx-font-size: 20px;");

        // 3. Add both to the Flow
        chatFlow.getChildren().addAll(nameText, msgText);

        // 4. Smooth Auto-Scroll to bottom
        chatFlow.heightProperty().addListener((observable, oldValue, newValue) -> {
            scrollPane.setVvalue(1.0);
        });
    });
}
    public void updateUserList(String names){
        Platform.runLater(() ->{
            String[] namesarray=names.split(",");
            userList.getItems().setAll((Object[]) namesarray);
        });
        
    }

    //  message send
    @FXML
    public void onSend() {
        String text = messageField.getText();
        if (text != null && !text.isEmpty()) {
            client.sendMessage(text); 
            messageField.clear();    
        }
    }
}