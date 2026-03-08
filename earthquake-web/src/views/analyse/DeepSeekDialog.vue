<template>
  <div>
    <el-button type="primary" @click="openDialog">询问 DeepSeek</el-button>

    <el-dialog
        title="与 DeepSeek 对话"
        :visible.sync="dialogVisible"
        width="60%"
        :before-close="handleClose"
        append-to-body
        :close-on-click-modal="false"
    >
      <div v-loading="isLoading" element-loading-text="正在思考中...">
        <el-input
            type="textarea"
            :rows="4"
            placeholder="请输入您的问题..."
            v-model="question"
            style="margin-bottom: 15px;"
            :disabled="isLoading"
        >
        </el-input>

        <div v-if="answer" class="answer-area">
          <strong>DeepSeek 回答:</strong>
          <pre>{{ answer }}</pre>
        </div>

        <el-alert
            v-if="error"
            :title="'出错了: ' + error"
            type="error"
            show-icon
            style="margin-top: 15px;"
            :closable="false"
        >
        </el-alert>
      </div>

      <span slot="footer" class="dialog-footer">
        <el-button @click="handleClose" :disabled="isLoading">取 消</el-button>
        <el-button
            type="primary"
            @click="submitQuestion"
            :disabled="!question.trim() || isLoading"
        >
          {{ isLoading ? '发送中...' : '发 送' }}
        </el-button>
      </span>
    </el-dialog>
  </div>
</template>

<!--<script>-->
<!--import axios from 'axios'; // 引入 axios-->

