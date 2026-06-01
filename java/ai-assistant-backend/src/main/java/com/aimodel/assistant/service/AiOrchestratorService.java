package com.aimodel.assistant.service;

import com.aimodel.assistant.dto.AiDtos;
import com.aimodel.assistant.llm.ChatMessage;
import com.aimodel.assistant.llm.OpenAiChatClient;
import com.aimodel.assistant.util.JsonExtractionUtil;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
public class AiOrchestratorService {

    private final OpenAiChatClient openAiChatClient;
    private final ObjectMapper objectMapper;

    public AiOrchestratorService(OpenAiChatClient openAiChatClient, ObjectMapper objectMapper) {
        this.openAiChatClient = openAiChatClient;
        this.objectMapper = objectMapper;
    }

    public AiDtos.AiResponse<AiDtos.CodegenData> codegen(AiDtos.CodegenRequest req) {
        String modelOutput = null;
        try {
            String language = req.getLanguage() == null || req.getLanguage().trim().isEmpty() ? "java" : req.getLanguage();

            String system =
                    "你是资深 Java 工程师。\n" +
                    "你的任务：根据用户需求生成工程可用的代码与文档。\n" +
                    "要求：只返回“严格 JSON 对象”，不要返回任何 Markdown、不要使用代码围栏。\n" +
                    "JSON 必须且只能包含以下键：\n" +
                    "{\n" +
                    "  \"javaCode\": string,\n" +
                    "  \"sql\": string,\n" +
                    "  \"apiDocs\": string,\n" +
                    "  \"notes\": string\n" +
                    "}\n" +
                    "字符串内部请正确转义换行。";

            String user =
                    "用户需求：\n" +
                    nullToEmpty(req.getRequirement()) + "\n\n" +
                    "约束/偏好：\n" +
                    nullToEmpty(req.getConstraints()) + "\n\n" +
                    "技术栈（只作为参考）：\n" +
                    nullToEmpty(req.getStack()) + "\n\n" +
                    "输出语言：" + language;

            List<ChatMessage> messages = Arrays.asList(
                    new ChatMessage("system", system),
                    new ChatMessage("user", user)
            );

            modelOutput = openAiChatClient.chatCompletions(messages, 0.2);
            JsonNode jsonNode = JsonExtractionUtil.parseModelJson(objectMapper, modelOutput);
            AiDtos.CodegenData data = objectMapper.treeToValue(jsonNode, AiDtos.CodegenData.class);
            return AiDtos.AiResponse.ok(data);
        } catch (Exception e) {
            return AiDtos.AiResponse.fail("codegen failed: " + e.getMessage(), modelOutput);
        }
    }

    public AiDtos.AiResponse<AiDtos.BugfixData> bugfix(AiDtos.BugfixRequest req) {
        String modelOutput = null;
        try {
            String system =
                    "你是资深后端工程师，擅长定位 Java/Spring Boot 错误并给出可落地修复方案。\n" +
                    "要求：只返回“严格 JSON 对象”，不要返回任何 Markdown、不要使用代码围栏。\n" +
                    "JSON 必须且只能包含以下键：\n" +
                    "{\n" +
                    "  \"rootCause\": string,\n" +
                    "  \"fixPlan\": string,\n" +
                    "  \"patchCode\": string\n" +
                    "}\n" +
                    "patchCode 建议为可直接替换/粘贴的 Java 片段（包含必要的 import 或注释即可）。";

            String user =
                    "错误日志（原样粘贴）：\n" +
                    nullToEmpty(req.getErrorLog()) + "\n\n" +
                    "相关上下文代码（可选）：\n" +
                    nullToEmpty(req.getContextCode());

            List<ChatMessage> messages = Arrays.asList(
                    new ChatMessage("system", system),
                    new ChatMessage("user", user)
            );

            modelOutput = openAiChatClient.chatCompletions(messages, 0.2);
            JsonNode jsonNode = JsonExtractionUtil.parseModelJson(objectMapper, modelOutput);
            AiDtos.BugfixData data = objectMapper.treeToValue(jsonNode, AiDtos.BugfixData.class);
            return AiDtos.AiResponse.ok(data);
        } catch (Exception e) {
            return AiDtos.AiResponse.fail("bugfix failed: " + e.getMessage(), modelOutput);
        }
    }

    public AiDtos.AiResponse<AiDtos.DocgenData> docgen(AiDtos.DocgenRequest req) {
        String modelOutput = null;
        try {
            String system =
                    "你是技术写作者与工程面试官。\n" +
                    "你的任务：将用户输入的项目经历生成结构化文档。\n" +
                    "要求：只返回“严格 JSON 对象”，不要返回任何 Markdown、不要使用代码围栏。\n" +
                    "JSON 必须且只能包含以下键：\n" +
                    "{\n" +
                    "  \"markdown\": string,\n" +
                    "  \"highlights\": string[]\n" +
                    "}\n" +
                    "markdown 字段要包含可直接发布的 Markdown 内容。";

            String type = req.getType() == null ? "techDoc" : req.getType();
            String tone = req.getTone() == null ? "formal" : req.getTone();

            String user =
                    "项目经历（原样粘贴）：\n" +
                    nullToEmpty(req.getProjectText()) + "\n\n" +
                    "输出类型：" + type + "\n" +
                    "写作风格：" + tone;

            List<ChatMessage> messages = Arrays.asList(
                    new ChatMessage("system", system),
                    new ChatMessage("user", user)
            );

            modelOutput = openAiChatClient.chatCompletions(messages, 0.2);
            JsonNode jsonNode = JsonExtractionUtil.parseModelJson(objectMapper, modelOutput);
            AiDtos.DocgenData data = objectMapper.treeToValue(jsonNode, AiDtos.DocgenData.class);
            return AiDtos.AiResponse.ok(data);
        } catch (Exception e) {
            return AiDtos.AiResponse.fail("docgen failed: " + e.getMessage(), modelOutput);
        }
    }

    private static String nullToEmpty(String s) {
        return s == null ? "" : s;
    }
}

