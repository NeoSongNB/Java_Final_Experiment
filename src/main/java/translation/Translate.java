package translation;

import com.google.gson.*;
import java.io.IOException;
import java.net.URI;
import java.net.http.*;
import java.util.*;
import static java.nio.charset.StandardCharsets.UTF_8;

public class Translate {
    static final String URL = "https://dashscope.aliyuncs.com/compatible-mode/v1/chat/completions";

    public static void main(String[] args) throws Exception {
        String chinese = "深圳大学1983年经教育部批准设立，肩负着为特区培养人才和为国家高等教育改革探路的光荣使命。";
        String english = "Shenzhen University was established in 1983 with the approval of the "
                + "Ministry of Education, bearing the honorable mission of cultivating talent "
                + "for the Special Economic Zone and pioneering reforms in China's higher education.";

        // 两次都用题目原句，避免把第一次翻译的偏差带入第二次。
        System.out.println("中译英");
        System.out.println(translate(chinese, "英语"));
        System.out.println("英译中");
        System.out.println(translate(english, "中文"));
    }

    static String translate(String text, String language) throws Exception {
        String key = System.getenv("DASHSCOPE_API_KEY");
        if (key == null || key.isBlank()) {
            throw new IllegalStateException("请先设置 DASHSCOPE_API_KEY");
        }

        // system 指定翻译方向，user 单独传入原句。Gson 处理引号等字符的转义。
        var messages = List.of(
                Map.of("role", "system", "content", "翻译成" + language + "，只输出译文。"),
                Map.of("role", "user", "content", text));
        String body = new Gson().toJson(Map.of("model", "qwen-turbo", "messages", messages));

        HttpRequest request = HttpRequest.newBuilder(URI.create(URL))
                .header("Authorization", "Bearer " + key)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body, UTF_8))
                .build();
        HttpResponse<String> response = HttpClient.newHttpClient()
                .send(request, HttpResponse.BodyHandlers.ofString(UTF_8));
        if (response.statusCode() != 200) {
            throw new IOException("翻译请求失败，HTTP " + response.statusCode());
        }

        // 接口返回多个候选时，只读第一个回答的正文。
        JsonObject result = JsonParser.parseString(response.body()).getAsJsonObject();
        return result.getAsJsonArray("choices").get(0).getAsJsonObject()
                .getAsJsonObject("message").get("content").getAsString();
    }
}
