package udp;

import java.io.IOException;
import java.net.*;
import java.util.HashSet;
import java.util.Set;

import static java.nio.charset.StandardCharsets.UTF_8;

public class ScoreServer {

    public static void main(String[] args) throws IOException {
        // 在 9001 端口接收 UDP 数据报，用集合保存客户端的 IP 地址和端口。
        DatagramSocket server = new DatagramSocket(9001);
        Set<SocketAddress> clients = new HashSet<>();
        System.out.println("UDP 服务端已启动");

        while (true) {
            // 接收数据报，登记发送方地址，并按实际接收长度解码消息。
            DatagramPacket packet = new DatagramPacket(new byte[2048], 2048);
            server.receive(packet);
            clients.add(packet.getSocketAddress());
            String text = new String(packet.getData(), 0, packet.getLength(), UTF_8);

            // JOIN 仅用于登记客户端地址，不参与成绩广播。
            if (text.equals("JOIN")) {
                continue;
            }

            // 成绩只编码一次，再为每个已登记的地址封装并发送数据报。
            byte[] data = text.getBytes(UTF_8);
            for (SocketAddress address : clients) {
                server.send(new DatagramPacket(data, data.length, address));
            }
        }
    }
}
