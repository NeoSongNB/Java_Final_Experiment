package udp;

import java.io.IOException;
import java.net.*;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import static java.nio.charset.StandardCharsets.UTF_8;

public class ScoreServer {
    // 同一台电脑的三个客户端 IP 相同，用 IP 和端口一起区分。
    static final Set<SocketAddress> clients = ConcurrentHashMap.newKeySet();

    public static void main(String[] args) throws IOException {
        DatagramSocket server = new DatagramSocket(9001);
        System.out.println("UDP 服务端已启动，端口 9001");
        while (true) {
            DatagramPacket packet = new DatagramPacket(new byte[2048], 2048);
            server.receive(packet);
            clients.add(packet.getSocketAddress());
            String text = new String(packet.getData(), 0, packet.getLength(), UTF_8);

            // UDP 没有 accept()。先登记地址，让还没上报的裁判也能收到广播。
            if (text.equals("JOIN")) {
                System.out.println("已登记 " + packet.getPort());
            } else {
                new Thread(() -> broadcast(server, text)).start();
            }
        }
    }

    static void broadcast(DatagramSocket server, String score) {
        System.out.println(score);
        byte[] data = score.getBytes(UTF_8);
        try {
            for (SocketAddress address : clients) {
                server.send(new DatagramPacket(data, data.length, address));
            }
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }
}
