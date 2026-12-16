package tcp;

import java.io.*;
import java.net.*;
import java.util.concurrent.CopyOnWriteArrayList;

import static java.nio.charset.StandardCharsets.UTF_8;

public class ScoreServer {

    // 用线程安全的集合保存各客户端的输出流，允许广播期间有客户端加入或断开。
    static final CopyOnWriteArrayList<PrintWriter> clients = new CopyOnWriteArrayList<>();

    public static void main(String[] args) throws IOException {
        // 在 9000 端口监听 TCP 连接。
        ServerSocket server = new ServerSocket(9000);
        System.out.println("TCP 服务端已启动，端口 9000");

        // 每个连接由独立线程处理，主线程继续等待新连接。
        while (true) {
            Socket client = server.accept();
            new Thread(() -> handle(client)).start();
        }
    }

    static void handle(Socket client) {
        try (client) {
            // 使用 UTF-8 建立文本输入输出流，并将输出流加入广播列表。
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(client.getInputStream(), UTF_8));
            PrintWriter out = new PrintWriter(client.getOutputStream(), true, UTF_8);
            clients.add(out);

            try {
                System.out.println("已连接 " + client.getPort());

                // 每行代表一条成绩，转发给所有已登记的客户端，包括上报者。
                String score;
                while ((score = in.readLine()) != null) {
                    System.out.println(score);
                    for (PrintWriter receiver : clients) {
                        receiver.println(score);
                    }
                }
            } finally {
                // 连接结束时移除输出流，外层 try 块退出时自动关闭套接字。
                clients.remove(out);
            }
        } catch (IOException e) {
            System.out.println("连接中断 " + client.getPort());
        }
    }
}
