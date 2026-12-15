package watches;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class Review {
    public static void main(String[] args) throws IOException {
        Map<String, List<String>> reviews = new TreeMap<>();
        try (BufferedReader in = Files.newBufferedReader(Path.of("data/Watches.txt"))) {
            String product = "";
            String line;
            while ((line = in.readLine()) != null) {
                // 同一条评论中，商品编号出现在用户编号之前。
                if (line.startsWith("product/productId: ")) {
                    product = line.substring("product/productId: ".length()).trim();
                } else if (line.startsWith("review/userId: ")) {
                    String user = line.substring("review/userId: ".length()).trim();
                    if (!user.equals("unknown") && !product.equals("unknown")) {
                        reviews.computeIfAbsent(user, k -> new ArrayList<>()).add(product);
                    }
                }
            }
        }

        // TreeMap 已按用户排序。每个用户的商品单独排序，保留重复评论。
        int count = 0;
        try (BufferedWriter out = Files.newBufferedWriter(Path.of("data/review.txt"))) {
            for (String user : reviews.keySet()) {
                List<String> products = reviews.get(user);
                Collections.sort(products);
                for (String product : products) {
                    out.write(user + ";" + product);
                    out.newLine();
                    count++;
                }
            }
        }
        System.out.println("review.txt 共 " + count + " 条评论，" + reviews.size() + " 位用户");
    }
}
