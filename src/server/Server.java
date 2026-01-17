package server;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Server implements Runnable {

    private ConcurrentHashMap<String, ConnectionHandler> connections;
    private ServerSocket server;
    private boolean done = false;
    private ExecutorService pool;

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
        broadCast("[System]: " + nickname + " joined the chat!");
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
                    broadCast("[System]: " + oldName + " renamed to " + nickname);
                    broadCastUserList();
                }
            } 
            // 2. Handle Quitting
            else if (message.startsWith("/quit")) {
                broadCast("[System]: " + nickname + " just left");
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
                        targetHandler.sendMessage("[Private from " + nickname + "]: " + privatemsg);
                        this.sendMessage("[Private to " + targetName + "]: " + privatemsg);
                    } else {
                        this.sendMessage("[System]: User " + targetName + " not found.");
                    }
                } else {
                    this.sendMessage("[System]: Usage: /msg <nickname> <message>");
                }
            } 
            // 4. Handle Regular Broadcast (Default)
            else {
                String formattedMessage = nickname + ": " + message;
                broadCast(formattedMessage);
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
