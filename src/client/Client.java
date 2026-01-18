package client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import controller.Chatcontroller;

public class Client implements Runnable {
    private PrintWriter out;
    private BufferedReader in;
    private boolean done = false;
    private Socket client;
    private Chatcontroller guiController;
    private String ip;
    private int port;

    public Client(String ip, int port, Chatcontroller gui) {
        this.guiController = gui;
        this.ip = ip;
        this.port = port;
    }

    @Override
    public void run() {
        try {
            client = new Socket(ip, port);
            out = new PrintWriter(client.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(client.getInputStream()));

            String reply;
            // Listen for messages from the server
            while (!done && (reply = in.readLine()) != null) {
                // Instead of System.out.println, we send the message to the UI

                if (reply.startsWith("[USERLIST]")) {
                    String names = reply.replace("[USERLIST] ", "");
                    guiController.updateUserList(names);
                } else if (reply.startsWith("[MSG]")) {
                    String cleanReply = reply.replace("[MSG] ", "");

                    // 2. Split into 3 parts: Color, Name, and everything else (the Message)
                    String[] parts = cleanReply.split(" \\| ", 3);

                    if (parts.length == 3) {
                        String color = parts[0];
                        String name = parts[1];
                        String content = parts[2];
                        guiController.appendMessage(color, name, content);
                    }

                
                }else{
                    
                    guiController.appendMessage(reply, reply, reply);
                }
            }
        } catch (IOException e) {
            shutdown();
        }
    }

    // New method: The UI calls this when you click "Send"
    public void sendMessage(String message) {
        if (out != null) {
            out.println(message);
        }
    }

    public void shutdown() {
        done = true;
        try {
            if (in != null)
                in.close();
            if (out != null)
                out.close();
            if (client != null && !client.isClosed())
                client.close();
        } catch (IOException e) {
            // Ignore during cleanup
        }
    }
}