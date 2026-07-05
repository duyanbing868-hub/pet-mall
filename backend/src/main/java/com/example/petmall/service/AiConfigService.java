package com.example.petmall.service;

import com.example.petmall.mapper.AiConfigMapper;
import com.example.petmall.model.AiConfig;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class AiConfigService {
    private static final String API_KEY = "api_key";
    private static final String BASE_URL = "base_url";
    private static final String CHAT_MODEL = "chat_model";
    private static final String SYSTEM_PROMPT = "system_prompt";
    private static final String TEMPERATURE = "temperature";
    private static final String MAX_TOKENS = "max_tokens";
    private static final String EMBEDDING_MODEL = "embedding_model";
    private static final String ASR_MODEL = "asr_model";
    private static final String TOOL_CALL_ENABLED = "tool_call_enabled";
    private static final String RAG_ENABLED = "rag_enabled";
    private static final String RAG_TOP_K = "rag_top_k";
    private static final String ASR_ENABLED = "asr_enabled";

    private final AiConfigMapper aiConfigMapper;
    private final RestClient restClient = RestClient.create();

    public AiConfigService(AiConfigMapper aiConfigMapper) {
        this.aiConfigMapper = aiConfigMapper;
    }

    public Map<String, String> getConfigForAdmin() {
        Map<String, String> config = getAll();
        config.put(API_KEY, mask(config.get(API_KEY)));
        return config;
    }

    public Map<String, String> getAll() {
        Map<String, String> config = new LinkedHashMap<>();
        List<AiConfig> rows = aiConfigMapper.listAll();
        for (AiConfig row : rows) {
            config.put(row.getConfigKey(), row.getConfigValue() == null ? "" : row.getConfigValue());
        }
        config.putIfAbsent(API_KEY, "");
        config.putIfAbsent(BASE_URL, "");
        config.putIfAbsent(CHAT_MODEL, "");
        config.putIfAbsent(SYSTEM_PROMPT, "");
        config.putIfAbsent(TEMPERATURE, "0.7");
        config.putIfAbsent(MAX_TOKENS, "800");
        config.putIfAbsent(EMBEDDING_MODEL, "");
        config.putIfAbsent(ASR_MODEL, "FunAudioLLM/SenseVoiceSmall");
        config.putIfAbsent(TOOL_CALL_ENABLED, "true");
        config.putIfAbsent(RAG_ENABLED, "true");
        config.putIfAbsent(RAG_TOP_K, "4");
        config.putIfAbsent(ASR_ENABLED, "false");
        return config;
    }

    public String get(String key) {
        AiConfig config = aiConfigMapper.findByKey(key);
        return config == null || config.getConfigValue() == null ? "" : config.getConfigValue().trim();
    }

    public void save(Map<String, String> values) {
        upsertIfPresent(values, API_KEY);
        upsertIfPresent(values, BASE_URL);
        upsertIfPresent(values, CHAT_MODEL);
        upsertIfPresent(values, SYSTEM_PROMPT);
        upsertIfPresent(values, TEMPERATURE);
        upsertIfPresent(values, MAX_TOKENS);
        upsertIfPresent(values, EMBEDDING_MODEL);
        upsertIfPresent(values, ASR_MODEL);
        upsertIfPresent(values, TOOL_CALL_ENABLED);
        upsertIfPresent(values, RAG_ENABLED);
        upsertIfPresent(values, RAG_TOP_K);
        upsertIfPresent(values, ASR_ENABLED);
    }

    public Map<String, Object> testConnection() {
        Map<String, String> config = getAll();
        Map<String, Object> result = new LinkedHashMap<>();
        String apiKey = config.get(API_KEY);
        String baseUrl = trimTrailingSlash(config.get(BASE_URL));
        String chatModel = config.get(CHAT_MODEL);
        result.put("requestUrl", baseUrl + "/chat/completions");
        result.put("model", chatModel);

        if (!StringUtils.hasText(apiKey) || !StringUtils.hasText(baseUrl) || !StringUtils.hasText(chatModel)) {
            result.put("status", "error");
            result.put("message", "请先完善 API Key、Base URL 和对话模型。");
            return result;
        }

        try {
            String response = restClient.post()
                    .uri(baseUrl + "/chat/completions")
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "application/json")
                    .body(Map.of(
                            "model", chatModel,
                            "messages", List.of(Map.of("role", "user", "content", "你好")),
                            "max_tokens", 16
                    ))
                    .retrieve()
                    .body(String.class);
            result.put("status", "ok");
            result.put("message", "AI API 连接成功。");
            result.put("response", response != null && response.length() > 400 ? response.substring(0, 400) + "..." : response);
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", e.getMessage());
        }
        return result;
    }

    private void upsertIfPresent(Map<String, String> values, String key) {
        if (values.containsKey(key)) {
            aiConfigMapper.upsert(key, values.get(key) == null ? "" : values.get(key).trim());
        }
    }

    private String mask(String value) {
        if (!StringUtils.hasText(value)) {
            return "";
        }
        String text = value.trim();
        return "********" + text.substring(Math.max(0, text.length() - 4));
    }

    private String trimTrailingSlash(String value) {
        return value == null ? "" : value.replaceAll("/+$", "");
    }
}
