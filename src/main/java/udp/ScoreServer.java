package udp;

import java.io.IOException;
import java.net.*;
import java.util.HashSet;
import java.util.Set;
import static java.nio.charset.StandardCharsets.UTF_8;

public class ScoreServer {
    public static void main(String[] args) throws IOException {
        // 初始化服务端，监听9001端口
        DatagramSocket server = new DatagramSocket(9001);
        // 保存所有客户端的IP地址和端口号
        Set<SocketAddress> clients = new HashSet<>();

        System.out.println("UDP 服务端已启动");

        // 持续接收客户端发送的数据报（成绩）
        while (true) {
            // 创建一个数据报对象，用于装载接收到的数据
            DatagramPacket packet = new DatagramPacket(new byte[2048], 2048);
            // 阻塞方法，等待客户端发送数据报，将数据报内容存入packet对象中
            server.receive(packet); 
            // 登记客户端并解析消息：将发送者的IP地址和端口号存入clients集合中
            clients.add(packet.getSocketAddress());     
            // 将收到的字节数组转换为字符串  原始字节数组   从下标0开始   读取的长度   编码解码方法
            String text = new String(packet.getData(), 0, packet.getLength(), UTF_8);  
            // 判断消息类型：如果是JOIN消息，则不进行广播，继续等待下一条消息；判定为成绩消息，继续执行，向所有客户端广播
            if (text.equals("JOIN")) {
                continue;
            }

            // 遍历所有客户端，广播成绩
            byte[] data = text.getBytes(UTF_8);

            for (SocketAddress address : clients) {
                server.send(new DatagramPacket(data, data.length, address));
            }
        }
    }
}