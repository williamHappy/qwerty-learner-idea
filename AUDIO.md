# 音频文件说明

## 当前状态

当前项目包含占位音频文件（空的 WAV 文件），需要替换为真实的音效文件。

## 音频文件位置

```
src/main/resources/sounds/
├── keypress.wav    # 键盘按键音
├── correct.wav     # 输入正确音效
└── wrong.wav       # 输入错误音效
```

## 音频格式要求

- **格式**: WAV (Waveform Audio File Format)
- **编码**: PCM
- **采样率**: 44100 Hz 或 48000 Hz
- **位深度**: 16-bit
- **声道**: 单声道或立体声
- **时长**: 建议 0.1-0.5 秒（短促）
- **文件大小**: 建议 < 50 KB

## 音频建议

### 1. keypress.wav（键盘音）
- **类型**: 短促的点击声
- **音量**: 中等
- **时长**: 0.05-0.1 秒
- **风格**: 机械键盘或静音键盘音

### 2. correct.wav（正确音）
- **类型**: 正面反馈音
- **音量**: 中等
- **时长**: 0.1-0.2 秒
- **风格**: 清脆的"叮"声或柔和的成功提示音

### 3. wrong.wav（错误音）
- **类型**: 负面反馈音
- **音量**: 稍大（以引起注意）
- **时长**: 0.1-0.3 秒
- **风格**: 低沉的"嗡"声或柔和的错误提示音

## 获取音频文件

### 方法 1: 从在线资源获取

免费音效网站：
- [Freesound.org](https://freesound.org/) - 需要注册
- [Zapsplat.com](https://www.zapsplat.com/) - 免费音效库
- [Mixkit.co](https://mixkit.co/free-sound-effects/) - 免费商用

搜索关键词：
- "keyboard typing"
- "success chime"
- "error beep"

### 方法 2: 使用音频编辑软件创建

推荐工具：
- **Audacity** (免费) - https://www.audacityteam.org/
- **Ocenaudio** (免费) - https://www.ocenaudio.com/
- **Adobe Audition** (付费)

### 方法 3: 使用代码生成

可以使用 Python 生成简单的音效：

```python
import numpy as np
from scipy.io import wavfile

def generate_beep(frequency=440, duration=0.1, sample_rate=44100):
    t = np.linspace(0, duration, int(sample_rate * duration), False)
    wave = np.sin(2 * np.pi * frequency * t)
    # 添加淡入淡出
    fade_len = int(sample_rate * 0.01)
    wave[:fade_len] *= np.linspace(0, 1, fade_len)
    wave[-fade_len:] *= np.linspace(1, 0, fade_len)
    # 转换为 16-bit 整数
    audio = (wave * 32767).astype(np.int16)
    return audio

# 生成正确音效
correct_audio = generate_beep(880, 0.15)  # A5 音符
wavfile.write('correct.wav', 44100, correct_audio)

# 生成错误音效
wrong_audio = generate_beep(220, 0.2)  # A3 音符
wavfile.write('wrong.wav', 44100, wrong_audio)

# 生成键盘音
keypress_audio = generate_beep(1000, 0.05)  # 高频短音
wavfile.write('keypress.wav', 44100, keypress_audio)
```

## 替换步骤

1. 准备三个 WAV 文件：
   - `keypress.wav`
   - `correct.wav`
   - `wrong.wav`

2. 替换现有文件：
   ```bash
   cp /path/to/new/keypress.wav src/main/resources/sounds/keypress.wav
   cp /path/to/new/correct.wav src/main/resources/sounds/correct.wav
   cp /path/to/new/wrong.wav src/main/resources/sounds/wrong.wav
   ```

3. 重新构建插件：
   ```bash
   ./gradlew buildPlugin
   ```

4. 在测试 IDE 中验证音效

## 音效控制

用户可以在插件设置中控制音效：
- **键盘音效**: `Settings` → `Tools` → `Qwerty Learner` → 键盘音效
- 音效可以随时开启/关闭

## 许可证注意

- 确保使用的音频文件允许在商业项目中使用
- 查看音频资源的许可协议
- CC0 (Creative Commons Zero) 和 Public Domain 的音频可以自由使用
- CC BY 等协议可能需要署名

## 测试音效

替换后，建议在测试环境中验证：
1. 启动打字练习
2. 输入正确字符，确认 "correct.wav" 播放
3. 输入错误字符，确认 "wrong.wav" 播放
4. 检查音量是否适中
5. 确认音效不会干扰打字节奏
