# Java_Final_Experiment

深圳大学 Java 程序设计实验四。7 个 Java 文件，按题目分包，每个类都有可直接运行的 main 方法。使用 JDK 17 或更高版本，翻译程序的依赖由 Maven 管理。以下命令都在项目根目录执行。

```powershell
mvn -q compile
```

## 1. 手表评论与用户近邻

本机的 `data` 目录已经备好。新克隆项目时，从 [Stanford SNAP 数据页](https://snap.stanford.edu/data/web-Amazon.html) 对应的 [Watches.txt.gz](https://snap.stanford.edu/data/amazon/Watches.txt.gz) 下载原文件，解压到 `data/Watches.txt`。原始数据和输出文件都只保留在本机。

```powershell
java -cp target/classes watches.Review
java -cp target/classes watches.Neighborhood
Get-Content data/review.txt -TotalCount 10
Get-Content data/userNeighborhood.txt -TotalCount 10
```

1. 打开 [Review.java](src/main/java/watches/Review.java)。先记住商品编号，读到用户编号再配对。只判断编号字段，价格为 unknown 仍可保留。TreeMap 按用户编号排列，每个用户的 List 再按商品编号排序。
2. 打开 [Neighborhood.java](src/main/java/watches/Neighborhood.java)。从 review.txt 建立两张表，分别回答“这个人评价过哪些表”和“这块表有哪些人评价过”。同一人重复评价同一块表，只计入集合一次。
3. 讲解 neighbors。沿商品反查用户，遇到同一个人几次，交集就有几件商品。并集大小等于两个集合的大小之和减去交集大小。相似度降序，同分按编号升序，排除自己。正分用户不足五个时，按编号补零分用户。
4. parallelStream 把不同用户交给多个线程。两张表只读，每个用户有独立的计数表。toList 保留原顺序，最后统一写文件。

实测 68,356 条原始评论，过滤 322 条，保留 68,034 行。去重后有 67,849 个用户与商品的组合。近邻文件共 62,040 行，其中 12,349 人需要补零分邻居。

演示时搜索下面的用户。他评价了两块表，前两位邻居各只评价了其中同一块，相似度都是 1/2。第三至第五位按用户编号补齐。

```powershell
Select-String -Path data/*.txt -Pattern '^A1435P5AMCPB3X;'
```

## 2. 中英互译

用 VS Code 打开项目根目录，在与 `pom.xml` 同级的 `.env` 文件中设置 `ARK_API_KEY`，等号右边填写火山方舟文本模型密钥。该文件已被 Git 忽略，请勿截图或随作业打包。

在 [Translate.java](src/main/java/translation/Translate.java) 的 `main` 上方点击 **Run**。[启动配置](.vscode/launch.json) 会为翻译程序加载 `.env` 并自动打开「调试控制台」（快捷键 `Ctrl+Shift+Y`）。看到“中译英”后，等待模型返回第一条译文。程序随后会自动执行英译中，无需重复点击。

使用 IDEA 或命令行时，在对应运行环境中设置 `ARK_API_KEY`。如果收到 `AuthenticationError`，检查本次启动的 Java 进程是否加载了有效的方舟密钥，排查时不要打印密钥。

| 客户端配置 | 值 |
| --- | --- |
| Maven 依赖 | `dev.langchain4j:langchain4j-open-ai:1.0.1` |
| 火山方舟 OpenAI 兼容地址 | `https://ark.cn-beijing.volces.com/api/v3` |
| 豆包 Seed 2.1 Lite 模型 ID | `doubao-seed-2-1-lite-260915` |
| 温度与自动重试次数 | `temperature(0.1)`、`maxRetries(0)` |

也可以在已设置 `ARK_API_KEY` 的 PowerShell 窗口中运行。

```powershell
mvn -q compile org.apache.maven.plugins:maven-dependency-plugin:3.8.1:build-classpath "-Dmdep.outputFile=target/classpath.txt"
$classpath = (Get-Content -Raw target/classpath.txt).Trim()
java -cp "target/classes;$classpath" translation.Translate
```

**完整运行会向火山方舟发起两次真实请求，可能产生费用。** 两次翻译复用一个 `OpenAiChatModel` 客户端。每次调用 `translate` 时，`SystemMessage` 指定目标语言，`UserMessage` 只放题目原句。`client.chat(system, user).aiMessage().text()` 直接返回译文。英译中使用题目给出的英文，避免把中译英的偏差带入第二次翻译。

## 3. 全运会成绩广播

Windows 双击 `score-demo.cmd`，输入 tcp 或 udp。也可以在 PowerShell 执行 `.\score-demo.cmd tcp` 或 `.\score-demo.cmd udp`。脚本打开一个服务端和三个客户端窗口。等服务端显示三次连接或登记，再依次在 A、B、C 窗口分别输入一行。

```text
项目:100m 男子, 运动员:张三, 成绩:10.23s
项目:跳远 女子, 运动员:李梅, 成绩:6.58m
项目:400m 女子, 运动员:王宁, 成绩:52.10s
```

每个客户端都应看到三行“收到”，包括自己发出的成绩。演示结束关闭四个窗口。重新演示 UDP 时一起重启服务端，清空旧端口登记。

手动启动时，在四个终端分别执行以下命令。演示 UDP 时把包名 tcp 换成 udp。

```powershell
java -cp target/classes tcp.ScoreServer
java -cp target/classes tcp.ScoreClient ClientA
java -cp target/classes tcp.ScoreClient ClientB
java -cp target/classes tcp.ScoreClient ClientC
```

| 演示问题 | TCP，端口 9000 | UDP，端口 9001 |
| --- | --- | --- |
| 服务端怎样找到裁判？ | accept 接受连接，为每个连接启动线程并保存输出流 | 客户端先发 JOIN，服务端保存来源 IP 和端口 |
| 怎样分清一条成绩？ | println 写换行，readLine 读一行 | 一条成绩放在一个数据报中，按实际字节数解码 |
| 怎样广播？ | 遍历输出流，逐个写入 | 收到成绩后开线程，向每个登记地址发一份 |
| 顺序能否保证？ | 同一连接内字节有序，多个上报线程没有全局先后保证 | 数据报可能丢失或乱序，收到三条只说明本次测试成功 |

两个客户端程序都让一个线程读键盘，另一个线程接收广播。可以让 B 停在输入一半的状态，由 A 上报，观察 B 无需按回车也能收到消息。
