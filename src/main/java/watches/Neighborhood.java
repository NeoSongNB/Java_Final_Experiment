package watches;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

public class Neighborhood {
    private static final int TOP_K = 5;

    private record Neighbor(String userId, double score) {}

    public static void main(String[] args) throws IOException {
        Map<String, Set<String>> userTable = new TreeMap<>();       // 用户表：userId -> 评论过的商品列表
        Map<String, List<String>> productTable = new HashMap<>();   // 商品表：productId -> 评论过的用户列表

        for (String line : Files.readAllLines(Path.of("data/review.txt"))) {
            String[] pair = line.split(";");        
            String user = pair[0];
            String product = pair[1];
            
           // 找到用户评论过的商品列表，添加当前商品
            if (userTable.computeIfAbsent(user, key -> new HashSet<>()).add(product)) {
                productTable.computeIfAbsent(product, key -> new ArrayList<>()).add(user);   
            }
        }

        // 计算每个用户的邻居，并写入文件
        List<String> rows = userTable.keySet().parallelStream()
                .map(user -> neighbors(user, userTable, productTable))
                .toList();

        Files.write(Path.of("data/userNeighborhood.txt"), rows);
        System.out.println("userNeighborhood.txt 共 " + rows.size() + " 行");
    }

    private static String neighbors(String user, Map<String, Set<String>> userTable,
                                    Map<String, List<String>> productTable) {

        // mine：当前用户评论过的商品集合
        // common：其他用户与当前用户的共同商品数量
        Set<String> mine = userTable.get(user);
        Map<String, Integer> common = new HashMap<>();    // 每个用户独享一个map

        // 逐件查评论过同款商品的用户，数出共同商品。
        // 外层：遍历 A 评论过的所有商品
        for (String product : mine) {
            // 内层：找到评论过该商品的所有用户
            for (String other : productTable.get(product)) {
                // if：排除A自己，统计其他用户与A的共同商品数量
                if (!user.equals(other)) {
                    common.merge(other, 1, Integer::sum);  // other 与 A 的共同商品数量 +1
                }
            }
        }

        // 计算相似度
        List<Neighbor> ranked = new ArrayList<>();
        for (var entry : common.entrySet()) {                                       // 遍历 A 与 其他用户 的共同商品数量，计算相似度
            String other = entry.getKey();                                          // 其他用户ID 比如B
            int intersection = entry.getValue();                                    // A 与 B 的共同商品数量 即交集
            int union = mine.size() + userTable.get(other).size() - intersection;   // A 评论过的商品数量 + B 评论过的商品数量 - 共同商品数量 = 并集
            ranked.add(new Neighbor(other, (double) intersection / union));         // 将Neighbor对象（UserID + 相似度）添加到ranked列表中
        }

        ranked.sort(Comparator.comparingDouble(Neighbor::score).reversed()          // Comparator比较器接口：自定义排序规则。对整体进行相似度排序
                .thenComparing(Neighbor::userId));

        // 与当前用户相似度 > 0 的其他用户 不足五个时，按用户 ID 补入零分用户。
        for (String other : userTable.keySet()) {
            if (ranked.size() >= TOP_K) {
                break;
            }
            
            if (!user.equals(other) && !common.containsKey(other)) {    // 1. 排除自己（避免与自己判断） 2. 排除与user有共同商品的用户 
                ranked.add(new Neighbor(other, 0));
            }
        }
        // 将当前用户与个邻居的用户ID拼接成一行字符串，格式为：userId;neighbor1;neighbor2;...;neighborK
        String row = user;
        for (int i = 0; i < Math.min(TOP_K, ranked.size()); i++) {      // 如果超过TOP_K个邻居，只取前TOP_K个
            row += ";" + ranked.get(i).userId();
        }
        return row;
    }
}