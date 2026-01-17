package controller;

import client.Client;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;


public class Chatcontroller {
    
    @FXML private TextArea chatArea;
    @FXML private TextField messageField;
    @FXML private ListView userList;

    private Client client;

    
    public void setClient(Client client) {
        this.client = client;
    }

    
    public void appendMessage(String message) {
        Platform.runLater(() -> {
            chatArea.appendText(message + "\n");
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