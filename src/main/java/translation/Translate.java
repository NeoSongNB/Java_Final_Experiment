package translation;

import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.openai.OpenAiChatModel;

public class Translate {

    // 两个翻译方向共用一个豆包客户端，从环境变量读取密钥并关闭自动重试。
    static final OpenAiChatModel client = OpenAiChatModel.builder()
            .baseUrl("https://ark.cn-beijing.volces.com/api/v3")
            .apiKey(System.getenv("ARK_API_KEY"))
            .modelName("doubao-seed-2-1-lite-260915")
            .temperature(0.1)
            .maxRetries(0)
            .build();

    static String translate(String text, String language) {
        // 系统消息指定目标语言和输出要求，用户消息提供待翻译的原文。
        SystemMessage system = SystemMessage.from("翻译成" + language + "，只输出译文。");
        UserMessage user = UserMessage.from(text);

        // 将两条消息一并发送给模型，提取回复中的译文。
        return client.chat(system, user).aiMessage().text();
    }

    public static void main(String[] args) {
        String chinese = "深圳大学1983年经教育部批准设立，肩负着为特区培养人才和为国家高等教育改革探路的光荣使命。";
        String english = "Shenzhen University was established in 1983 with the approval of the "
                + "Ministry of Education, bearing the honorable mission of cultivating talent "
                + "for the Special Economic Zone and pioneering reforms in China's higher education.";

        // 中译英和英译中分别使用各自的原文，独立调用模型。
        System.out.println("中译英");
        System.out.println(translate(chinese, "英语"));

        System.out.println("英译中");
        System.out.println(translate(english, "中文"));
    }
}
