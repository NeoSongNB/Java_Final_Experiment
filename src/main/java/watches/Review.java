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
    // 记录类：记录userID 与 productID
    private record ReviewEntry(String userId, String productId) {}

    public static void main(String[] args) throws IOException {
        String productPrefix = "product/productId: ";
        String userPrefix = "review/userId: ";

        List<ReviewEntry> reviews = new ArrayList<>();  // 存放所有提取出来的record

        // 打开watches.txt文件，逐行读取，提取出productId和userId（只提取这两个字段），并存入reviews列表中
        try (BufferedReader reader = Files.newBufferedReader(Path.of("data/Watches.txt"))) {
            String productId = null;
            String line;
            while ((line = reader.readLine()) != null) {                         // 逐行读取文件
                if (line.startsWith(productPrefix)) {                            // 判断这行是不是商品 ID 行
                    productId = line.substring(productPrefix.length()).trim();
                } else if (line.startsWith(userPrefix)) {                        // 判断这行是不是用户 ID 行
                    String userId = line.substring(userPrefix.length()).trim();  // substring 从前缀后面开始截取，用 trim 去掉多余空格
                    if (productId != null && !productId.equals("unknown") && !userId.equals("unknown")) {
                        reviews.add(new ReviewEntry(userId, productId));         // 创建一条record，并添加到reviews列表中
                    }
                    productId = null;                                            // 重置 productId，避免下一条评论使用了上一条评论的 productId
                }
            }
        }
        // 按 userId 从小到大排序，如果 userId 相同，则按 productId 从小到大排序
        // 都是字符串，那么按照字符串顺序排序即可
        reviews.sort(Comparator.comparing(ReviewEntry::userId)
                .thenComparing(ReviewEntry::productId));

        // 将提取出来的评论写入 review.txt 文件，每条评论占一行，格式为 userId;productId
        /**
         * path.of：把路径字符串变成一个Path对象，只表示文件的位置
         * Files.newBufferedWriter：打开这个位置的文件，返回一个BufferedWriter对象。
         *                          文件不存在时创建，已存在就覆盖原有内容
         * writer.write：写入一行内容，不会自动换行
         * writer.newLine：
         */
        try (BufferedWriter writer = Files.newBufferedWriter(Path.of("data/review.txt"))) {
            for (ReviewEntry review : reviews) {                            // 遍历reviews列表
                writer.write(review.userId() + ";" + review.productId());   // 写入一行的内容，不会自动换行
                writer.newLine();                                           // 写入一个换行符
            }
        }

        System.out.println("review.txt 共 " + reviews.size() + " 条评论");
    }
}