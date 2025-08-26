# 贡献指南 Contributing Guide

感谢您对SimpleWeather项目的兴趣！我们欢迎各种形式的贡献。

## 🚀 如何贡献

### 🐛 报告Bug
1. 检查 [Issues](https://github.com/StarLake-Studio/SimpleWeather/issues) 确认bug未被报告过
2. 创建新Issue，包含：
   - 详细的bug描述
   - 复现步骤
   - 设备信息和Android版本
   - 相关截图或日志

### 💡 提出新功能
1. 在Issues中搜索类似的功能请求
2. 创建Feature Request，说明：
   - 功能的目的和使用场景
   - 预期的实现方式
   - 可能的替代方案

### 📝 提交代码
1. Fork项目到您的账号
2. 创建功能分支：`git checkout -b feature/your-feature-name`
3. 进行开发并确保代码质量
4. 提交更改：`git commit -m 'feat: add some feature'`
5. 推送分支：`git push origin feature/your-feature-name`
6. 创建Pull Request

## 📋 开发规范

### 代码风格
- 遵循 [Kotlin编码规范](https://kotlinlang.org/docs/coding-conventions.html)
- 使用4个空格缩进
- 类和函数要有适当的注释
- 变量和函数命名要清晰易懂

### 提交信息规范
使用 [Conventional Commits](https://www.conventionalcommits.org/) 规范：

```
<type>[optional scope]: <description>

[optional body]

[optional footer(s)]
```

类型包括：
- `feat`: 新功能
- `fix`: 修复bug
- `docs`: 文档更新
- `style`: 代码格式调整
- `refactor`: 代码重构
- `test`: 测试相关
- `chore`: 其他杂项

### 分支命名
- `feature/feature-name` - 新功能开发
- `bugfix/bug-description` - bug修复
- `hotfix/critical-fix` - 紧急修复
- `docs/documentation-update` - 文档更新

## 🧪 测试要求

### 测试覆盖
- 新功能必须包含相应的单元测试
- UI变更需要包含UI测试
- 确保所有测试通过

### 运行测试
```bash
# 运行单元测试
./gradlew test

# 运行UI测试
./gradlew connectedAndroidTest
```

## 📦 构建和发布

### 本地构建
```bash
# 清理项目
./gradlew clean

# 构建Debug版本
./gradlew assembleDebug

# 构建Release版本
./gradlew assembleRelease
```

### 代码检查
```bash
# 运行lint检查
./gradlew lint

# 检查代码格式
./gradlew spotlessCheck
```

## 📖 项目架构

### 目录结构
- `app/src/main/java/com/simpleweather/` - 主要源代码
  - `data/` - 数据层（API、Repository、Model）
  - `ui/` - UI层（Activity、Fragment、ViewModel）
  - `utils/` - 工具类
- `app/src/main/res/` - 资源文件
- `app/src/test/` - 单元测试
- `app/src/androidTest/` - UI测试

### 技术栈
- Kotlin + Android Jetpack
- MVVM架构模式
- Retrofit + OkHttp网络层
- Material Design 3

## ❓ 需要帮助？

如果您在贡献过程中遇到任何问题：

1. 查看项目的 [文档](./README.md)
2. 搜索现有的 [Issues](https://github.com/StarLake-Studio/SimpleWeather/issues)
3. 在 [Discussions](https://github.com/StarLake-Studio/SimpleWeather/discussions) 中提问
4. 联系维护者

## 📄 行为准则

请阅读并遵守我们的 [行为准则](./CODE_OF_CONDUCT.md)。我们致力于为所有人提供友好、安全的社区环境。

## 🎉 致谢

感谢所有为这个项目做出贡献的开发者！您的贡献让SimpleWeather变得更好。

---

再次感谢您的贡献！🙏
