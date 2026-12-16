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
        // 用户表记录每位用户评论过的商品，商品表用于反查每件商品的评论者。
        Map<String, Set<String>> userTable = new TreeMap<>();
        Map<String, List<String>> productTable = new HashMap<>();

        for (String line : Files.readAllLines(Path.of("data/review.txt"))) {
            String[] pair = line.split(";");
            String user = pair[0];
            String product = pair[1];

            // 仅在商品首次加入该用户的集合时更新反向索引，避免重复评论被多次计数。
            if (userTable.computeIfAbsent(user, key -> new HashSet<>()).add(product)) {
                productTable.computeIfAbsent(product, key -> new ArrayList<>()).add(user);
            }
        }

        // 多线程并行计算近邻，收集结果时保留 TreeMap 中用户 ID 的升序。
        List<String> rows = userTable.keySet().parallelStream()
                .map(user -> neighbors(user, userTable, productTable))
                .toList();

        // 计算完成后按收集顺序统一写入文件。
        Files.write(Path.of("data/userNeighborhood.txt"), rows);
        System.out.println("userNeighborhood.txt 共 " + rows.size() + " 行");
    }

    private static String neighbors(String user, Map<String, Set<String>> userTable,
                                    Map<String, List<String>> productTable) {
        Set<String> mine = userTable.get(user);
        Map<String, Integer> common = new HashMap<>();

        // 通过反向索引统计当前用户与其他用户共同评论过的商品数量。
        for (String product : mine) {
            for (String other : productTable.get(product)) {
                if (!user.equals(other)) {
                    common.merge(other, 1, Integer::sum);
                }
            }
        }

        // 用两个商品集合的交集大小除以并集大小，得到两位用户的 Jaccard 相似度。
        List<Neighbor> ranked = new ArrayList<>();
        for (var entry : common.entrySet()) {
            String other = entry.getKey();
            int intersection = entry.getValue();
            int union = mine.size() + userTable.get(other).size() - intersection;
            ranked.add(new Neighbor(other, (double) intersection / union));
        }

        // 按相似度降序排列，相似度相同时按用户 ID 升序排列。
        ranked.sort(Comparator.comparingDouble(Neighbor::score).reversed()
                .thenComparing(Neighbor::userId));

        // 近邻不足五位时，按用户 ID 升序补入相似度为零的其他用户。
        for (String other : userTable.keySet()) {
            if (ranked.size() >= TOP_K) {
                break;
            }

            if (!user.equals(other) && !common.containsKey(other)) {
                ranked.add(new Neighbor(other, 0));
            }
        }

        // 在当前用户 ID 后按排名追加最多五位近邻的 ID，用分号分隔。
        String row = user;
        for (int i = 0; i < Math.min(TOP_K, ranked.size()); i++) {
            row += ";" + ranked.get(i).userId();
        }
        return row;
    }
}
