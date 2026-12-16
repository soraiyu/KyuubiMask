# KyuubiMask 🦊

**守护日常通知隐私**

[![License](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
[![F-Droid](https://img.shields.io/f-droid/v/com.rtneg.kyuubimask.svg)](https://f-droid.org/packages/com.rtneg.kyuubimask/)

[English](README.md) | [日本語](README.ja.md) | [简体中文](README.zh-CN.md) | [한국어](README.ko.md)

---

**KyuubiMask 会尽快把通知内容替换为“新通知”，让旁人即使看到你的屏幕，也难以读到你收到的消息。** 本应用不会显示或保存任何通知内容。

无论是在电车上、办公桌前，还是与家人朋友在一起，它都能减少通知被旁人窥视的风险；锁屏时显示的通知、截图中带入的通知内容也同样受到保护。点按被遮罩的通知会直接打开原应用，不会先显示通知内容。在屏幕共享或演示等屏幕可见的场合，它同样能保护你的隐私。

> **说明**：本项目包含 AI 生成的代码，以在保持代码质量与安全标准的同时加快开发。简体中文文档为 AI 起草，欢迎母语者审校与指正。

## 功能

- 🔒 **隐私优先**：完全离线，不收集任何数据
- 👀 **防止旁人窥视**：避免身边的人读到通知内容
- 📱 **锁屏隐私**：手机锁定时也隐藏敏感信息
- 📸 **防止截图泄露**：被遮罩的通知不会在截图中暴露内容
- 🦊 **智能通知遮罩**：自动把敏感内容替换为“新通知”
- 🎯 **支持大多数应用**：可为大多数已安装应用启用遮罩；Slack、Discord、WhatsApp、LINE、Telegram、Messenger、KakaoTalk、Signal、WeChat 为内置预设
- 🔲 **快速设置磁贴**：在通知栏中一键开启或关闭遮罩
- 🎛️ **应用内开关**：在设置界面的状态卡片中快速切换
- 📳 **震动模式**：可为遮罩通知选择短震动、双击震动、心形震动或长震动

## 支持的应用

KyuubiMask 支持**大多数已安装的应用**。在设置中点按“添加自定义应用…”即可选择其他要遮罩的应用。

**内置预设**

- Slack
- Discord
- WhatsApp
- LINE
- Telegram
- Messenger
- KakaoTalk
- Signal
- WeChat（微信）

## 隐私优先

详情请参阅[隐私政策](PRIVACY.md)（英文）。

- ❌ 无 INTERNET 权限——完全离线运行
- ❌ 不收集、不存储、不传输任何数据
- ❌ 不记录通知内容
- ❌ 无追踪、分析或广告
- ✅ 完全开源——MIT 许可证，所有代码均可审查

## 下载

- **F-Droid（推荐）**：https://f-droid.org/packages/com.rtneg.kyuubimask/
- **GitHub Releases**：https://github.com/soraiyu/KyuubiMask/releases
- **Obtainium**：可通过 [Obtainium](https://github.com/ImranR98/Obtainium) 从 GitHub Releases 获取更新；也可导入本仓库的 [`obtainium_config.json`](obtainium_config.json)

### 中国大陆用户：使用 F-Droid 镜像

本应用已上架 F-Droid 官方存储库。如果在中国大陆下载较慢，可以在 F-Droid 客户端中调整官方镜像的使用：打开 F-Droid →「设置」→「存储库」→「F-Droid」，在官方镜像列表中保留启用位于中国的镜像（例如清华大学 TUNA 镜像 `mirrors.tuna.tsinghua.edu.cn`、南京大学镜像 `mirrors.nju.edu.cn`，如列表中有提供），并可停用速度较慢的镜像。

镜像只是官方存储库的副本，无需另外添加第三方存储库；客户端会校验存储库索引的签名。镜像同步可能略有延迟，最新版本出现的时间可能晚于官方源。

### 签名证书

从 GitHub Releases（以及通过 Obtainium）下载的 APK 由开发者签名，签名证书 SHA-256 指纹为：

```
94:BA:60:3E:6C:1D:D5:C4:78:5A:91:DC:CB:FD:14:00:DF:5B:B5:6D:F0:91:E2:22:EB:D7:A2:0A:19:99:DD:59
```

可用以下命令验证下载的 APK：

```bash
apksigner verify --print-certs app-release.apk
```

注意：F-Droid 版由 F-Droid 签名，指纹与上不同，两个版本不能互相覆盖安装。

## 使用方法

1. 安装 APK
2. 打开应用
3. 点按“授予通知访问权限”
4. 在系统设置中启用 KyuubiMask
5. 让目标应用（例如 Slack）发送一条通知
6. 确认通知内容已被替换为“新通知”

> **💡 想稍后查看通知内容？**
> 本应用不会保存通知内容。如需事后查看，可使用 Android 自带的“通知历史记录”（设置 → 通知 → 通知历史记录；Android 11 及以上部分设备支持，可能需要先在设置中启用）。

## 问题、支持与贡献

- 💬 [在 GitHub Issues 提问](https://github.com/soraiyu/KyuubiMask/issues)
- 🤝 [贡献指南](CONTRIBUTING.md)（英文）
- 🌐 官方网站：https://kyuubimask.rtneg.com
- 🌐 欢迎指出翻译问题——如果应用或文档中的措辞在您的语言里显得不自然，请通过 issue 告诉我们

## 许可证

本项目采用 [MIT License](LICENSE)。源代码：https://github.com/soraiyu/KyuubiMask
