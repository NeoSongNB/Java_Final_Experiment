package tcp;

import java.io.*;
import java.net.*;
import java.util.concurrent.CopyOnWriteArrayList;
import static java.nio.charset.StandardCharsets.UTF_8;

public class ScoreServer {
    // 一个客户端对应一个输出流。广播时，其他线程也可能添加或移除客户端。
    static final CopyOnWriteArrayList<PrintWriter> clients = new CopyOnWriteArrayList<>();

    public static void main(String[] args) throws IOException {
        ServerSocket server = new ServerSocket(9000);
        System.out.println("TCP 服务端已启动，端口 9000");
        while (true) {
            Socket client = server.accept();
            // 读取成绩会阻塞，交给新线程，主线程继续接受下一个连接。
            new Thread(() -> handle(client)).start();
        }
    }

    static void handle(Socket client) {
        try (client) {
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(client.getInputStream(), UTF_8));
            PrintWriter out = new PrintWriter(client.getOutputStream(), true, UTF_8);
            clients.add(out);
            try {
                System.out.println("已连接 " + client.getPort());
                String score;
                // TCP 是字节流，约定用换行符划分每一条成绩。
                while ((score = in.readLine()) != null) {
                    System.out.println(score);
                    for (PrintWriter receiver : clients) {
                        receiver.println(score); // 包括刚才上报的客户端
                    }
                }
            } finally {
                clients.remove(out);
            }
        } catch (IOException e) {
            System.out.println("连接中断 " + client.getPort());
        }
    }
}
