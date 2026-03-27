🚀 Java Multi-Client Chat Application
A robust, multi-threaded chat system built with Java, leveraging Socket Programming for real-time communication and JavaFX for a modern, responsive user interface.

🛠 Tech Stack
Language: Java 17+

Networking: Java Sockets (TCP/IP)

UI Framework: JavaFX (with FXML)

Concurrency: Thread Pools (ExecutorService) and threadsafe data structures.

✨ Key Features
Public Global Chat: Real-time messaging accessible to all connected clients.

Private Conversations: Secure one-on-one messaging using unique session identifiers.

Dynamic Nicknames: Users can change their display name mid-session without disconnecting.

Color-Themed Usernames: Every user is assigned a distinct color hash to make the conversation easy to follow at a glance.

Thread-Safe Architecture: Uses ConcurrentHashMap to manage active user sessions and prevent data corruption.

🏗 System Architecture
The application follows a Client-Server Architecture:

The Server: Acts as a central hub. It listens for new connections, manages a thread pool for active clients, and broadcasts messages based on protocol headers (Public vs. Private).

The Client: A JavaFX application that maintains a persistent socket connection. It uses asynchronous tasks to keep the UI responsive while waiting for incoming server data.
