
import java.io.*;
import java.net.*;

public class Client {
    private static final String SERVER_IP = "127.0.0.1";

    public static void main(String[] args) {
        int port;

        // read port from file
        try (BufferedReader br = new BufferedReader(new FileReader("server_port.txt"))) {
            port = Integer.parseInt(br.readLine().trim());
        } catch (IOException e) {
            System.out.println("❌ Could not read server_port.txt. Start the server first!");
            return;
        }

        while (true) {
            try (Socket socket = new Socket(SERVER_IP, port);
                 BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                 PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                 BufferedReader userInput = new BufferedReader(new InputStreamReader(System.in))) {

                System.out.println("✅ Connected to server on port " + port);

                // thread to read messages from server
                Thread reader = new Thread(() -> {
                    try {
                        String line;
                        while ((line = in.readLine()) != null) {
                            System.out.println(line);
                        }
                    } catch (IOException e) {
                        System.out.println("Connection closed.");
                    }
                });
                reader.setDaemon(true);
                reader.start();

                // send user input
                String userLine;
                while ((userLine = userInput.readLine()) != null) {
                    out.println(userLine);
                    if (userLine.equalsIgnoreCase("/exit")) break;
                }
                break;

            } catch (IOException e) {
                System.out.println("⏳ Waiting for server... retrying in 2s");
                try { Thread.sleep(2000); } catch (InterruptedException ignored) {}
            }
        }
    }
}



