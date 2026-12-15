package watches;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class Neighborhood {
    static final Map<String, Set<String>> products = new TreeMap<>();
    static final Map<String, List<String>> users = new HashMap<>();

    public static void main(String[] args) throws IOException {
        for (String line : Files.readAllLines(Path.of("data/review.txt"))) {
            String[] pair = line.split(";");
            String user = pair[0], product = pair[1];
            // 同一个人多次评价同一块表，集合只加入一次，反向表也只登记一次。
            if (products.computeIfAbsent(user, k -> new HashSet<>()).add(product)) {
                users.computeIfAbsent(product, k -> new ArrayList<>()).add(user);
            }
        }

        // 并行计算时两张表只读。toList 保留 TreeMap 的用户顺序，再统一写文件。
        List<String> rows = products.keySet().parallelStream()
                .map(Neighborhood::neighbors).toList();
        Files.write(Path.of("data/userNeighborhood.txt"), rows);
        System.out.println("userNeighborhood.txt 共 " + rows.size() + " 行");
    }

    static String neighbors(String user) {
        Set<String> mine = products.get(user);
        Map<String, Integer> common = new HashMap<>();
        // 只看评价过同款表的人。每遇到一次，说明又多了一件共同商品。
        for (String product : mine) {
            for (String other : users.get(product)) {
                if (!other.equals(user)) {
                    common.merge(other, 1, Integer::sum);
                }
            }
        }

        Map<String, Double> scores = new HashMap<>();
        for (String other : common.keySet()) {
            int intersection = common.get(other);
            int union = mine.size() + products.get(other).size() - intersection;
            scores.put(other, (double) intersection / union);
        }

        List<String> ranked = new ArrayList<>(scores.keySet());
        ranked.sort((a, b) -> {
            int order = Double.compare(scores.get(b), scores.get(a));
            return order != 0 ? order : a.compareTo(b);
        });

        // 没有共同商品的人相似度都是 0，按用户编号补足五人。
        for (String other : products.keySet()) {
            if (ranked.size() >= 5) break;
            if (!other.equals(user) && !scores.containsKey(other)) {
                ranked.add(other);
            }
        }
        return user + ";" + String.join(";", ranked.subList(0, 5));
    }
}
