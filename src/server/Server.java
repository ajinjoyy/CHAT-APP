package server;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.*;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Server implements Runnable {

    private ConcurrentHashMap<String, ConnectionHandler> connections;
    private ServerSocket server;
    private boolean done = false;
    private ExecutorService pool;
    private Queue <String> availablecolours=new ArrayDeque<>(Arrays.asList(
    "#4e8dec", "#ccdb25", "#8b2c2c", "#0b9376",
    "#53047b", "#06D6A0", "#9e1f98", "#b3a61d",
    "#0077B6", "#3A86FF", "#8338EC", "#a3760c",
    "#77ff4d", "#F72585", "#f49090", "#ADB5BD",
    "#CED4DA", "#1b7eb7", "#E5E5E5", "#355e34"
));
private ConcurrentHashMap<String,String> assignedcolor =new ConcurrentHashMap<>();
private String defaultcolor="#e1ad04ef";
private String systemmessage="#bc0000";
private String usernotfound="#12006b";

    public Server() {
        connections = new ConcurrentHashMap<>();
        System.out.println("server is up and running");
    }

    @Override
    public void run() {
        try {
            server = new ServerSocket(9988);
            pool = Executors.newCachedThreadPool();

            while (!done) {
                System.out.println("waiting for clients");
                Socket client = server.accept();
                ConnectionHandler connection = new ConnectionHandler(client);

                pool.execute(connection);
            }

        } catch (IOException e) {
            // TODO
        }

    }
    //assign color to user, better readablity for users
    public void assignColor(String nickname){
        String colorchosen=availablecolours.poll();
        assignedcolor.put(nickname,colorchosen);
        availablecolours.add(colorchosen);
    }

    public void makeConnection(String nickname, ConnectionHandler connection) {
        connections.put(nickname, connection);
    }

    public void broadCastUserList(){
        String userlistmessage="[USERLIST] "+String.join(",", connections.keySet());
        broadCast(userlistmessage);
    }

    public void broadCast(String message) {
        for (ConnectionHandler ch : connections.values()) {
            ch.sendMessage(message);
        }
    }

    public void removeConnection(String nickname) {
        if (nickname != null) {
            connections.remove(nickname);
        }
    }

    public void shutdown() {

        done = true;
        try {
            if (server != null && !server.isClosed()) {
                server.close();
            }

            for (ConnectionHandler ch : connections.values()) {
                ch.shutdown();
            }

        } catch (IOException e) {

        }
    }

    class ConnectionHandler implements Runnable {
        private Socket client;
        private PrintWriter out;
        private BufferedReader in;
        private String nickname;

        public ConnectionHandler(Socket client) {
            this.client = client;
        }

        public void run() {
    try {
        in = new BufferedReader(new InputStreamReader(client.getInputStream()));
        out = new PrintWriter(client.getOutputStream(), true);
        out.println("enter your nickname:");
        nickname = in.readLine();
        
        if (nickname == null || nickname.trim().isEmpty()) {
            shutdown();
            return;
        }
        
        System.out.println("the nickname entered: " + nickname);
        makeConnection(nickname, this);
        assignColor(nickname);
        String formattedMessage = "[MSG] " + systemmessage + " | " +"[System]: " + nickname + " | " + " joined the chat!";
        broadCast(formattedMessage);
        broadCastUserList();

        String message;
        while ((message = in.readLine()) != null) {
            // 1. Handle Nickname Change
            if (message.startsWith("/nick ")) {
                String[] messageSplit = message.split(" ", 2);
                if (messageSplit.length == 2) {
                    String oldName = nickname;
                    removeConnection(oldName);
                    nickname = messageSplit[1];
                    makeConnection(nickname, this);
                    assignColor(nickname);
                    String formattMessage = "[MSG] " + systemmessage + " | " +"[System]: " + oldName + " renamed to "+ " | " + nickname;
                    broadCast(formattMessage);
                    broadCastUserList();
                }
            } 
            // 2. Handle Quitting
            else if (message.startsWith("/quit")) {
                broadCast( "[MSG] " + systemmessage + " | "+"[System]: " + nickname + " just left"+ " | " + "Bye,bye "+nickname);
                removeConnection(nickname);
                broadCastUserList();
                shutdown();
                break;
            } 
            // 3. Handle Private One-to-One Messaging
            else if (message.startsWith("/msg ")) {
                String[] messageSplit = message.split(" ", 3);
                if (messageSplit.length == 3) {
                    String targetName = messageSplit[1];
                    String privatemsg = messageSplit[2];

                    ConnectionHandler targetHandler = connections.get(targetName);
                    if (targetHandler != null) {
                        targetHandler.sendMessage("[MSG "+defaultcolor+" | " +"[Private from " + nickname + "]: "+ " | "+ privatemsg);
                        this.sendMessage("[MSG "+defaultcolor+" | " +"[Private to " + targetName + "]: " +  " | "+privatemsg);
                    } else {
                        this.sendMessage("[MSG "+usernotfound+" | "+"[System]: User " + targetName + " not found."+" | "+"make sure you typed name correctly");
                    }
                } else {
                    this.sendMessage("[MSG "+systemmessage+" | "+"[System]: Usage: /msg <nickname> <message>"+" | "+"make sure you typed name correctly");
                }
            } 
            // 4. Handle Regular Broadcast (Default)
            else {
                String color=assignedcolor.get(nickname);
                String broadmessage = "[MSG] " + color + " | " + nickname + " | " + message;
                broadCast(broadmessage);
            }
        }
    } catch (IOException e) {
        shutdown();
    }
}

        public void sendMessage(String message) {
            out.println(message);

        }

        public void shutdown() {
            try {
                if (in != null)
                    in.close();
                if (out != null)
                    out.close();
                if (client != null && !client.isClosed()) {
                    client.close();
                }
            } catch (IOException e) {
                // Ignore during cleanup
            }
        }

    }

    public static void main(String[] args) {
        Server server = new Server();
        server.run();
    }
}
