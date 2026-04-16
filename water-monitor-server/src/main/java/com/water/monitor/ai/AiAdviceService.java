package com.water.monitor.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.water.monitor.ai.dto.AiAdviceRequest;
import com.water.monitor.monitor.MonitorDataMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
public class AiAdviceService {

    @Value("${ai.deepseek.api-key}")
    private String apiKey;

    @Value("${ai.deepseek.model}")
    private String model;

    @Value("${ai.deepseek.url}")
    private String apiUrl;

    private final MonitorDataMapper monitorDataMapper;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(30))
            .build();
    private final ExecutorService executor = Executors.newCachedThreadPool();

    public AiAdviceService(MonitorDataMapper monitorDataMapper) {
        this.monitorDataMapper = monitorDataMapper;
    }

    public SseEmitter streamAdvice(AiAdviceRequest req) {
        int count = req.getDataCount() == null ? 20 : req.getDataCount();
        List<Map<String, Object>> rows = monitorDataMapper.selectRecentForAi(
                req.getDeviceId(), req.getPointId(), count);
        long abnormal = rows.stream().filter(r -> "abnormal".equals(r.get("status"))).count();

        SseEmitter emitter = new SseEmitter(120_000L);

        executor.submit(() -> {
            try {
                emitter.send(SseEmitter.event().name("meta")
                        .data("{\"analyzedCount\":" + rows.size() + ",\"abnormalCount\":" + abnormal + "}"));

                String body = objectMapper.writeValueAsString(Map.of(
                        "model", model,
                        "stream", true,
                        "messages", List.of(Map.of("role", "user", "content", buildPrompt(rows, abnormal)))
                ));

                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(apiUrl))
                        .header("Authorization", "Bearer " + apiKey)
                        .header("Content-Type", "application/json")
                        .timeout(Duration.ofSeconds(120))
                        .POST(HttpRequest.BodyPublishers.ofString(body))
                        .build();

                HttpResponse<java.io.InputStream> response = httpClient.send(request,
                        HttpResponse.BodyHandlers.ofInputStream());

                try (BufferedReader reader = new BufferedReader(new InputStreamReader(response.body()))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        if (!line.startsWith("data:")) continue;
                        String data = line.substring(5).trim();
                        if ("[DONE]".equals(data)) break;
                        JsonNode node = objectMapper.readTree(data);
                        JsonNode content = node.path("choices").path(0).path("delta").path("content");
                        if (!content.isMissingNode() && !content.isNull()) {
                            emitter.send(SseEmitter.event().name("token").data(content.asText()));
                        }
                    }
                }
                emitter.send(SseEmitter.event().name("done").data(""));
                emitter.complete();
            } catch (Exception e) {
                emitter.completeWithError(e);
            }
        });

        return emitter;
    }

    private String buildPrompt(List<Map<String, Object>> rows, long abnormal) {
        StringBuilder sb = new StringBuilder();
        sb.append("你是一名城市水务运维专家。以下是监测系统最近 ")
          .append(rows.size()).append(" 条数据（其中异常 ").append(abnormal).append(" 条）：\n\n");
        sb.append("设备名 | 测点名 | 指标类型 | 当前值 | 单位 | 上限 | 下限 | 状态 | 采集时间\n");
        for (Map<String, Object> r : rows) {
            sb.append(r.get("deviceName")).append(" | ")
              .append(r.get("pointName")).append(" | ")
              .append(r.get("metricType")).append(" | ")
              .append(r.get("value")).append(" | ")
              .append(r.get("unit")).append(" | ")
              .append(r.get("upper")).append(" | ")
              .append(r.get("lower")).append(" | ")
              .append(r.get("status")).append(" | ")
              .append(r.get("collectTime")).append("\n");
        }
        sb.append("\n请：\n1. 分析当前水务系统运行状况\n2. 指出主要风险点\n3. 给出具体运维处置建议\n\n注意：请用纯文本输出，不要使用任何markdown格式（不要用#、**、*、-等符号），用数字序号分点，段落之间用空行分隔。");
        return sb.toString();
    }
}
