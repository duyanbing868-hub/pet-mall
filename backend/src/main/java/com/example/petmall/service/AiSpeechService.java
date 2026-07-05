package com.example.petmall.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Service
public class AiSpeechService {
    private final AiConfigService aiConfigService;
    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public AiSpeechService(AiConfigService aiConfigService) {
        this.aiConfigService = aiConfigService;
    }

    public String transcribe(MultipartFile file) throws Exception {
        Map<String, String> config = aiConfigService.getAll();
        if (!Boolean.parseBoolean(config.getOrDefault("asr_enabled", "false"))) {
            throw new IllegalStateException("后台尚未启用语音识别功能。");
        }

        String apiKey = config.get("api_key");
        String baseUrl = trimTrailingSlash(config.get("base_url"));
        String model = normalizeAsrModel(config.get("asr_model"));
        if (!StringUtils.hasText(apiKey) || !StringUtils.hasText(baseUrl) || !StringUtils.hasText(model)) {
            throw new IllegalStateException("请先在后台配置 API Key、Base URL 和语音识别模型。");
        }
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("请上传需要识别的音频文件。");
        }

        byte[] audioBytes = file.getBytes();
        MediaType mediaType = detectMediaType(file.getOriginalFilename(), file.getContentType(), audioBytes);
        String filename = normalizeFilename(file.getOriginalFilename(), audioBytes, mediaType);
        String url = baseUrl + "/audio/transcriptions";
        String boundary = "----petmall-asr-" + UUID.randomUUID();
        byte[] requestBody = buildMultipartBody(boundary, filename, mediaType.toString(), audioBytes, model);
        String response = sendTranscriptionRequest(url, apiKey, boundary, requestBody, model, filename, mediaType, audioBytes.length);

        if (!StringUtils.hasText(response)) {
            throw new IllegalStateException("语音识别接口无响应内容。");
        }

