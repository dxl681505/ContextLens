# ContextLens — 全局选文智能助手

Android 原生应用，通过 `PROCESS_TEXT` Intent 机制接入任意 APP 的系统选文菜单，提供翻译、解释、搜索、保存到 APP 四个入口。

## 功能

- **翻译**：调用 LLM 翻译选中文本，支持自定义 Prompt
- **解释**：调用 LLM 解释选中文本含义
- **搜索**：Google / 百度 / DuckDuckGo 多引擎搜索
- **保存**：本地 Room 数据库 + Obsidian URI + Notion API 同步

## 技术栈

- **UI**: XML View + Material Design (Android 10+)
- **数据库**: Room
- **网络**: Retrofit + OkHttp
- **语言**: Kotlin 1.9.20

## 项目结构

```
ContextLens/
├── app/
│   ├── build.gradle.kts
│   ├── proguard-rules.pro
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/example/contextlens/
│       │   ├── ContextLensApp.kt
│       │   ├── ProcessTextActivity.kt
│       │   ├── data/           (Room: SavedSnippet, AppSettings, DAOs)
│       │   ├── ui/             (MainActivity, Fragments, Dialogs, ViewModels)
│       │   ├── network/        (ApiClient, LlmApi, NotionApi)
│       │   └── utils/          (LlmService, MarkdownExporter, ObsidianHelper, PromptTemplate)
│       └── res/
│           ├── layout/         (activity, fragment, dialog, item XML)
│           ├── values/         (colors, strings, themes, arrays)
│           └── drawable/       (bg_frosted_dialog.xml)
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
└── gradle/wrapper/
```

## 运行

1. 使用 Android Studio 打开 `ContextLens` 项目
2. 等待 Gradle 同步完成
3. 连接设备或启动模拟器
4. 点击 Run

## API 预设

| 厂商 | Base URL | 默认模型 |
|------|----------|----------|
| OpenAI | `https://api.openai.com/v1/` | `gpt-4o-mini` |
| DeepSeek | `https://api.deepseek.com` | `deepseek-chat` |
| Gemini | `https://generativelanguage.googleapis.com/v1beta/openai/` | `gemini-1.5-flash` |

## 模板变量

- `{selected_text}` — 选中的文本
- `{target_lang}` — 目标语言（翻译）
- `{source_app}` — 来源应用
- `{query}` — 搜索关键词

