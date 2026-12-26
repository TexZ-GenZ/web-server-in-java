package SingleThreaded;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;

public class Server {

    public void run() throws IOException {
        int port = 8080;

        try (ServerSocket socket = new ServerSocket(port)) {
            socket.setSoTimeout(10000);
            while (true) {
                System.out.println("Waiting for client on port " + socket.getLocalPort() + "...");
                try (Socket acceptedSocket = socket.accept()) {
                    System.out.println("Just connected to " + acceptedSocket.getRemoteSocketAddress());

                    PrintWriter toClient = new PrintWriter(acceptedSocket.getOutputStream(), true);
                    BufferedReader fromClient = new BufferedReader(
                            new InputStreamReader(acceptedSocket.getInputStream()));

                    String clientMessage = fromClient.readLine();
                    System.out.println("Client message: " + clientMessage);
                    toClient.println("Hello from server!\n");

                } catch (SocketTimeoutException e) {
                    System.out.println("No client connected. Continuing...");
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public static void main(String[] args) {
        Server server = new Server();
        try {
            server.run();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}