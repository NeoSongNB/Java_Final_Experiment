package udp;

import java.io.IOException;
import java.net.*;
import java.util.Scanner;
import static java.nio.charset.StandardCharsets.UTF_8;

public class ScoreClient {
    public static void main(String[] args) throws IOException {
        // 初始化客户端
        String name = args.length == 0 ? "ClientA" : args[0];      // 获取启动程序时传入的客户端名称
        DatagramSocket socket = new DatagramSocket();              // 创建UDP套接字，由系统分配本地端口
        socket.connect(InetAddress.getByName("127.0.0.1"), 9001);  // 指定默认通信对象为本机服务端的9001端口

        send(socket, "JOIN");                                      // 向服务端登记：发送JOIN消息，让服务端将自己的地址加入clients集合
        System.out.println(name + " 已发送 UDP 登记请求，输入成绩后回车");

        // 创建子线程：接收广播
        new Thread(() -> {
            try {
                while (true) {
                    DatagramPacket packet = new DatagramPacket(new byte[2048], 2048);

                    socket.receive(packet);

                    System.out.println("收到 " + new String(packet.getData(), 0, packet.getLength(), UTF_8));
                }
            } catch (IOException e) {
                System.out.println(e.getMessage());
            }
        }).start();

        // 主线程：输入并发送成绩
        Scanner scanner = new Scanner(System.in);

        while (scanner.hasNextLine()) {
            send(socket, name + " | " + scanner.nextLine());       // 发送成绩到服务端，由服务端广播给所有客户端
        }
    }
    // 封装发送方法：字符串 -> 字节数组 -> 数据报 -> 发送
    static void send(DatagramSocket socket, String text) throws IOException {
        byte[] data = text.getBytes(UTF_8);
        socket.send(new DatagramPacket(data, data.length));
    }
}