package com.example.petmall.service;

import com.example.petmall.mapper.ChatMapper;
import com.example.petmall.model.ChatKnowledge;
import com.example.petmall.model.ChatMessage;
import com.example.petmall.model.ChatResponse;
import com.example.petmall.model.ChatSession;
import com.example.petmall.model.Product;
import com.example.petmall.model.User;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ChatService {
    private static final String DEFAULT_SYSTEM_PROMPT = """
            你是宠物商城的智能客服，请使用简体中文回答。
            你需要帮助普通用户解决商品选择、订单、购物车、发货、取消订单和售后问题。
            你也需要帮助商家理解入驻审核、商品上架、商品被打回、订单发货等后台操作。
            回答要具体、礼貌、简洁；信息不足时请说明需要补充哪些信息。
            """;

    private final ChatMapper chatMapper;
    private final AiConfigService aiConfigService;
    private final ProductService productService;
    private final RestClient restClient = RestClient.create();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public ChatService(ChatMapper chatMapper, AiConfigService aiConfigService, ProductService productService) {
        this.chatMapper = chatMapper;
        this.aiConfigService = aiConfigService;
        this.productService = productService;
    }

    @Transactional
    public ChatResponse chat(User user, Long sessionId, String message) {
        if (user == null || (!user.isCustomer() && !user.isMerchant())) {
            return new ChatResponse(null, "请先登录普通用户或商家账号后再使用智能客服。", "local");
        }
        if (!StringUtils.hasText(message)) {
            return new ChatResponse(sessionId, "请输入要咨询的问题。", "local");
        }

        ChatSession session = loadOrCreateSession(user, sessionId, message.trim());
        saveMessage(session.getId(), "user", message.trim(), null);
        List<ChatKnowledge> knowledge = findKnowledge(message);
        String reply;
        String source = "api";
        try {
            reply = callAiApi(session.getId(), user, message.trim(), knowledge);
            if (!StringUtils.hasText(reply)) {
                reply = localReply(user, message.trim(), knowledge);
                source = "local";
            }
        } catch (Exception e) {
            reply = localReply(user, message.trim(), knowledge) + "\n\n（AI API 暂时不可用，已使用本地知识库回答：" + e.getMessage() + "）";
            source = "fallback";
        }
        saveMessage(session.getId(), "assistant", reply, buildMeta(source, knowledge));
        chatMapper.touchSession(session.getId());
        return new ChatResponse(session.getId(), reply, source);
    }

    public ChatSession latestSession(User user) {
        if (user == null || (!user.isCustomer() && !user.isMerchant())) {
            return null;
        }
        return chatMapper.findLatestSession(user.isCustomer() ? "CUSTOMER" : "MERCHANT", user.getId());
    }

    public List<ChatMessage> listMessages(Long sessionId) {
        if (sessionId == null) {
            return List.of();
        }
        List<ChatMessage> messages = new ArrayList<>(chatMapper.listMessages(sessionId, 100));
        Collections.reverse(messages);
        return messages;
    }

    public List<ChatMessage> listMessagesForUser(Long sessionId, User user) {
        if (sessionId == null || user == null || (!user.isCustomer() && !user.isMerchant())) {
            return List.of();
        }
        ChatSession session = chatMapper.findSession(sessionId);
        String role = user.isCustomer() ? "CUSTOMER" : "MERCHANT";
        if (session == null || !role.equals(session.getUserRole()) || !user.getId().equals(session.getUserId())) {
            return List.of();
        }
        return listMessages(sessionId);
    }

    public List<ChatSession> listSessionsForAdmin(int limit) {
        return chatMapper.listSessionsForAdmin(limit);
    }

    public Integer countSessions() {
        return chatMapper.countSessions();
    }

    public Integer countMessages() {
        return chatMapper.countMessages();
    }

    public List<ChatKnowledge> listKnowledge() {
        return chatMapper.listKnowledge();
    }

    public List<ChatKnowledge> listKnowledgeForAdmin() {
        return chatMapper.listKnowledgeForAdmin();
    }

    public String saveKnowledge(ChatKnowledge knowledge) {
        String error = validateKnowledge(knowledge);
        if (error != null) {
            return error;
        }
        knowledge.setTitle(knowledge.getTitle().trim());
        knowledge.setCategory(knowledge.getCategory().trim());
        knowledge.setContent(knowledge.getContent().trim());
        knowledge.setEnabled(Boolean.TRUE.equals(knowledge.getEnabled()));
        if (knowledge.getId() == null) {
            chatMapper.insertKnowledge(knowledge);
        } else {
            chatMapper.updateKnowledge(knowledge);
        }
        return null;
    }

    public void deleteKnowledge(Long id) {
        if (id != null) {
            chatMapper.disableKnowledge(id);
        }
    }

    private ChatSession loadOrCreateSession(User user, Long sessionId, String firstMessage) {
        ChatSession session = sessionId == null ? null : chatMapper.findSession(sessionId);
        String role = user.isCustomer() ? "CUSTOMER" : "MERCHANT";
        if (session == null || !role.equals(session.getUserRole()) || !user.getId().equals(session.getUserId())) {
            session = new ChatSession();
            session.setUserRole(role);
            session.setUserId(user.getId());
            session.setTitle(buildTitle(firstMessage));
            chatMapper.insertSession(session);
        }
        return session;
    }

    private String validateKnowledge(ChatKnowledge knowledge) {
        if (knowledge == null) {
            return "知识库内容不能为空。";
        }
        if (!StringUtils.hasText(knowledge.getTitle())) {
            return "知识标题不能为空。";
        }
        if (!StringUtils.hasText(knowledge.getCategory())) {
            return "知识分类不能为空。";
        }
        if (!StringUtils.hasText(knowledge.getContent())) {
            return "知识内容不能为空。";
        }
        return null;
    }

    private void saveMessage(Long sessionId, String role, String content, String meta) {
        ChatMessage message = new ChatMessage();
        message.setSessionId(sessionId);
        message.setRole(role);
        message.setContent(content);
        message.setMeta(meta);
        chatMapper.insertMessage(message);
    }

    private String callAiApi(Long sessionId, User user, String message, List<ChatKnowledge> knowledge) throws Exception {
        Map<String, String> config = aiConfigService.getAll();
        String apiKey = config.get("api_key");
        String baseUrl = trimTrailingSlash(config.get("base_url"));
        String model = config.get("chat_model");
        if (!StringUtils.hasText(apiKey) || !StringUtils.hasText(baseUrl) || !StringUtils.hasText(model)) {
            throw new IllegalStateException("后台尚未配置 API Key、Base URL 或对话模型");
        }

        List<Map<String, Object>> messages = new ArrayList<>();
        String prompt = StringUtils.hasText(config.get("system_prompt")) ? config.get("system_prompt") : DEFAULT_SYSTEM_PROMPT;
        messages.add(Map.of("role", "system", "content", prompt));
        messages.add(Map.of("role", "system", "content", buildContext(user, knowledge)));
        List<ChatMessage> history = listMessages(sessionId);
        int start = Math.max(0, history.size() - 8);
        boolean hasCurrentMessage = false;
        for (ChatMessage item : history.subList(start, history.size())) {
            if ("user".equals(item.getRole()) || "assistant".equals(item.getRole())) {
                messages.add(Map.of("role", item.getRole(), "content", item.getContent()));
                if ("user".equals(item.getRole()) && message.equals(item.getContent())) {
                    hasCurrentMessage = true;
                }
            }
        }
        if (!hasCurrentMessage) {
            messages.add(Map.of("role", "user", "content", message));
        }

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("model", model);
        body.put("messages", messages);
        body.put("temperature", parseDouble(config.get("temperature"), 0.7));
        body.put("max_tokens", parseInt(config.get("max_tokens"), 800));
        if (Boolean.parseBoolean(config.getOrDefault("tool_call_enabled", "true"))) {
            body.put("tools", List.of(searchProductsTool(), searchKnowledgeTool()));
            body.put("tool_choice", "auto");
        }

        JsonNode assistantMessage = callChatCompletions(baseUrl, apiKey, body);
        JsonNode toolCalls = assistantMessage.path("tool_calls");
        if (toolCalls.isArray() && toolCalls.size() > 0) {
            messages.add(toAssistantToolMessage(assistantMessage, toolCalls));
            for (JsonNode toolCall : toolCalls) {
                String toolName = toolCall.path("function").path("name").asText();
                String content = executeTool(toolName, toolCall.path("function").path("arguments").asText("{}"));
                messages.add(Map.of(
                        "role", "tool",
                        "tool_call_id", toolCall.path("id").asText(),
                        "name", toolName,
                        "content", content
                ));
            }
            body.remove("tools");
            body.remove("tool_choice");
            body.put("messages", messages);
            assistantMessage = callChatCompletions(baseUrl, apiKey, body);
        }
        return assistantMessage.path("content").asText("");
    }

    private List<ChatKnowledge> findKnowledge(String message) {
        Map<String, String> config = aiConfigService.getAll();
        if (!Boolean.parseBoolean(config.getOrDefault("rag_enabled", "true"))) {
            return List.of();
        }
        String keyword = pickKeyword(message);
        int limit = parseInt(config.get("rag_top_k"), 4);
        List<ChatKnowledge> knowledge = chatMapper.searchKnowledge(keyword, Math.max(1, Math.min(limit, 8)));
        return knowledge.isEmpty() ? chatMapper.listKnowledge().stream().limit(Math.max(1, Math.min(limit, 8))).toList() : knowledge;
    }

    private JsonNode callChatCompletions(String baseUrl, String apiKey, Map<String, Object> body) throws Exception {
        String response = restClient.post()
                .uri(baseUrl + "/chat/completions")
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .body(body)
                .retrieve()
                .body(String.class);
        return objectMapper.readTree(response).path("choices").path(0).path("message");
    }

    private Map<String, Object> toAssistantToolMessage(JsonNode assistantMessage, JsonNode toolCalls) {
        Map<String, Object> message = new LinkedHashMap<>();
        message.put("role", "assistant");
        message.put("content", assistantMessage.path("content").isTextual() ? assistantMessage.path("content").asText() : "");
        message.put("tool_calls", objectMapper.convertValue(toolCalls, new TypeReference<List<Map<String, Object>>>() {}));
        return message;
    }

    private String executeTool(String toolName, String arguments) throws Exception {
        JsonNode args = parseArguments(arguments);
        if ("search_products".equals(toolName)) {
            String keyword = args.path("keyword").asText("");
            int limit = Math.max(1, Math.min(args.path("limit").asInt(5), 10));
            List<Product> products = productService.listOnSale(null, keyword).stream().limit(limit).toList();
            return objectMapper.writeValueAsString(products.stream().map(this::productToolDto).toList());
        }
        if ("search_knowledge".equals(toolName)) {
            String keyword = args.path("keyword").asText("");
            int limit = Math.max(1, Math.min(args.path("limit").asInt(4), 8));
            return objectMapper.writeValueAsString(chatMapper.searchKnowledge(keyword, limit));
        }
        return "{}";
    }

    private Map<String, Object> productToolDto(Product product) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", product.getId());
        row.put("name", product.getName());
        row.put("category", product.getCategory());
        row.put("price", product.getPrice());
        row.put("stock", product.getStock());
        row.put("description", product.getDescription());
        row.put("status", product.getStatus());
        return row;
    }

    private JsonNode parseArguments(String arguments) {
        try {
            return objectMapper.readTree(arguments);
        } catch (Exception e) {
            return objectMapper.createObjectNode();
        }
    }

    private Map<String, Object> searchProductsTool() {
        return Map.of(
                "type", "function",
                "function", Map.of(
                        "name", "search_products",
                        "description", "Search pet mall products by keyword and return product name, category, price, stock and description.",
                        "parameters", Map.of(
                                "type", "object",
                                "properties", Map.of(
                                        "keyword", Map.of("type", "string", "description", "Product keyword, category or feature."),
                                        "limit", Map.of("type", "integer", "description", "Maximum result count.")
                                ),
                                "required", List.of("keyword")
                        )
                )
        );
    }

    private Map<String, Object> searchKnowledgeTool() {
        return Map.of(
                "type", "function",
                "function", Map.of(
                        "name", "search_knowledge",
                        "description", "Search customer-service knowledge base entries for pet mall rules, orders, after-sales and merchant operations.",
                        "parameters", Map.of(
                                "type", "object",
                                "properties", Map.of(
                                        "keyword", Map.of("type", "string", "description", "Knowledge-base keyword."),
                                        "limit", Map.of("type", "integer", "description", "Maximum result count.")
                                ),
                                "required", List.of("keyword")
                        )
                )
        );
    }

    private String localReply(User user, String message, List<ChatKnowledge> knowledge) {
        StringBuilder reply = new StringBuilder();
        if (user.isMerchant()) {
            reply.append("商家您好，我可以协助处理入驻审核、商品上架、上下架、订单发货和商品打回问题。\n");
        } else {
            reply.append("您好，我是宠物商城智能客服，可以帮您解答商品、购物车、订单、发货和售后问题。\n");
        }
        if (!knowledge.isEmpty()) {
            reply.append("\n根据当前问题，我找到这些参考信息：\n");
            for (ChatKnowledge item : knowledge) {
                reply.append("【").append(item.getTitle()).append("】")
                        .append(trim(item.getContent(), 180)).append("\n");
            }
        }
        List<Product> products = productService.listOnSale(null, pickKeyword(message));
        if (!products.isEmpty()) {
            reply.append("\n相关在售商品：\n");
            products.stream().limit(3).forEach(product -> reply.append("- ")
                    .append(product.getName()).append("，")
                    .append(product.getCategory()).append("，￥").append(product.getPrice())
                    .append("，库存 ").append(product.getStock()).append("\n"));
        }
        reply.append("\n如果您能补充订单号、商品名称或具体问题，我可以继续帮您定位。");
        return reply.toString();
    }

    private String buildContext(User user, List<ChatKnowledge> knowledge) {
        StringBuilder context = new StringBuilder();
        context.append("当前用户角色：").append(user.getRole()).append("；显示名：").append(user.getDisplayName()).append("。\n");
        context.append("宠物商城业务规则：普通用户可浏览商品、加购物车、下单和取消未发货订单；商家审核通过后可上架商品并发货；管理员负责审核、账号、商品和 AI 配置。\n");
        if (!knowledge.isEmpty()) {
            context.append("知识库参考：\n");
            for (ChatKnowledge item : knowledge) {
                context.append("- ").append(item.getTitle()).append("：").append(trim(item.getContent(), 300)).append("\n");
            }
        }
        return context.toString();
    }

    private String buildMeta(String source, List<ChatKnowledge> knowledge) {
        try {
            List<String> titles = knowledge.stream().map(ChatKnowledge::getTitle).toList();
            return objectMapper.writeValueAsString(Map.of("source", source, "knowledge", titles));
        } catch (Exception e) {
            return "{\"source\":\"" + source + "\"}";
        }
    }

    private String buildTitle(String message) {
        String text = trim(message, 30);
        return StringUtils.hasText(text) ? text : "新对话";
    }

    private String pickKeyword(String message) {
        if (!StringUtils.hasText(message)) {
            return "宠物";
        }
        String text = message.replaceAll("[，。！？、,.!?]", " ").trim();
        for (String token : text.split("\\s+")) {
            if (token.length() >= 2) {
                return token.length() > 20 ? token.substring(0, 20) : token;
            }
        }
        return text.length() > 20 ? text.substring(0, 20) : text;
    }

    private String trim(String value, int maxLength) {
        if (value == null) {
            return "";
        }
        return value.length() > maxLength ? value.substring(0, maxLength) + "..." : value;
    }

    private String trimTrailingSlash(String value) {
        return value == null ? "" : value.replaceAll("/+$", "");
    }

    private int parseInt(String value, int fallback) {
        try {
            return Integer.parseInt(value);
        } catch (Exception e) {
            return fallback;
        }
    }

    private double parseDouble(String value, double fallback) {
        try {
            return Double.parseDouble(value);
        } catch (Exception e) {
            return fallback;
        }
    }
}
