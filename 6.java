import java.net.*;
import java.io.*;
public class UDPClient {
    public static void main(String[] args) {
}
}
DatagramSocket socket = null;
try {
    socket = new DatagramSocket(998);
    byte[] buffer = new byte[1000];
    DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
    System.out.println("Waiting for server...");
    socket.receive(packet);
    String message = new String(packet.getData(), 0, packet.getLength());
    System.out.println("Message: " + message);
} catch (SocketException e) {
    System.out.println("Socket: " + e.getMessage());
} catch (IOException e) {
    System.out.println("IO: " + e.getMessage());
} finally {
    if (socket != null) socket.close();
}
}
}
import java.net.*;
import java.io.*;
import java.util.Scanner;
public class UDPServer {
    public static void main(String[] args) {
}
}
DatagramSocket socket = null;
try (Scanner scanner = new Scanner(System.in)) {
    socket = new DatagramSocket(999);
    System.out.println("Server ready.");
    System.out.print("Enter message to send: ");
    byte[] buffer = scanner.nextLine().getBytes();
    DatagramPacket packet = new DatagramPacket(
        buffer, buffer.length, InetAddress.getLocalHost(), 998);
    socket.send(packet);
    System.out.println("Message sent. Connection terminated.");
} catch (SocketException e) {
    System.out.println("Socket: " + e.getMessage());
} catch (IOException e) {
    System.out.println("IO: " + e.getMessage());
} finally {
    if (socket != null) socket.close();
}}}
