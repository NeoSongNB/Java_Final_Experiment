package watches;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Review {

    // 每条评论只保留用户 ID 和商品 ID。
    private record ReviewEntry(String userId, String productId) {}

    public static void main(String[] args) throws IOException {
        String productPrefix = "product/productId: ";
        String userPrefix = "review/userId: ";
        List<ReviewEntry> reviews = new ArrayList<>();

        // 逐行读取原始评论，先暂存商品 ID，读到用户 ID 时再配对。
        try (BufferedReader reader = Files.newBufferedReader(Path.of("data/Watches.txt"))) {
            String productId = null;
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith(productPrefix)) {
                    productId = line.substring(productPrefix.length()).trim();
                } else if (line.startsWith(userPrefix)) {
                    String userId = line.substring(userPrefix.length()).trim();

                    // 过滤缺少商品 ID 或任一 ID 为 unknown 的记录。
                    if (productId != null
                            && !productId.equals("unknown")
                            && !userId.equals("unknown")) {
                        reviews.add(new ReviewEntry(userId, productId));
                    }

                    // 清空暂存的商品 ID，避免下一条评论沿用。
                    productId = null;
                }
            }
        }

        // 按用户 ID 升序排列，用户相同时按商品 ID 升序排列。
        reviews.sort(Comparator.comparing(ReviewEntry::userId)
                .thenComparing(ReviewEntry::productId));

        // 每行按 userId;productId 格式写入一条评论。
        try (BufferedWriter writer = Files.newBufferedWriter(Path.of("data/review.txt"))) {
            for (ReviewEntry review : reviews) {
                writer.write(review.userId() + ";" + review.productId());
                writer.newLine();
            }
        }

        System.out.println("review.txt 共 " + reviews.size() + " 条评论");
    }
}
