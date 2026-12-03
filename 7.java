import java.util.*;
import java.net.*;
import java.io.*;

public class tcpclient {
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in);
             Socket socket = new Socket("localhost", 998);
             DataInputStream in = new DataInputStream(socket.getInputStream());
             DataOutputStream out = new DataOutputStream(socket.getOutputStream())) {

            out.writeUTF("Connected to 127.0.0.1");
            System.out.println(in.readUTF());

            System.out.print("Enter the full path of the file: ");
            String path = scanner.nextLine();
            out.writeUTF(path);

            System.out.println(in.readUTF());
        } catch (IOException e) {
            System.out.println("IO: " + e.getMessage());
        }
    }
}
import java.net.*;
import java.io.*;
import java.nio.file.*;

public class tcpserver {
    public static void main(String[] args) {
        System.out.println("Server ready. Waiting for connection...");

        try (ServerSocket server = new ServerSocket(998);
             Socket socket = server.accept();
             DataInputStream in = new DataInputStream(socket.getInputStream());
             DataOutputStream out = new DataOutputStream(socket.getOutputStream())) {

            System.out.println(in.readUTF());
            out.writeUTF("Connected to server");

            String path = in.readUTF();
            System.out.println("Request received. Processing...");

            try {
                String content = new String(Files.readAllBytes(Paths.get(path)));
                out.writeUTF("File contents:\n" + content);
            } catch (IOException e) {
                out.writeUTF("Error: file not found or cannot be read.");
                System.out.println("Error reading file: " + e.getMessage());
            }
        } catch (IOException e) {
            System.out.println("IO: " + e.getMessage());
        } finally {
            System.out.println("Connection terminated.");
        }
    }
}
