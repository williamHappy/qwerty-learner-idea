# 发布检查清单

## 前置条件

- [ ] 所有功能已实现并测试
- [ ] 代码已提交到版本控制
- [ ] 已创建标签（tag）

## 构建验证

- [ ] **编译成功**
  - 状态: ⚠️ 已知问题 - SSL 证书错误导致依赖下载失败
  - 解决方案: 需要在有网络访问的环境下重新构建
  - 当前配置: Gradle 8.5 + Kotlin 1.9.0

- [ ] **测试通过**
  - 状态: ⚠️ 跳过 - 需要先解决编译问题

- [ ] **插件包生成**
  - 命令: `./gradlew buildPlugin`
  - 输出: `build/distributions/qwerty-learner-idea-1.0.0.zip`

## 文档检查

- [x] **README.md** - 包含安装、使用、开发指南
- [x] **CHANGELOG.md** - 版本历史记录
- [x] **AUDIO.md** - 音频文件说明
- [ ] **LICENSE** - 需要添加许可证文件

## 插件元数据

检查 `src/main/resources/META-INF/plugin.xml`:

- [x] **插件 ID**: `com.qwerty.learner.idea`
- [x] **名称**: Qwerty Learner
- [x] **版本**: 1.0.0
- [x] **描述**: 中英文描述已添加
- [ ] **供应商信息**:
  - 邮箱: `your@email.com` - ⚠️ 需要更新
  - URL: `https://github.com/yourusername/qwerty-learner-idea` - ⚠️ 需要更新

## IntelliJ 版本兼容性

```xml
<idea-version since-build="231" until-build="241.*"/>
```

- [x] **最低版本**: 2023.1
- [x] **最高版本**: 2024.1
- [ ] 测试在不同版本上的兼容性

## 音频文件

- [ ] **keypress.wav** - 当前为空占位文件
- [ ] **correct.wav** - 当前为空占位文件
- [ ] **wrong.wav** - 当前为空占位文件
- ⚠️ **必须替换**为真实音频文件才能发布

## JetBrains Marketplace 发布准备

### 1. 创建开发者账号

- [ ] 注册 JetBrains Marketplace 账号
  - 网站: https://plugins.jetbrains.com/
  - 需要 JetBrains Account

### 2. 准备插件素材

- [ ] **图标** (必需)
  - 尺寸: 40x40, 80x80, 200x200 像素
  - 格式: PNG
  - 路径: `src/main/resources/images/`

- [ ] **截图** (必需)
  - 至少 1 张，最多 10 张
  - 推荐尺寸: 1280x720 或 1920x1080
  - 展示主要功能

- [ ] **描述** (已有)
  - 英文描述 (必需)
  - 中文描述 (可选但推荐)

### 3. 插件签名（可选但推荐）

```bash
# 生成证书链
./gradlew signPlugin
```

需要环境变量：
- `CERTIFICATE_CHAIN`
- `PRIVATE_KEY`
- `PRIVATE_KEY_PASSWORD`

### 4. 版本发布

```bash
# 创建标签
git tag -a v1.0.0 -m "Release v1.0.0"
git push origin v1.0.0

# 构建插件包
./gradlew buildPlugin

# 或直接发布（需要 token）
./gradlew publishPlugin
```

## 发布步骤

### 通过网站发布

1. 访问 https://plugins.jetbrains.com/
2. 登录账号
3. 点击 "Upload plugin"
4. 上传 `build/distributions/qwerty-learner-idea-1.0.0.zip`
5. 填写插件信息：
   - 名称: Qwerty Learner
   - 描述: （使用 plugin.xml 中的描述）
   - 版本: 1.0.0
   - 变更日志: （从 CHANGELOG.md 复制）
6. 上传图标和截图
7. 选择兼容的 IDE 版本
8. 提交审核

### 通过 Gradle 发布

```bash
# 设置 token
export PUBLISH_TOKEN=your_token_here

# 发布
./gradlew publishPlugin
```

## 审核注意事项

1. **审核时间**: 通常 1-3 个工作日
2. **常见拒绝原因**:
   - 插件在 IDE 中崩溃
   - 描述不准确
   - 素材缺失或不符合要求
   - 侵犯版权
   - 安全问题

3. **准备应对**:
   - 提供详细的使用说明
   - 确保插件稳定运行
   - 检查所有第三方资源许可

## 发布后

- [ ] 通知用户更新（如果有现有用户）
- [ ] 监控下载量和评分
- [ ] 回应用户反馈
- [ ] 准备后续版本

## 当前状态总结

### ✅ 已完成
- 代码实现完成
- 文档齐全（README, CHANGELOG, AUDIO）
- Git 提交记录完整

### ⚠️ 待解决
1. **网络/SSL 问题** - 需要在有网络访问的环境下完成构建
2. **音频文件** - 需要替换为真实音效
3. **元数据** - 需要更新供应商邮箱和 URL
4. **图标** - 需要设计插件图标
5. **截图** - 需要拍摄功能截图
6. **许可证** - 需要添加 LICENSE 文件

### 📋 发布前必需
1. 在可用的网络环境下成功构建插件
2. 替换音频占位文件
3. 添加插件图标
4. 更新供应商信息
5. 添加 LICENSE 文件

## 快速发布命令（当环境就绪后）

```bash
# 1. 更新供应商信息
# 编辑 src/main/resources/META-INF/plugin.xml

# 2. 添加 LICENSE 文件
echo "MIT License" > LICENSE

# 3. 替换音频文件
# cp /path/to/real/audio/* src/main/resources/sounds/

# 4. 构建插件
./gradlew clean buildPlugin

# 5. 检查插件包
ls -lh build/distributions/

# 6. 创建标签
git tag -a v1.0.0 -m "Release v1.0.0"
git push origin v1.0.0

# 7. 发布到 Marketplace
./gradlew publishPlugin
```