        JsonNode root = objectMapper.readTree(response);
        String text = root.path("text").asText("");
        if (!StringUtils.hasText(text)) {
            throw new IllegalStateException("语音识别接口未返回 text 字段。");
        }
        return text.trim();
    }

    private String sendTranscriptionRequest(
            String url,
            String apiKey,
            String boundary,
            byte[] requestBody,
            String model,
            String filename,
            MediaType mediaType,
            int audioSize
    ) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Authorization", "Bearer " + apiKey)
                .header("Accept", "application/json")
                .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                .POST(HttpRequest.BodyPublishers.ofByteArray(requestBody))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (response.statusCode() >= 200 && response.statusCode() < 300) {
            return response.body();
        }

        String detail = StringUtils.hasText(response.body()) ? response.body() : "无响应内容";
        String context = "url=" + url
                + ", model=" + model
                + ", file=" + filename
                + ", contentType=" + mediaType
                + ", size=" + audioSize + " bytes"
                + ", multipartSize=" + requestBody.length + " bytes";
        if (response.statusCode() == 422) {
            throw new IllegalStateException("语音识别服务拒收当前音频或参数。请求信息：" + context + "。服务端返回：422 " + detail);
        }
        throw new IllegalStateException("语音识别接口调用失败：HTTP " + response.statusCode() + "，请求信息：" + context + "，服务端返回：" + detail);
    }

    private byte[] buildMultipartBody(String boundary, String filename, String contentType, byte[] fileBytes, String model) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        writeUtf8(out, "--" + boundary + "\r\n");
        writeUtf8(out, "Content-Disposition: form-data; name=\"file\"; filename=\"" + escapeHeader(filename) + "\"\r\n");
        writeUtf8(out, "Content-Type: " + contentType + "\r\n\r\n");
        out.write(fileBytes);
        writeUtf8(out, "\r\n");
        writeUtf8(out, "--" + boundary + "\r\n");
        writeUtf8(out, "Content-Disposition: form-data; name=\"model\"\r\n\r\n");
        writeUtf8(out, model);
        writeUtf8(out, "\r\n");
        writeUtf8(out, "--" + boundary + "--\r\n");
        return out.toByteArray();
    }

    private void writeUtf8(ByteArrayOutputStream out, String value) throws Exception {
        out.write(value.getBytes(StandardCharsets.UTF_8));
    }

    private String escapeHeader(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private String normalizeFilename(String originalFilename, byte[] audioBytes, MediaType mediaType) {
        String name = StringUtils.hasText(originalFilename) ? originalFilename.trim() : "voice";
        String extension = extensionFor(audioBytes, mediaType);
        int dotIndex = name.lastIndexOf('.');
        if (dotIndex < 0) {
            return name + extension;
        }
        String currentExtension = name.substring(dotIndex).toLowerCase(Locale.ROOT);
        return currentExtension.equals(extension) ? name : name.substring(0, dotIndex) + extension;
    }

    private String extensionFor(byte[] audioBytes, MediaType mediaType) {
        if (MediaType.valueOf("audio/wav").equals(mediaType)) {
            return ".wav";
        }
        if (MediaType.valueOf("audio/mpeg").equals(mediaType)) {
            return ".mp3";
        }
        if (MediaType.valueOf("audio/ogg").equals(mediaType)) {
            return ".ogg";
        }
        if (MediaType.valueOf("audio/mp4").equals(mediaType)) {
            return ".m4a";
        }
        if (startsWith(audioBytes, new byte[] {0x1A, 0x45, (byte) 0xDF, (byte) 0xA3})) {
            return ".webm";
        }
        return ".webm";
    }

    private MediaType detectMediaType(String filename, String contentType, byte[] audioBytes) {
        if (startsWith(audioBytes, "RIFF".getBytes(StandardCharsets.US_ASCII)) && hasBytesAt(audioBytes, 8, "WAVE")) {
            return MediaType.valueOf("audio/wav");
        }
        if (startsWith(audioBytes, new byte[] {'I', 'D', '3'}) || startsWith(audioBytes, new byte[] {(byte) 0xFF, (byte) 0xFB})) {
            return MediaType.valueOf("audio/mpeg");
        }
        if (startsWith(audioBytes, "OggS".getBytes(StandardCharsets.US_ASCII))) {
            return MediaType.valueOf("audio/ogg");
        }
        if (hasBytesAt(audioBytes, 4, "ftyp")) {
            return MediaType.valueOf("audio/mp4");
        }
        if (startsWith(audioBytes, new byte[] {0x1A, 0x45, (byte) 0xDF, (byte) 0xA3})) {
            return MediaType.valueOf("audio/webm");
        }

        String lowerContentType = contentType == null ? "" : contentType.toLowerCase(Locale.ROOT);
        if (lowerContentType.startsWith("audio/")) {
            return MediaType.parseMediaType(lowerContentType);
        }

        String lowerName = filename == null ? "" : filename.toLowerCase(Locale.ROOT);
        if (lowerName.endsWith(".wav")) {
            return MediaType.valueOf("audio/wav");
        }
        if (lowerName.endsWith(".mp3")) {
            return MediaType.valueOf("audio/mpeg");
        }
        if (lowerName.endsWith(".ogg") || lowerName.endsWith(".opus")) {
            return MediaType.valueOf("audio/ogg");
        }
        if (lowerName.endsWith(".m4a") || lowerName.endsWith(".mp4")) {
            return MediaType.valueOf("audio/mp4");
        }
        if (lowerName.endsWith(".webm")) {
            return MediaType.valueOf("audio/webm");
        }
        return MediaType.APPLICATION_OCTET_STREAM;
    }

    private boolean startsWith(byte[] bytes, byte[] prefix) {
        if (bytes == null || bytes.length < prefix.length) {
            return false;
        }
        for (int i = 0; i < prefix.length; i++) {
            if (bytes[i] != prefix[i]) {
                return false;
            }
        }
        return true;
    }

    private boolean hasBytesAt(byte[] bytes, int offset, String expected) {
        byte[] expectedBytes = expected.getBytes(StandardCharsets.US_ASCII);
        if (bytes == null || bytes.length < offset + expectedBytes.length) {
            return false;
        }
        for (int i = 0; i < expectedBytes.length; i++) {
            if (bytes[offset + i] != expectedBytes[i]) {
                return false;
            }
        }
        return true;
    }

    private String trimTrailingSlash(String value) {
        return value == null ? "" : value.replaceAll("/+$", "");
    }

    private String normalizeAsrModel(String model) {
        return StringUtils.hasText(model) ? model.trim() : "FunAudioLLM/SenseVoiceSmall";
    }
}
