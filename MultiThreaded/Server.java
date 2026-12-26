package MultiThreaded;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.util.function.Consumer;

public class Server {

    public Consumer<Socket> getConsumer() {
        return new Consumer<Socket>() {
            @Override
            public void accept(Socket clientSocket) {
                try {
                    PrintWriter toClient = new PrintWriter(clientSocket.getOutputStream(), true);
                    BufferedReader fromClient = new BufferedReader(
                            new InputStreamReader(clientSocket.getInputStream()));
                    toClient.println("Hello from server!");
                    String clientMessage = fromClient.readLine();
                    System.out.println("Client message: " + clientMessage);
                    clientSocket.close();
                    toClient.close();
                    fromClient.close();
                } catch (IOException e) {
                    System.out.println("IO Exception occurred while communicating with the client: ");
                }
            }
        };
    }

    public static void main(String[] args) {
        int port = 8080;
        Server server = new Server();
        try (ServerSocket socket = new ServerSocket(port)) {
            socket.setSoTimeout(10000);
            while (true) {
                try {
                    System.out.println("Waiting for client on port " + socket.getLocalPort() + "...");
                    Socket acceptedSocket = socket.accept();
                    Consumer<Socket> consumer = server.getConsumer();
                    Thread clientThread = new Thread(() -> consumer.accept(acceptedSocket));
                    clientThread.start();
                } catch (SocketTimeoutException e) {
                    System.out.println("Socket timed out!");
                }
            }
        } catch (IOException e) {
            System.out.println("IO Exception occurred while setting up the server: ");
        }

    }
}
