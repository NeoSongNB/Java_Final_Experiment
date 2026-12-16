package translation;

import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.openai.OpenAiChatModel;

public class Translate {
    // 中译英和英译中共用一个客户端。
    static final OpenAiChatModel client = OpenAiChatModel.builder()
            .baseUrl("https://ark.cn-beijing.volces.com/api/v3")    // 火山方舟的 OpenAI 兼容接口地址
            .apiKey(System.getenv("ARK_API_KEY"))                   // 从环境变量读取鉴权密钥
            .modelName("doubao-seed-2-1-lite-260915")               // 豆包 Seed 2.1 Lite 的模型 ID
            .temperature(0.1)                                       // 低温度，减少译文的随机性
            .maxRetries(0)                                          // 失败时不自动重试，避免重复计费
            .build();                                               // 按以上配置创建客户端

    static String translate(String text, String language) {
        SystemMessage system = SystemMessage.from("翻译成" + language + "，只输出译文。");  // 系统消息指定翻译要求
        UserMessage user = UserMessage.from(text);              // 用户消息只传入待翻译的原句
        return client.chat(system, user).aiMessage().text();    // 调用模型并提取回复正文
    }

    public static void main(String[] args) {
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
}
