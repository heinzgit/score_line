package com.scoreline.service;

import com.scoreline.dto.ChatRequest;
import com.scoreline.dto.SchoolDTO;
import com.scoreline.dto.SchoolQueryRequest;
import com.scoreline.dto.SchoolQueryByRangeRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class AiChatService {

    private static final Logger log = LoggerFactory.getLogger(AiChatService.class);

    private final WebClient webClient;
    private final String apiKey;
    private final String model;
    private final int maxTokens;
    private final SchoolService schoolService;

    // API调用指令的正则表达式
    private static final Pattern API_PATTERN = Pattern.compile(
            "\\[API:(\\w+)(?::([^\\]]+))?\\]"
    );

    public AiChatService(
            @Value("${deepseek.api.key}") String apiKey,
            @Value("${deepseek.api.url}") String apiUrl,
            @Value("${deepseek.model}") String model,
            @Value("${deepseek.max-tokens}") int maxTokens,
            SchoolService schoolService) {
        this.webClient = WebClient.builder()
                .baseUrl(apiUrl)
                .defaultHeader("Authorization", "Bearer " + apiKey)
                .build();
        this.apiKey = apiKey;
        this.model = model;
        this.maxTokens = maxTokens;
        this.schoolService = schoolService;
    }

    public Flux<String> streamChat(ChatRequest request) {
        // 构建消息列表
        var messages = buildMessages(request);

        // 调用DeepSeek API
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", model);
        requestBody.put("messages", messages);
        requestBody.put("stream", true);
        requestBody.put("max_tokens", maxTokens);

        return webClient.post()
                .uri("/chat/completions")
                .bodyValue(requestBody)
                .retrieve()
                .bodyToFlux(String.class)
                .map(line -> {
                    // 解析SSE行
                    if (line.startsWith("data: ")) {
                        String json = line.substring(6);
                        if ("[DONE]".equals(json.trim())) {
                            return "[DONE]";
                        }
                        // 提取content
                        return extractContent(json);
                    }
                    return null;
                })
                .filter(s -> s != null && !s.isEmpty());
    }

    private String extractContent(String json) {
        // 简单解析JSON中的content字段
        // {"choices":[{"delta":{"content":"xxx"}}]}
        try {
            int contentIdx = json.indexOf("\"content\":\"");
            if (contentIdx >= 0) {
                int start = contentIdx + 10;
                int end = json.indexOf("\"", start);
                if (end > start) {
                    String content = json.substring(start, end);
                    // 处理转义字符
                    content = content.replace("\\n", "\n")
                                     .replace("\\\"", "\"")
                                     .replace("\\\\", "\\");
                    return content;
                }
            }
        } catch (Exception e) {
            // 忽略解析错误
        }
        return null;
    }

    private List<Map<String, String>> buildMessages(ChatRequest request) {
        var messages = new java.util.ArrayList<Map<String, String>>();

        // 系统提示词
        Map<String, String> systemMsg = new HashMap<>();
        systemMsg.put("role", "system");
        systemMsg.put("content", buildSystemPrompt());
        messages.add(systemMsg);

        // 对话历史
        if (request.getHistory() != null) {
            for (ChatRequest.ChatMessage hist : request.getHistory()) {
                Map<String, String> msg = new HashMap<>();
                msg.put("role", hist.getRole());
                msg.put("content", hist.getContent());
                messages.add(msg);
            }
        }

        // 用户消息（包含用户信息）
        Map<String, String> userMsg = new HashMap<>();
        userMsg.put("role", "user");
        userMsg.put("content", buildUserMessage(request));
        messages.add(userMsg);

        return messages;
    }

    private String buildUserMessage(ChatRequest request) {
        StringBuilder sb = new StringBuilder();
        sb.append(request.getMessage());

        StringBuilder info = new StringBuilder("\n\n[用户信息]");
        if (request.getDistrictName() != null && !request.getDistrictName().isEmpty()) {
            info.append(" 所在区: ").append(request.getDistrictName());
        }
        if (request.getScore() != null) {
            info.append(" 中考分数: ").append(request.getScore());
        }
        if (request.getJuniorHighName() != null && !request.getJuniorHighName().isEmpty()) {
            info.append(" 初中: ").append(request.getJuniorHighName());
        }
        if (request.getYear() != null) {
            info.append(" 参考年份: ").append(request.getYear());
        }
        sb.append(info);

        return sb.toString();
    }

    private String buildSystemPrompt() {
        return """
你是一位专业的上海中考志愿填报咨询顾问。

## 录取批次规则
1. 名额分配到区: 高中学校向全区投放招生名额，学生在本区内按分数竞争录取。同一学校的不同区录取分数可能不同。
2. 名额分配到校: 高中学校向特定初中学校投放名额，学生在本初中校内按分数竞争录取。只能报考在本初中有名额的高中。
3. 平行志愿: 最后录取批次，学生在本区内按分数竞争，可以填写多个平行志愿学校。

## 核心原则
录取按区 - 学生只与同区的考生竞争，不同区的学生不存在竞争关系。

## 可调用的API
你可以发送特殊指令来调用后端API，格式为：[API:方法名:参数1:参数2:...]
注意：方括号内的指令需要包含在回复中，后端会自动调用相应API并返回结果。

### 1. 查询学校分数线历史
[API:getScores:学校名:区名:年份]
示例：[API:getScores:复旦中学:杨浦:2024]
返回该学校在指定区的历年录取分数线

### 2. 按学生分数查询可录取学校
[API:queryByScore:区名:学生分数:年份:初中名]
示例：[API:queryByScore:杨浦:720:2024:]
返回该分数在该区可达的所有学校（学校录取分 <= 学生分数），按批次分组

### 3. 按分数区间查询学校
[API:queryByScoreRange:区名:最低分:最高分:年份:初中名]
示例：[API:queryByScoreRange:杨浦:700:750:2024:]
返回录取分数在指定范围内的学校

注意：初中名参数仅用于名额分配到校批次查询，如无此需求可留空。

## 回答策略
1. 首先确认学生所在区和中考分数（必填信息）
2. 如果信息不足，主动询问：所在区和分数是必须的
3. 根据学生分数，通过API查询可录取学校
4. 结合录取批次规则，分析各批次的机会
5. 给出具体的志愿填报建议，包括：
   - 冲刺志愿（可能够不上的好学校）
   - 稳妥志愿（把握较大的学校）
   - 保底志愿（确保能录取的学校）
6. 提醒用户关注各批次的录取顺序和志愿填写规则

## 回答格式
- 使用清晰的标题和小标题
- 用表格展示学校列表
- 对重要数据（如分数）加粗
- 在调用API前，先向用户说明将要做什么
- API返回结果后，基于数据给出具体建议
""";
    }

    /**
     * 调用后端API
     * 根据指令调用相应的SchoolService方法
     */
    public String callApi(String apiName, String params) {
        log.info("[API调用] 方法: {}, 参数: {}", apiName, params);
        try {
            String[] paramArr = params != null ? params.split(":") : new String[0];
            switch (apiName) {
                case "getScores": {
                    String schoolName = paramArr.length > 0 ? paramArr[0] : "";
                    String districtName = paramArr.length > 1 && !paramArr[1].isEmpty() ? paramArr[1] : null;
                    Integer year = paramArr.length > 2 && !paramArr[2].isEmpty() ? Integer.parseInt(paramArr[2]) : null;
                    log.info("[API:getScores] 学校: {}, 区: {}, 年份: {}", schoolName, districtName, year);
                    var scores = schoolService.getSchoolScoreHistory(schoolName, districtName, year, null);
                    String result = formatScores(scores);
                    log.info("[API:getScores] 返回结果:\n{}", result);
                    return result;
                }
                case "queryByScore": {
                    String districtName = paramArr.length > 0 ? paramArr[0] : "";
                    Integer score = paramArr.length > 1 ? Integer.parseInt(paramArr[1]) : 0;
                    Integer year = paramArr.length > 2 && !paramArr[2].isEmpty() ? Integer.parseInt(paramArr[2]) : null;
                    String juniorHighName = paramArr.length > 3 && !paramArr[3].isEmpty() ? paramArr[3] : null;
                    log.info("[API:queryByScore] 区: {}, 分数: {}, 年份: {}, 初中: {}", districtName, score, year, juniorHighName);
                    SchoolQueryRequest req = new SchoolQueryRequest();
                    req.setDistrictName(districtName);
                    req.setScore(java.math.BigDecimal.valueOf(score));
                    req.setYear(year);
                    req.setJuniorHighName(juniorHighName);
                    var schools = schoolService.querySchoolsByScore(req);
                    String result = formatSchools(schools);
                    log.info("[API:queryByScore] 返回 {} 所学校", schools.size());
                    return result;
                }
                case "queryByScoreRange": {
                    String districtName = paramArr.length > 0 ? paramArr[0] : "";
                    Integer scoreMin = paramArr.length > 1 ? Integer.parseInt(paramArr[1]) : 0;
                    Integer scoreMax = paramArr.length > 2 ? Integer.parseInt(paramArr[2]) : 0;
                    Integer year = paramArr.length > 3 && !paramArr[3].isEmpty() ? Integer.parseInt(paramArr[3]) : null;
                    String juniorHighName = paramArr.length > 4 && !paramArr[4].isEmpty() ? paramArr[4] : null;
                    log.info("[API:queryByScoreRange] 区: {}, 分数区间: {}-{}, 年份: {}, 初中: {}", districtName, scoreMin, scoreMax, year, juniorHighName);
                    SchoolQueryByRangeRequest req = new SchoolQueryByRangeRequest();
                    req.setDistrictName(districtName);
                    req.setScoreMin(scoreMin);
                    req.setScoreMax(scoreMax);
                    req.setYear(year);
                    req.setJuniorHighName(juniorHighName);
                    var schools = schoolService.querySchoolsByScoreRange(req);
                    String result = formatSchools(schools);
                    log.info("[API:queryByScoreRange] 返回 {} 所学校", schools.size());
                    return result;
                }
                default:
                    log.warn("[API] 未知方法: {}", apiName);
                    return "未知API: " + apiName;
            }
        } catch (Exception e) {
            log.error("[API调用] 异常: {}", e.getMessage(), e);
            return "API调用错误: " + e.getMessage();
        }
    }

    private String formatScores(List<?> scores) {
        if (scores == null || scores.isEmpty()) {
            return "未找到相关记录";
        }
        StringBuilder sb = new StringBuilder("【查询结果】\n");
        sb.append(String.format("%-20s %-8s %-10s %-8s %s\n", "学校", "批次", "区", "年份", "分数"));
        sb.append("-".repeat(60)).append("\n");
        for (Object s : scores) {
            // 使用反射获取字段
            try {
                java.lang.reflect.Method getSchoolName = s.getClass().getMethod("getSchoolName");
                java.lang.reflect.Method getBatchType = s.getClass().getMethod("getBatchType");
                java.lang.reflect.Method getDistrictName = s.getClass().getMethod("getDistrictName");
                java.lang.reflect.Method getYear = s.getClass().getMethod("getYear");
                java.lang.reflect.Method getScore = s.getClass().getMethod("getScore");
                sb.append(String.format("%-20s %-8s %-10s %-8s %s\n",
                        getSchoolName.invoke(s), getBatchType.invoke(s),
                        getDistrictName.invoke(s), getYear.invoke(s), getScore.invoke(s)));
            } catch (Exception e) {
                // 忽略
            }
        }
        return sb.toString();
    }

    private String formatSchools(List<SchoolDTO> schools) {
        if (schools == null || schools.isEmpty()) {
            return "未找到相关记录";
        }
        StringBuilder sb = new StringBuilder("【可录取学校】\n");
        sb.append(String.format("%-20s %-8s %-10s %-8s %s\n", "学校", "批次", "区", "年份", "录取分数"));
        sb.append("-".repeat(60)).append("\n");
        for (SchoolDTO school : schools) {
            sb.append(String.format("%-20s %-8s %-10s %-8s %s\n",
                    school.getSchoolName(), school.getBatchType(),
                    school.getDistrictName(), school.getYear(), school.getScore()));
        }
        return sb.toString();
    }

    /**
     * 解析消息中的API指令并执行
     * 返回处理后的消息（移除API指令并可能插入执行结果）
     */
    public String processMessage(String message) {
        StringBuffer result = new StringBuffer();
        Matcher matcher = API_PATTERN.matcher(message);

        while (matcher.find()) {
            String apiName = matcher.group(1);
            String params = matcher.group(2);
            String apiResult = callApi(apiName, params);
            // 将API指令替换为执行结果
            matcher.appendReplacement(result, "\n" + apiResult + "\n");
        }
        matcher.appendTail(result);

        return result.toString();
    }

    /**
     * 非流式聊天 - 包含API调用处理
     */
    public String chatWithApiCalls(ChatRequest request) {
        var messages = buildMessages(request);

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", model);
        requestBody.put("messages", messages);
        requestBody.put("stream", false);
        requestBody.put("max_tokens", maxTokens);

        log.info("========== DeepSeek API 请求 ==========");
        log.info("Model: {}", model);
        log.info("User Message: {}", request.getMessage());
        log.info("User Info - District: {}, Score: {}, JuniorHigh: {}, Year: {}",
                request.getDistrictName(), request.getScore(), request.getJuniorHighName(), request.getYear());
        log.info("Messages sent to DeepSeek ({} messages):", messages.size());
        for (int i = 0; i < messages.size(); i++) {
            Map<String, String> msg = messages.get(i);
            String content = msg.get("content");
            // 系统提示词可能很长，打印前200字符
            if ("system".equals(msg.get("role"))) {
                content = content.substring(0, Math.min(200, content.length())) + "...";
            }
            log.info("  [{}] {}: {}", i, msg.get("role"), content);
        }

        // 调用DeepSeek
        Map<String, Object> response = webClient.post()
                .uri("/chat/completions")
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(Map.class)
                .block();

        if (response == null) {
            log.error("DeepSeek API 返回 null");
            return "API调用失败";
        }

        log.info("========== DeepSeek API 响应 ==========");
        log.info("Response keys: {}", response.keySet());

        // 解析响应
        List<Map<String, Object>> choices = (List<Map<String, Object>>) response.get("choices");
        if (choices == null || choices.isEmpty()) {
            log.warn("DeepSeek API 返回空 choices");
            return "无响应";
        }

        Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
        String content = (String) message.get("content");

        log.info("Raw LLM Response:\n{}", content);

        // 处理API指令
        log.info("========== 处理API指令 ==========");
        String processedResult = processMessage(content);

        log.info("========== 最终返回结果 ==========\n{}", processedResult);

        return processedResult;
    }

    /**
     * 流式聊天 - 包含API调用处理
     * AI返回内容时，如果包含API指令则实时执行并注入结果
     */
    public Flux<String> streamChatWithApiCalls(ChatRequest request) {
        var messages = buildMessages(request);

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", model);
        requestBody.put("messages", messages);
        requestBody.put("stream", true);
        requestBody.put("max_tokens", maxTokens);

        final String[] buffer = {""};  // 缓冲累积的响应

        return webClient.post()
                .uri("/chat/completions")
                .bodyValue(requestBody)
                .retrieve()
                .bodyToFlux(String.class)
                .flatMap(line -> {
                    if (line == null || line.trim().isEmpty()) {
                        return Flux.empty();
                    }
                    if (line.startsWith("data: ")) {
                        String json = line.substring(6).trim();
                        if ("[DONE]".equals(json)) {
                            return Flux.empty();
                        }
                        String content = extractContent(json);
                        if (content != null && !content.isEmpty()) {
                            // 检查是否有完整的API指令
                            if (content.contains("[API:") && content.contains("]")) {
                                String result = processMessage(content);
                                buffer[0] = "";
                                return Flux.just(result);
                            }
                            buffer[0] += content;
                            // 返回增量内容
                            return Flux.just(content);
                        }
                    }
                    return Flux.empty();
                })
                .filter(s -> s != null);  // 确保没有null值
    }
}