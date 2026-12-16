package udp;

import java.io.IOException;
import java.net.*;
import java.util.Scanner;

import static java.nio.charset.StandardCharsets.UTF_8;

public class ScoreClient {

    public static void main(String[] args) throws IOException {
        // 创建 UDP 套接字，指定本机服务端的地址和端口。
        String name = args[0];
        DatagramSocket socket = new DatagramSocket();
        socket.connect(InetAddress.getByName("127.0.0.1"), 9001);

        // 发送 JOIN 登记本地地址和端口，以便在首次上报前就能接收广播。
        send(socket, "JOIN");

        // 创建独立线程接收广播，避免控制台输入阻塞消息接收。
        new Thread(() -> {
            try {
                while (true) {
                    DatagramPacket packet = new DatagramPacket(new byte[2048], 2048);
                    socket.receive(packet);
                    System.out.println(
                            new String(packet.getData(), 0, packet.getLength(), UTF_8));
                }
            } catch (IOException e) {
                System.out.println(e.getMessage());
            }
        }).start();

        // 主线程逐行读取控制台输入，将客户端名称和成绩一起上报。
        Scanner scanner = new Scanner(System.in);
        while (scanner.hasNextLine()) {
            send(socket, name + " | " + scanner.nextLine());
        }
    }

    // 将消息编码为 UTF-8 字节，封装成数据报发往指定的服务端。
    static void send(DatagramSocket socket, String text) throws IOException {
        byte[] data = text.getBytes(UTF_8);
        socket.send(new DatagramPacket(data, data.length));
    }
}
