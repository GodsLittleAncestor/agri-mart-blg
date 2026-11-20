package com.qst.crop.module.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import jakarta.annotation.PostConstruct;
import java.util.List;
import java.util.Map;

/**
 * DeepSeek 对话接口客户端
 * 未配置 api-key 时 enabled() 为 false，上层走自建知识库降级路径，绝不报错
 */
@Slf4j
@Component
public class DeepSeekClient {

    @Value("${app.deepseek.api-key:}")
    private String apiKey;

    @Value("${app.deepseek.base-url:https://api.deepseek.com}")
    private String baseUrl;

    @Value("${app.deepseek.model:deepseek-chat}")
    private String model;

    private RestTemplate restTemplate;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @PostConstruct
    public void init() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5000);
        factory.setReadTimeout(60000);
        this.restTemplate = new RestTemplate(factory);
    }

    /** 是否已启用（配置了 key 才启用） */
    public boolean enabled() {
        return apiKey != null && !apiKey.isBlank();
    }

    /**
     * 普通对话补全，返回回答文本；未启用或调用失败返回 null（上层降级）
     */
    public String chat(String systemPrompt, String userPrompt) {
        if (!enabled()) {
            return null;
        }
        try {
            String content = doChat(systemPrompt, userPrompt);
            return content == null ? null : content.trim();
        } catch (Exception e) {
            log.warn("DeepSeek 调用失败，走知识库降级: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 请求严格 JSON 输出的对话，解析为 List<Map>；未启用或解析失败返回 null
     */
    public List<Map<String, Object>> chatForJson(String systemPrompt, String userPrompt) {
        String text = chat(systemPrompt, userPrompt);
        if (text == null) {
            return null;
        }
        try {
            // 剥掉可能的 ```json 围栏，取第一个 [ 或 { 到最后一个 ] 或 }
            String body = text.replace("```json", "").replace("```", "").trim();
            int l = body.indexOf('[');
            int r = body.lastIndexOf(']');
            if (l >= 0 && r > l) {
                return objectMapper.readValue(body.substring(l, r + 1),
                        objectMapper.getTypeFactory().constructCollectionType(List.class, Map.class));
            }
            l = body.indexOf('{');
            r = body.lastIndexOf('}');
            if (l >= 0 && r > l) {
                return List.of(objectMapper.readValue(body.substring(l, r + 1), Map.class));
            }
        } catch (Exception e) {
            log.warn("DeepSeek JSON 解析失败: {}", e.getMessage());
        }
        return null;
    }

    private String doChat(String systemPrompt, String userPrompt) throws Exception {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);

        Map<String, Object> payload = Map.of(
                "model", model,
                "messages", List.of(
                        Map.of("role", "system", "content", systemPrompt),
                        Map.of("role", "user", "content", userPrompt)
                ),
                "temperature", 0.4,
                "max_tokens", 2000
        );

        String resp = restTemplate.postForObject(baseUrl + "/chat/completions",
                new HttpEntity<>(payload, headers), String.class);
        JsonNode root = objectMapper.readTree(resp);
        JsonNode content = root.path("choices").path(0).path("message").path("content");
        return content.isMissingNode() ? null : content.asText();
    }
}