<!--export default {-->
<!--  name: 'DeepSeekDialog',-->
<!--  data() {-->
<!--    return {-->
<!--      dialogVisible: false, // 控制对话框显示/隐藏-->
<!--      question: '',         // 存储用户输入的问题-->
<!--      answer: '',           // 存储 DeepSeek 的回答-->
<!--      isLoading: false,     // 加载状态标志-->
<!--      error: null,          // 存储可能发生的错误信息-->
<!--    };-->
<!--  },-->
<!--  methods: {-->
<!--    // 打开对话框的方法-->
<!--    openDialog() {-->
<!--      // 可以在打开时重置状态-->
<!--      this.question = '';-->
<!--      this.answer = '';-->
<!--      this.error = null;-->
<!--      this.isLoading = false;-->
<!--      this.dialogVisible = true;-->
<!--    },-->

<!--    // 处理关闭对话框的方法（点击按钮或'x'）-->
<!--    handleClose() {-->
<!--      // 如果正在加载，可以提示用户确认是否关闭-->
<!--      if (this.isLoading) {-->
<!--        this.$confirm('正在请求 DeepSeek，确定要关闭吗？', '提示', {-->
<!--          confirmButtonText: '确定',-->
<!--          cancelButtonText: '取消',-->
<!--          type: 'warning'-->
<!--        }).then(() => {-->
<!--          // 用户确认关闭-->
<!--          this.dialogVisible = false;-->
<!--        }).catch(() => {-->
<!--          // 用户点击取消，不执行任何操作-->
<!--        });-->
<!--      } else {-->
<!--        // 非加载状态，直接关闭-->
<!--        this.dialogVisible = false;-->
<!--      }-->
<!--    },-->

<!--    // 提交问题给 DeepSeek API 的方法-->
<!--    async submitQuestion() {-->
<!--      // 简单校验问题是否为空-->
<!--      if (!this.question.trim()) {-->
<!--        this.$message.warning('请输入问题！');-->
<!--        return;-->
<!--      }-->

<!--      // 进入加载状态，并清空旧数据-->
<!--      this.isLoading = true;-->
<!--      this.answer = '';-->
<!--      this.error = null;-->

<!--      // -&#45;&#45; ！！！极其重要的安全警告！！！ -&#45;&#45;-->
<!--      // 在生产环境中，切勿像这样直接在前端代码中暴露你的 API 密钥。-->
<!--      // 这只是一个演示示例。-->
<!--      // 理想情况下，应使用一个安全的后端代理服务器来处理 API 调用。-->
<!--      const apiKey = 'sk-81db21afe3524286af8bc64ccf9af981'; // <&#45;&#45; 替换为你的密钥，或使用更安全的方式管理-->
<!--      // -&#45;&#45; ！！！安全警告结束！！！ -&#45;&#45;-->

<!--      // DeepSeek API 端点 (请从官方文档确认此 URL)-->
<!--      const apiUrl = 'https://api.deepseek.com/chat/completions'; // 这是常见的端点，请核实-->

<!--      // 请求头-->
<!--      const headers = {-->
<!--        'Content-Type': 'application/json',-->
<!--        'Authorization': `Bearer ${apiKey}`, // 使用 Bearer Token 认证-->
<!--      };-->

<!--      // 请求体 (根据你使用的 DeepSeek 模型和文档进行调整)-->
<!--      const requestBody = {-->
<!--        model: 'deepseek-chat', // 或指定模型，如 'deepseek-coder'-->
<!--        messages: [-->
<!--          // 如果需要，可以添加 system 角色的消息:-->
<!--          // { "role": "system", "content": "你是一个乐于助人的助手。" },-->
<!--          { "role": "user", "content": this.question } // 用户的问题-->
<!--        ],-->
<!--        // 如果需要，添加其他参数 (如 temperature, max_tokens, stream: false 等)-->
<!--        stream: false, // 本示例不使用流式传输-->
<!--      };-->

<!--      try {-->
<!--        console.log("正在发送请求给 DeepSeek:", requestBody);-->
<!--        // 发送 POST 请求-->
<!--        const response = await axios.post(apiUrl, requestBody, { headers });-->
<!--        console.log("收到来自 DeepSeek 的响应:", response.data);-->

<!--        // 解析回答 (根据 DeepSeek 实际返回的结构调整)-->
<!--        if (response.data && response.data.choices && response.data.choices.length > 0) {-->
<!--          // 检查消息结构-->
<!--          const message = response.data.choices[0].message;-->
<!--          if (message && message.content) {-->
<!--            // 获取回答内容并去除首尾空格-->
<!--            this.answer = message.content.trim();-->
<!--          } else {-->
<!--            // 如果响应中没有 message.content-->
<!--            throw new Error("API 响应格式不符合预期 (缺少 message content)。");-->
<!--          }-->
<!--        } else {-->
<!--          // 如果响应中没有 choices 数组或数组为空-->
<!--          throw new Error("API 响应格式不符合预期 (缺少 choices 或为空)。");-->
<!--        }-->

<!--      } catch (err) {-->
<!--        // 处理请求过程中发生的错误-->
<!--        console.error('调用 DeepSeek API 时出错:', err);-->
<!--        if (err.response) {-->
<!--          // 请求已发出，但服务器返回了非 2xx 的状态码-->
<!--          this.error = `API 错误 ${err.response.status}: ${err.response.data?.error?.message || err.message}`;-->
<!--        } else if (err.request) {-->
<!--          // 请求已发出，但没有收到响应 (网络问题)-->
<!--          this.error = '无法连接到 DeepSeek API，请检查网络连接。';-->
<!--        } else {-->
<!--          // 设置请求时触发了错误-->
<!--          this.error = `请求配置错误: ${err.message}`;-->
<!--        }-->
<!--      } finally {-->
<!--        // 无论成功或失败，最终都结束加载状态-->
<!--        this.isLoading = false;-->
<!--      }-->
<!--    },-->
<!--  },-->
<!--};-->
<!--</script>-->
<script>
import axios from 'axios'; // 引入 axios

