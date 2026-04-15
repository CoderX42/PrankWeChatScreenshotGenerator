# 恶搞聊天截图神器

> **仅供娱乐恶搞使用，生成内容均为模拟，请勿用于欺骗、冒充他人或任何违法用途。**

一款 Android 聊天对话生成器，支持自定义文字、时间、头像，真实可滚动聊天界面，白天/黑夜双主题，内置红包卡片，一键分享截图。

---

## 功能特性

- **真实聊天界面**：数据驱动 Jetpack Compose LazyColumn，非"画布截图"，界面可滚动
- **明暗主题切换**：白天（浅灰背景 + 绿色气泡）/ 黑夜（纯黑背景 + 深色底栏），会话级独立配置
- **支持多种消息类型**
  - 文本气泡（己方/对方，左右对齐）
  - 图片消息（本地路径或占位图）
  - 语音消息（自定义秒数）
  - 时间分隔条
  - 系统通知灰条（如"对方撤回了一条消息"）
  - **红包卡片**（橙红渐变，自定义祝福语、状态、可选金额文案）
- **编辑器**：消息增删改排序、会话元信息编辑（昵称、状态栏时间等）
- **导出分享**：对聊天页同一 Composable 区域截图并通过系统分享发送
- **本地持久化**：Room 数据库存储多个会话草稿，启动自动恢复

---

## 技术栈

| 层级 | 技术 |
|------|------|
| 语言 | Kotlin 2.1.0 |
| UI | Jetpack Compose + Material3 |
| 导航 | Navigation Compose |
| 持久化 | Room 2.6 + kotlinx.serialization |
| 图片加载 | Coil 2.7 |
| 最低 SDK | 26（Android 8.0） |
| 目标 SDK | 35（Android 15） |

---

## 项目结构

```
app/src/main/java/com/prank/wechat/
├── core/
│   ├── model/
│   │   ├── ChatMessage.kt      # 消息密封类（Text / Image / Voice / Timestamp / SystemNotice / RedPacket）
│   │   └── ChatSession.kt      # 会话数据类 + LightColors / DarkColors 色板
│   ├── db/                     # Room 数据库（AppDatabase / SessionDao / SessionEntity）
│   └── data/
│       └── SessionRepository.kt
├── ui/theme/
│   └── ChatTheme.kt            # CompositionLocal + Color 扩展属性
├── feature/
│   ├── home/
│   │   └── HomeScreen.kt       # 会话列表首页 + 免责声明横幅
│   ├── editor/
│   │   ├── EditorViewModel.kt  # 消息 CRUD / 主题切换 / Room 持久化
│   │   └── EditorScreen.kt     # 编辑器 + 添加消息底部弹窗
│   ├── chat/
│   │   ├── ChatScreen.kt       # 聊天主界面（顶栏 + LazyColumn + 底栏）
│   │   ├── MessageRow.kt       # 各类消息行组件
│   │   └── RedPacketBubble.kt  # 红包卡片组件
│   └── export/
│       ├── ExportScreen.kt     # 预览 + Picture 捕获 + 系统分享
│       └── ExportUtils.kt      # Bitmap 工具函数
└── MainActivity.kt             # NavHost（home → editor → preview）
```

---

## 快速开始

### 环境要求

- Android Studio Ladybug（2024.2）或更新版本
- Android SDK 35
- JDK 17

### 构建步骤

```bash
# 1. 克隆或解压项目
cd PrankWeChatScreenshotGenerator

# 2. 用 Android Studio 打开（File → Open）
#    首次打开会自动同步 Gradle 依赖（需联网）

# 3. 连接设备或启动模拟器，点击 Run
```

> 如果 `local.properties` 中的 `sdk.dir` 路径不正确，Android Studio 会自动提示修正。

---

## 使用说明

### 新建对话

1. 首页点击右上角 **+** 按钮新建会话
2. 在「会话设置」卡片里填写**对方昵称**、**状态栏时间**，选择**白天/黑夜主题**
3. 点击右下角 **+** 浮动按钮，在底部弹窗选择消息类型并填写内容

### 添加红包

在「添加消息」弹窗中选择 **红包** 标签：

| 字段 | 说明 |
|------|------|
| 发送方 | 己方（右侧）/ 对方（左侧） |
| 祝福语 | 红包卡片中间文字，如「恭喜发财，大吉大利」 |
| 卡片标题 | 底部小字，如「微信红包」 |
| 展示金额 | 可选，留空则不显示具体金额 |
| 状态 | 未领取 / 已领取 / 已过期 |

### 切换主题

在编辑器「会话设置」区域点击**白天**或**黑夜**按钮，聊天界面即时刷新。

### 预览与分享

点击编辑器右上角**预览**按钮，进入预览页后点击**分享图标**，即可将当前可视区域截图通过系统分享发送到相册、微信等任意 App。

---

## 消息类型速览

| 类型 | 说明 |
|------|------|
| 文本 | 多行文字气泡，左右对齐 |
| 图片 | 本地图片或灰色占位图 |
| 语音 | 显示麦克风图标 + 秒数 |
| 时间条 | 居中灰字（如「18:29」「昨天」） |
| 系统通知 | 居中小字（如「对方撤回了一条消息」） |
| 红包 | 橙红渐变卡片 + 祝福语 + 状态 |

---

## 明暗主题色板

| Token | 白天 | 黑夜 |
|-------|------|------|
| 聊天背景 | `#EDEDED` | `#111111` |
| 己方气泡 | `#95EC69` | `#3D8A3D` |
| 对方气泡 | `#FFFFFF` | `#2C2C2C` |
| 底栏背景 | `#F7F7F7` | `#1C1C1C` |
| 时间文字 | `#B2B2B2` | `#666666` |

---

## 免责声明

本工具**仅供个人娱乐、短视频道具、恶搞创作**使用。生成的聊天截图均为模拟内容，与真实的微信、支付宝等商业产品无关。

- 请勿用于伪造证据、诈骗、冒充他人等违法行为
- 请勿用于传播虚假信息或误导他人
- 开发者不承担因滥用本工具产生的任何法律责任

---

## License

MIT License — 个人学习与娱乐用途开源，商业使用请自行评估合规风险。
