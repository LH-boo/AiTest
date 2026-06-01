package com.aimodel.assistant.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class JsonExtractionUtil {

    private static final Pattern CODE_FENCE_JSON = Pattern.compile("```(?:json)?\\s*(\\{[\\s\\S]*?\\})\\s*```", Pattern.CASE_INSENSITIVE);

    public static JsonNode parseModelJson(ObjectMapper objectMapper, String modelOutput) throws Exception {
        if (modelOutput == null) {
            throw new IllegalArgumentException("modelOutput is null");
        }

        String text = modelOutput.trim();
        Matcher m = CODE_FENCE_JSON.matcher(text);
        if (m.find()) {
            String json = m.group(1);
            return objectMapper.readTree(json);
        }

        int firstBrace = text.indexOf('{');
        int lastBrace = text.lastIndexOf('}');
        if (firstBrace < 0 || lastBrace <= firstBrace) {
            throw new IllegalArgumentException("Cannot find JSON object in model output.");
        }

        String jsonCandidate = text.substring(firstBrace, lastBrace + 1);
        return objectMapper.readTree(jsonCandidate);
    }
}