export default {
  name: 'DeepSeekDialog',
  data() {
    return {
      dialogVisible: false, // 控制对话框显示/隐藏
      question: '',         // 存储用户输入的问题
      answer: '',           // 存储 DeepSeek 的回答
      isLoading: false,     // 加载状态标志
      error: null,          // 存储可能发生的错误信息
    };
  },
  methods: {
    // 打开对话框的方法
    openDialog() {
      // 可以在打开时重置状态
      this.question = '';
      this.answer = '';
      this.error = null;
      this.isLoading = false;
      this.dialogVisible = true;
    },

    // 处理关闭对话框的方法（点击按钮或'x'）
    handleClose() {
      if (this.isLoading) {
        this.$confirm('正在请求 DeepSeek，确定要关闭吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          this.dialogVisible = false;
        }).catch(() => {
          // 用户点击取消，不执行任何操作
        });
      } else {
        this.dialogVisible = false;
      }
    },

    // 提交问题给 DeepSeek API 的方法
    async submitQuestion() {
      // 1. 简单校验问题是否为空
      if (!this.question.trim()) {
        this.$message.warning('请输入问题！');
        return;
      }

      // --- 新增：问题过滤逻辑 ---
      // 2. 检查问题是否包含 "地震" 关键词
      const requiredKeyword = '地震';
      if (!this.question.includes(requiredKeyword)) {
        // 如果问题中不包含 "地震"，则提示用户并阻止后续操作
        this.$message.warning(`抱歉，我目前只回答与“${requiredKeyword}”相关的问题。`);
        this.answer = ''; // 清空可能存在的旧回答
        this.error = null; // 清空可能存在的旧错误
        // 注意：这里不设置 isLoading = true，因为没有发起请求
        return; // 提前退出函数，不执行 API 调用
      }
      // --- 过滤逻辑结束 ---

      // 3. 进入加载状态，并清空旧数据 (只有在问题通过过滤后才执行)
      this.isLoading = true;
      this.answer = '';
      this.error = null;

      // --- ！！！极其重要的安全警告！！！ ---
      // 在生产环境中，切勿像这样直接在前端代码中暴露你的 API 密钥。
      // 这只是一个演示示例。
      // 理想情况下，应使用一个安全的后端代理服务器来处理 API 调用。
      const apiKey = 'sk-81db21afe3524286af8bc64ccf9af981'; // <-- 替换为你的密钥，或使用更安全的方式管理
      // --- ！！！安全警告结束！！！ ---

      // DeepSeek API 端点 (请从官方文档确认此 URL)
      const apiUrl = 'https://api.deepseek.com/chat/completions'; // 这是常见的端点，请核实

      // 请求头
      const headers = {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${apiKey}`, // 使用 Bearer Token 认证
      };

      // 请求体 (根据你使用的 DeepSeek 模型和文档进行调整)
      const requestBody = {
        model: 'deepseek-chat', // 或指定模型，如 'deepseek-coder'
        messages: [
          // { "role": "system", "content": "你是一个乐于助人的助手。" },
          { "role": "user", "content": this.question } // 用户的问题
        ],
        stream: false, // 本示例不使用流式传输
      };

      try {
        console.log("正在发送请求给 DeepSeek:", requestBody);
        // 发送 POST 请求
        const response = await axios.post(apiUrl, requestBody, { headers });
        console.log("收到来自 DeepSeek 的响应:", response.data);

        // 解析回答
        if (response.data && response.data.choices && response.data.choices.length > 0) {
          const message = response.data.choices[0].message;
          if (message && message.content) {
            this.answer = message.content.trim();
          } else {
            throw new Error("API 响应格式不符合预期 (缺少 message content)。");
          }
        } else {
          throw new Error("API 响应格式不符合预期 (缺少 choices 或为空)。");
        }

      } catch (err) {
        // 处理请求过程中发生的错误
        console.error('调用 DeepSeek API 时出错:', err);
        if (err.response) {
          this.error = `API 错误 ${err.response.status}: ${err.response.data?.error?.message || err.message}`;
        } else if (err.request) {
          this.error = '无法连接到 DeepSeek API，请检查网络连接。';
        } else {
          this.error = `请求配置错误: ${err.message}`;
        }
        this.answer = ''; // 出错时清空回答区域
      } finally {
        // 无论成功或失败，最终都结束加载状态
        this.isLoading = false;
      }
    },
  },
};
</script>

<style scoped>
/* 回答显示区域的样式 */
.answer-area {
  margin-top: 20px; /* 与输入框的间距 */
  padding: 15px; /* 内边距 */
  background-color: #f9f9f9; /* 浅灰色背景 */
  border: 1px solid #eee; /* 边框 */
  border-radius: 4px; /* 圆角 */
  white-space: pre-wrap; /* 保留空白符序列，允许换行 */
  word-wrap: break-word; /* 长单词换行 */
  max-height: 400px; /* 限制最大高度 */
  overflow-y: auto; /* 内容超出时显示垂直滚动条 */
}

/* 回答区域标题样式 */
.answer-area strong {
  display: block; /* 独占一行 */
  margin-bottom: 8px; /* 与回答内容的间距 */
  color: #333; /* 标题颜色 */
}

/* 回答区域 <pre> 标签样式 */
.answer-area pre {
  margin: 0; /* 移除默认外边距 */
  font-family: inherit; /* 继承父元素字体 */
  font-size: 14px; /* 字体大小 */
  color: #555; /* 回答文本颜色 */
}

/* 确保加载遮罩覆盖内容区域 */
.el-dialog__body {
  position: relative;
}
</style>