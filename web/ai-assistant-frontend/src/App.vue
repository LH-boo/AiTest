<template>
  <div class="page">
    <header class="header">
      <h1>智能代码助手 & 文档生成器</h1>
      <p>对接豆包大模型 · 代码生成 / Bug 分析 / 文档生成</p>
    </header>

    <nav class="tabs">
      <button
        v-for="tab in tabs"
        :key="tab.id"
        class="tab"
        :class="{ active: activeTab === tab.id }"
        :disabled="loading"
        @click="activeTab = tab.id"
      >
        {{ tab.label }}
      </button>
    </nav>

    <div class="card">
      <!-- 代码生成 -->
      <template v-if="activeTab === 'codegen'">
        <div class="field">
          <label>需求描述 <span class="hint">（必填）</span></label>
          <textarea
            v-model="forms.codegen.requirement"
            rows="5"
            placeholder="例如：实现一个用户注册接口，包含用户名、密码、邮箱字段，密码需加密存储..."
          />
        </div>
        <div class="field">
          <label>约束/偏好 <span class="hint">（可选）</span></label>
          <textarea
            v-model="forms.codegen.constraints"
            rows="2"
            placeholder="例如：使用 RESTful 风格，返回统一 Result 包装类..."
          />
        </div>
        <div class="row">
          <div class="field">
            <label>技术栈</label>
            <input v-model="forms.codegen.stack" placeholder="Spring Boot 2.7 + MySQL + JPA" />
          </div>
          <div class="field">
            <label>输出语言</label>
            <input v-model="forms.codegen.language" placeholder="java" />
          </div>
        </div>
        <button class="btn-primary" :disabled="loading || !forms.codegen.requirement.trim()" @click="submitCodegen">
          生成代码
        </button>
      </template>

      <!-- Bug 分析 -->
      <template v-else-if="activeTab === 'bugfix'">
        <div class="field">
          <label>报错日志 <span class="hint">（必填）</span></label>
          <textarea
            v-model="forms.bugfix.errorLog"
            rows="8"
            placeholder="粘贴完整的异常堆栈信息..."
          />
        </div>
        <div class="field">
          <label>相关代码 <span class="hint">（强烈建议提供，提升分析准确度）</span></label>
          <textarea
            v-model="forms.bugfix.contextCode"
            rows="6"
            placeholder="粘贴出错的类或方法代码..."
          />
        </div>
        <button class="btn-primary" :disabled="loading || !forms.bugfix.errorLog.trim()" @click="submitBugfix">
          分析并修复
        </button>
      </template>

      <!-- 文档生成 -->
      <template v-else>
        <div class="field">
          <label>项目经历 <span class="hint">（必填）</span></label>
          <textarea
            v-model="forms.docgen.projectText"
            rows="8"
            placeholder="描述项目背景、你的职责、使用的技术栈、取得的成果..."
          />
        </div>
        <div class="row">
          <div class="field">
            <label>输出类型</label>
            <select v-model="forms.docgen.type">
              <option value="resume">简历项目条目</option>
              <option value="techDoc">技术文档</option>
            </select>
          </div>
          <div class="field">
            <label>写作风格</label>
            <select v-model="forms.docgen.tone">
              <option value="formal">正式</option>
              <option value="business">商务</option>
              <option value="friendly">友好</option>
            </select>
          </div>
        </div>
        <button class="btn-primary" :disabled="loading || !forms.docgen.projectText.trim()" @click="submitDocgen">
          生成文档
        </button>
      </template>

      <span v-if="loading" class="loading">
        <span class="spinner" />
        AI 正在思考中...
      </span>
    </div>

    <div v-if="error" class="error-box">{{ error }}</div>

    <!-- 代码生成结果 -->
    <div v-if="activeTab === 'codegen' && result.codegen" class="result-box card">
      <h3>生成结果</h3>
      <div v-if="result.codegen.javaCode" class="result-section">
        <h4>Java 代码</h4>
        <pre>{{ result.codegen.javaCode }}</pre>
      </div>
      <div v-if="result.codegen.sql" class="result-section">
        <h4>SQL</h4>
        <pre>{{ result.codegen.sql }}</pre>
      </div>
      <div v-if="result.codegen.apiDocs" class="result-section">
        <h4>接口文档</h4>
        <pre>{{ result.codegen.apiDocs }}</pre>
      </div>
      <div v-if="result.codegen.notes" class="result-section">
        <h4>备注</h4>
        <pre>{{ result.codegen.notes }}</pre>
      </div>
    </div>

    <!-- Bug 分析结果 -->
    <div v-if="activeTab === 'bugfix' && result.bugfix" class="result-box card">
      <h3>分析结果</h3>
      <div v-if="result.bugfix.rootCause" class="result-section">
        <h4>根因分析</h4>
        <pre>{{ result.bugfix.rootCause }}</pre>
      </div>
      <div v-if="result.bugfix.fixPlan" class="result-section">
        <h4>修复方案</h4>
        <pre>{{ result.bugfix.fixPlan }}</pre>
      </div>
      <div v-if="result.bugfix.patchCode" class="result-section">
        <h4>修复代码</h4>
        <pre>{{ result.bugfix.patchCode }}</pre>
      </div>
    </div>

    <!-- 文档生成结果 -->
    <div v-if="activeTab === 'docgen' && result.docgen" class="result-box card">
      <h3>生成结果</h3>
      <div v-if="result.docgen.highlights && result.docgen.highlights.length" class="result-section">
        <h4>亮点提炼</h4>
        <ul style="margin: 0; padding-left: 20px;">
          <li v-for="(h, i) in result.docgen.highlights" :key="i">{{ h }}</li>
        </ul>
      </div>
      <div v-if="result.docgen.markdown" class="result-section">
        <h4>文档内容</h4>
        <pre>{{ result.docgen.markdown }}</pre>
      </div>
    </div>

    <div class="status-bar">
      后端地址：{{ apiBase }} · 请确保后端已在 IDEA 中启动（端口 8080）
    </div>
  </div>
