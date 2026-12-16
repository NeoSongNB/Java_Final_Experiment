package tcp;

import java.io.*;
import java.net.Socket;
import java.util.Scanner;
import static java.nio.charset.StandardCharsets.UTF_8;

public class ScoreClient {
    public static void main(String[] args) throws IOException {
        String name = args.length == 0 ? "ClientA" : args[0];
        Socket socket = new Socket("127.0.0.1", 9000);
        PrintWriter out = new PrintWriter(socket.getOutputStream(), true, UTF_8);
        BufferedReader in = new BufferedReader(
                new InputStreamReader(socket.getInputStream(), UTF_8));
        System.out.println(name + " 已连接 TCP，输入成绩后回车");

        // 等待键盘输入时，也能立即显示其他裁判上报的成绩。
        new Thread(() -> {
            Scanner keyboard = new Scanner(System.in);
            while (keyboard.hasNextLine()) {
                out.println(name + " | " + keyboard.nextLine());
            }
        }).start();

        String score;
        while ((score = in.readLine()) != null) {
            System.out.println("收到 " + score);
        }
    }
}
