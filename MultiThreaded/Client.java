package MultiThreaded;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.Socket;

public class Client {

    public Runnable getRunnable() {
        return new Runnable() {
            @Override
            public void run() {
                int port = 8080;
                try{
                    InetAddress address = InetAddress.getByName("localhost");
                    try (Socket socket = new Socket(address, port)) {
                        PrintWriter toServer = new PrintWriter(socket.getOutputStream(), true);
                        BufferedReader fromServer = new BufferedReader(new InputStreamReader(socket.getInputStream()));

                        toServer.println("Hello from client!");
                        String response = fromServer.readLine();
                        System.out.println("Server response: " + response);
                    }
                    catch (IOException e) {
                        System.out.println("IO Exception occurred while communicating with the server: ");
                    }
                }
                catch (Exception e){
                    System.out.println("Exception occurred while connecting to the server: ");
                }
            }
        };
    }

    public static void main(String[] args) {
        Client client = new Client();
        for (int i = 0; i < 100; i++) {
            try {
                Thread thread = new Thread(client.getRunnable());
                thread.start();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
