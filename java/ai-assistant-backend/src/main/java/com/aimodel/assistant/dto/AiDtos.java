package com.aimodel.assistant.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;

import java.util.List;

public class AiDtos {

    public static class AiResponse<T> {
        private boolean success;
        private T data;
        private String error;
        private String modelOutput;

        public AiResponse() {
        }

        public AiResponse(boolean success, T data, String error, String modelOutput) {
            this.success = success;
            this.data = data;
            this.error = error;
            this.modelOutput = modelOutput;
        }

        public static <T> AiResponse<T> ok(T data) {
            return new AiResponse<>(true, data, null, null);
        }

        public static <T> AiResponse<T> fail(String error, String modelOutput) {
            return new AiResponse<>(false, null, error, modelOutput);
        }

        public boolean isSuccess() {
            return success;
        }

        public void setSuccess(boolean success) {
            this.success = success;
        }

        public T getData() {
            return data;
        }

        public void setData(T data) {
            this.data = data;
        }

        public String getError() {
            return error;
        }

        public void setError(String error) {
            this.error = error;
        }

        public String getModelOutput() {
            return modelOutput;
        }

        public void setModelOutput(String modelOutput) {
            this.modelOutput = modelOutput;
        }
    }

    public static class CodegenRequest {
        @NotBlank
        private String requirement;
        private String constraints;
        private String stack;
        @Pattern(regexp = "^[a-zA-Z]+$", message = "language should be ascii letters")
        private String language;

        public String getRequirement() {
            return requirement;
        }

        public void setRequirement(String requirement) {
            this.requirement = requirement;
        }

        public String getConstraints() {
            return constraints;
        }

        public void setConstraints(String constraints) {
            this.constraints = constraints;
        }

        public String getStack() {
            return stack;
        }

        public void setStack(String stack) {
            this.stack = stack;
        }

        public String getLanguage() {
            return language;
        }

        public void setLanguage(String language) {
            this.language = language;
        }
    }

    public static class CodegenData {
        private String javaCode;
        private String sql;
        private String apiDocs;
        private String notes;

        public String getJavaCode() {
            return javaCode;
        }

        public void setJavaCode(String javaCode) {
            this.javaCode = javaCode;
        }

        public String getSql() {
            return sql;
        }

        public void setSql(String sql) {
            this.sql = sql;
        }

        public String getApiDocs() {
            return apiDocs;
        }

        public void setApiDocs(String apiDocs) {
            this.apiDocs = apiDocs;
        }

        public String getNotes() {
            return notes;
        }

        public void setNotes(String notes) {
            this.notes = notes;
        }
    }

    public static class BugfixRequest {
        @NotBlank
        private String errorLog;
        private String contextCode;
        private String language;

        public String getErrorLog() {
            return errorLog;
        }

        public void setErrorLog(String errorLog) {
            this.errorLog = errorLog;
        }

        public String getContextCode() {
            return contextCode;
        }

        public void setContextCode(String contextCode) {
            this.contextCode = contextCode;
        }

        public String getLanguage() {
            return language;
        }

        public void setLanguage(String language) {
            this.language = language;
        }
    }

    public static class BugfixData {
        private String rootCause;
        private String fixPlan;
        private String patchCode;

        public String getRootCause() {
            return rootCause;
        }

        public void setRootCause(String rootCause) {
            this.rootCause = rootCause;
        }

        public String getFixPlan() {
            return fixPlan;
        }

        public void setFixPlan(String fixPlan) {
            this.fixPlan = fixPlan;
        }

        public String getPatchCode() {
            return patchCode;
        }

        public void setPatchCode(String patchCode) {
            this.patchCode = patchCode;
        }
    }

    public static class DocgenRequest {
        @NotBlank
        private String projectText;
        @Pattern(regexp = "^(resume|techDoc)$")
        private String type;
        @Pattern(regexp = "^(formal|business|friendly)$")
        private String tone;

        public String getProjectText() {
            return projectText;
        }

        public void setProjectText(String projectText) {
            this.projectText = projectText;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public String getTone() {
            return tone;
        }

        public void setTone(String tone) {
            this.tone = tone;
        }
    }

    public static class DocgenData {
        private String markdown;
        private List<String> highlights;

        public String getMarkdown() {
            return markdown;
        }

        public void setMarkdown(String markdown) {
            this.markdown = markdown;
        }

        public List<String> getHighlights() {
            return highlights;
        }

        public void setHighlights(List<String> highlights) {
            this.highlights = highlights;
        }
    }
}

