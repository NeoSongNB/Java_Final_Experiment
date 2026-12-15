package udp;

import java.io.IOException;
import java.net.*;
import java.util.Scanner;
import static java.nio.charset.StandardCharsets.UTF_8;

public class ScoreClient {
    public static void main(String[] args) throws IOException {
        String name = args[0];
        DatagramSocket socket = new DatagramSocket();
        // connect 只设定收发对象。登记、发成绩、收广播都用同一个本地端口。
        socket.connect(InetAddress.getByName("127.0.0.1"), 9001);
        send(socket, "JOIN");
        System.out.println(name + " 已发送 UDP 登记，输入成绩后回车");

        new Thread(() -> {
            Scanner keyboard = new Scanner(System.in);
            try {
                while (keyboard.hasNextLine()) {
                    send(socket, name + " | " + keyboard.nextLine());
                }
            } catch (IOException e) {
                System.out.println(e.getMessage());
            }
        }).start();

        while (true) {
            DatagramPacket packet = new DatagramPacket(new byte[2048], 2048);
            socket.receive(packet);
            // 缓冲区通常比成绩长，只解码本次实际收到的字节。
            String score = new String(packet.getData(), 0, packet.getLength(), UTF_8);
            System.out.println("收到 " + score);
        }
    }

    static void send(DatagramSocket socket, String text) throws IOException {
        byte[] data = text.getBytes(UTF_8);
        socket.send(new DatagramPacket(data, data.length));
    }
}