</template>

<script>
const API_BASE = import.meta.env.VITE_API_BASE_URL || ''

export default {
  name: 'App',
  data() {
    return {
      activeTab: 'codegen',
      loading: false,
      error: '',
      apiBase: API_BASE || 'http://localhost:8080（通过代理）',
      tabs: [
        { id: 'codegen', label: '代码自动生成' },
        { id: 'bugfix', label: 'Bug 智能分析' },
        { id: 'docgen', label: '简历/文档生成' }
      ],
      result: {
        codegen: null,
        bugfix: null,
        docgen: null
      },
      forms: {
        codegen: {
          requirement: '',
          constraints: '',
          stack: 'Spring Boot 2.7 + MySQL + JPA',
          language: 'java'
        },
        bugfix: {
          errorLog: '',
          contextCode: '',
          language: 'java'
        },
        docgen: {
          projectText: '',
          type: 'techDoc',
          tone: 'formal'
        }
      }
    }
  },
  methods: {
    async callApi(path, payload) {
      this.loading = true
      this.error = ''

      try {
        const resp = await fetch(`${API_BASE}${path}`, {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify(payload)
        })

        const text = await resp.text()
        let json
        try {
          json = JSON.parse(text)
        } catch (e) {
          throw new Error('后端返回非 JSON，请确认后端已启动：' + text.slice(0, 200))
        }

        if (!resp.ok || json.success === false) {
          this.error = json.error || `请求失败 (HTTP ${resp.status})`
          if (json.modelOutput) {
            this.error += '\n\n模型原始输出：\n' + json.modelOutput.slice(0, 500)
          }
          return null
        }

        return json.data
      } catch (e) {
        this.error = e.message || String(e)
        return null
      } finally {
        this.loading = false
      }
    },

    async submitCodegen() {
      const data = await this.callApi('/api/codegen', {
        requirement: this.forms.codegen.requirement,
        constraints: this.forms.codegen.constraints,
        stack: this.forms.codegen.stack,
        language: this.forms.codegen.language
      })
      if (data) this.result.codegen = data
    },

    async submitBugfix() {
      const data = await this.callApi('/api/bugfix', {
        errorLog: this.forms.bugfix.errorLog,
        contextCode: this.forms.bugfix.contextCode,
        language: this.forms.bugfix.language
      })
      if (data) this.result.bugfix = data
    },

    async submitDocgen() {
      const data = await this.callApi('/api/docgen', {
        projectText: this.forms.docgen.projectText,
        type: this.forms.docgen.type,
        tone: this.forms.docgen.tone
      })
      if (data) this.result.docgen = data
    }
  }
}
</script>
