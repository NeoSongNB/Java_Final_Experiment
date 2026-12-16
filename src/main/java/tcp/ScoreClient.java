package tcp;

import java.io.*;
import java.net.Socket;
import java.util.Scanner;

import static java.nio.charset.StandardCharsets.UTF_8;

public class ScoreClient {

    public static void main(String[] args) throws IOException {
        // 连接本机 TCP 服务端，使用 UTF-8 文本流收发成绩。
        String name = args[0];
        Socket socket = new Socket("127.0.0.1", 9000);
        PrintWriter out = new PrintWriter(socket.getOutputStream(), true, UTF_8);
        BufferedReader in = new BufferedReader(
                new InputStreamReader(socket.getInputStream(), UTF_8));
        System.out.println(name + " 已连接 TCP，输入成绩后回车");

        // 子线程逐行读取控制台输入，将客户端名称和成绩一起上报。
        new Thread(() -> {
            Scanner keyboard = new Scanner(System.in);
            while (keyboard.hasNextLine()) {
                out.println(name + " | " + keyboard.nextLine());
            }
        }).start();

        // 主线程持续接收并显示服务端广播的成绩，直到连接关闭。
        String score;
        while ((score = in.readLine()) != null) {
            System.out.println("收到 " + score);
        }
    }
}
