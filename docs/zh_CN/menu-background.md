# 菜单背景制作指南（简体中文）

本文面向整合包开发者，说明如何使用 Custom Main Menu 为游戏主菜单制作静态背景、轮播背景、全景背景和叠加图层。

## 1. 配置文件位置

- 配置文件：`config/CustomMainMenu/mainmenu.json`
- 编码：UTF-8（不支持 ANSI/GBK，否则读取时会报错）
- 首次启动且没有 `mainmenu.json` 时，会自动从模组内置模板 `assets/custommainmenu/mainmenu_default.json` 生成一份默认配置。
- 其他自定义界面使用同目录下的其他 `.json` 文件，文件名即界面名（例如 `singleplayer.json`）。
- 热重载：在主菜单按 `Ctrl + R` 重新加载配置；按 `Ctrl + Shift + R` 同时重新加载配置和资源包贴图。

## 2. 贴图放在哪里

菜单贴图按 Minecraft 资源包规则加载，路径格式为 `<命名空间>:<路径>`。

例如配置中写：

```json
"image": "mypack:textures/gui/menu_bg.png"
```

实际文件应放在：

```text
resourcepacks/MyMenuPack/assets/mypack/textures/gui/menu_bg.png
```

资源包基础结构示例：

```text
resourcepacks/MyMenuPack/
├── pack.mcmeta
└── assets/
    └── mypack/
        └── textures/
            └── gui/
                ├── menu_bg_day.png
                ├── menu_bg_night.png
                └── logo.png
```

`pack.mcmeta` 示例（Minecraft 1.12.2）：

```json
{
  "pack": {
    "pack_format": 3,
    "description": "My Menu Pack"
  }
}
```

把资源包放进 `resourcepacks/` 并在游戏内资源包界面启用即可。请注意：

- 命名空间和路径建议全部使用小写字母、数字、下划线。
- 引用原版贴图使用 `minecraft:textures/...`，引用模组自带贴图使用 `custommainmenu:textures/...`。
- 背景图建议使用 PNG，支持透明通道。
- 图片地址也可以使用 `web:<URL>` 从网络加载；以 `.apng` 结尾的地址会按 APNG 动画贴图处理。

## 3. 静态背景（`other.background`）

菜单背景写在 `other.background` 中。最简单的全屏背景：

```json
{
  "other": {
    "background": {
      "image": "mypack:textures/gui/menu_bg_day.png",
      "mode": "fill"
    }
  }
}
```

`mode` 支持以下值（不区分大小写）：

| mode | 说明 |
| --- | --- |
| `fill`（默认） | 等比缩放铺满整个屏幕，超出的部分会被裁切 |
| `stretch` | 直接拉伸到整个屏幕，不保持比例 |
| `center` | 按贴图原始像素尺寸居中显示，不缩放 |
| `tile` | 按贴图原始像素尺寸平铺整个屏幕 |

如果需要恢复原版选项界面的泥土背景，可以写：

```json
{
  "other": {
    "background": "options"
  }
}
```

## 4. 轮播背景（Slideshow）

`other.background` 支持多张图片轮播淡入淡出：

```json
{
  "other": {
    "background": {
      "image": "mypack:textures/gui/menu_bg_day.png",
      "mode": "fill",
      "slideshow": {
        "images": [
          "mypack:textures/gui/menu_bg_day.png",
          "mypack:textures/gui/menu_bg_night.png"
        ],
        "displayDuration": 100,
        "fadeDuration": 20,
        "shuffle": false,
        "synced": false
      }
    }
  }
}
```

说明：

- `image`：仍然必须填写，作为轮播加载前的初始背景贴图。
- `images`：轮播使用的贴图列表。
- `displayDuration`：每张图停留时间（游戏刻，20 刻 = 1 秒），默认 `60`。
- `fadeDuration`：淡入淡出时间（游戏刻），默认 `20`。
- `shuffle`：是否打乱播放顺序，默认 `false`。
- `synced`：设为 `true` 时，其他自定义界面复用主菜单的轮播序列；仅在非主菜单界面中有意义。

## 5. 全景背景（`other.panorama`）

全景背景由 6 张立方体贴图组成，可叠加在背景图下方，也可单独使用：

```json
{
  "other": {
    "panorama": {
      "images": "mypack:textures/gui/panorama/panorama_%c.png",
      "blur": true,
      "gradient": true,
      "animate": true,
      "animationSpeed": 1,
      "position": 0,
      "synced": false
    }
  }
}
```

说明：

- `images`：6 张贴图的路径模板，`%c` 会被替换为 `0` 到 `5`，对应 6 个面。
- `blur`：是否开启模糊效果。
- `gradient`：是否叠加渐变暗角遮罩。
- `animate`：是否自动旋转，默认 `true`。
- `animationSpeed`：旋转速度，默认 `1`。
- `position`：`animate` 为 `false` 时的固定旋转角度位置。
- `synced`：设为 `true` 时与其他界面同步旋转进度。

绘制顺序：全景背景在最底层；若同时配置了 `other.background`，背景图会绘制在全景之上；两者都未配置时，最底层为黑色。

## 6. 前景叠加图层（`images`）

除整屏背景外，还可以通过 `images` 添加 Logo、装饰框等前景图片，绘制在背景之上、按钮和文字之下：

```json
{
  "alignments": {
    "my_center": {
      "factorWidth": 0.5,
      "factorHeight": 0.5
    }
  },
  "images": {
    "logo": {
      "image": "mypack:textures/gui/logo.png",
      "hoverImage": "mypack:textures/gui/logo_hover.png",
      "posX": 0,
      "posY": 20,
      "width": 256,
      "height": 128,
      "alignment": "top_center"
    }
  }
}
```

- `alignment`：对齐基准点，内置值有 `top_left`、`top_center`、`top_right`、`left_center`、`center`、`right_center`、`bottom_left`、`bottom_center`、`bottom_right`、`button`。
- 实际位置计算公式：`x = 屏幕宽 * factorWidth + posX`，`y = 屏幕高 * factorHeight + posY`。
- 可在顶层 `alignments` 中自定义锚点，`factorWidth`、`factorHeight` 取值范围为 0 到 1。
- `hoverImage`：可选，鼠标悬停时替换显示的图片。
- 图片也支持用 `slideshow` 对象替代 `image`，字段与背景轮播相同（`images`、`displayDuration`、`fadeDuration`、`shuffle`）。

菜单整体绘制顺序为：全景背景 → `other.background` → `images` → `splash-text` → `labels` → `buttons`。

## 7. 不同界面缩放倍率的版本

配置文件支持按 GUI 缩放倍率提供专用版本：

- `mainmenu_small.json`：GUI 缩放 1
- `mainmenu_normal.json`：GUI 缩放 2
- `mainmenu_large.json`：GUI 缩放 3
- `mainmenu_auto.json`：自动缩放

没有后缀的 `mainmenu.json` 作为标准版本。如果不同缩放倍率下需要不同尺寸的菜单背景，可以按需添加对应文件。

## 8. 完整示例

```json
{
  "other": {
    "panorama": {
      "images": "minecraft:textures/gui/title/background/panorama_%c.png",
      "blur": true,
      "gradient": true,
      "animate": true,
      "animationSpeed": 1
    },
    "background": {
      "image": "mypack:textures/gui/menu_bg_day.png",
      "mode": "fill",
      "slideshow": {
        "images": [
          "mypack:textures/gui/menu_bg_day.png",
          "mypack:textures/gui/menu_bg_night.png"
        ],
        "displayDuration": 100,
        "fadeDuration": 20,
        "shuffle": false
      }
    }
  },
  "images": {
    "logo": {
      "image": "mypack:textures/gui/logo.png",
      "posX": -128,
      "posY": 20,
      "width": 256,
      "height": 96,
      "alignment": "top_center"
    }
  }
}
```

如果只想要一张静态背景图，删除 `panorama` 和 `slideshow` 即可，只保留 `other.background` 的 `image` 和 `mode`。

## 9. 窗口标题与图标

在主菜单配置的 `other.window` 中可以自定义游戏窗口标题和图标：

```json
{
  "other": {
    "window": {
      "title": "My Modpack",
      "icon16": "mypack:textures/gui/icon16.png",
      "icon32": "mypack:textures/gui/icon32.png",
      "icon48": "mypack:textures/gui/icon48.png",
      "icon64": "mypack:textures/gui/icon64.png",
      "icon128": "mypack:textures/gui/icon128.png"
    }
  }
}
```

- `title`：窗口标题，可选。
- `icon16`、`icon32`、`icon48`、`icon64`、`icon128`：16×16 到 128×128 的窗口图标（PNG），均可选；建议同时提供多个尺寸，方便 2K/4K 以及高 DPI 任务栏清晰显示，贴图路径规则与背景图一致。

## 10. 入场淡入动画

`images`、`buttons`、`labels` 的每个元素都支持独立的入场淡入动画，字段单位为秒：

```json
{
  "buttons": {
    "singleplayer": {
      "text": "menu.singleplayer",
      "posX": -72,
      "posY": -19,
      "width": 144,
      "height": 27,
      "alignment": "center",
      "fadeInDelay": 0.35,
      "fadeInDuration": 1.0,
      "action": {
        "type": "openGui",
        "gui": "singleplayer"
      }
    }
  }
}
```

- `fadeInDelay`：打开界面后延迟多少秒开始淡入，默认 `0`。
- `fadeInDuration`：从完全透明到完全不透明所需的秒数；两个字段都为 `0` 时不播放动画，直接显示。
- 按钮在淡入完成前不可点击；鼠标悬停效果也会在完全显示后生效。
- 可用于实现 Logo 淡入、按钮依次出现、书页贴纸延迟出现等效果。

## 11. 固定 GUI 缩放与固定布局画布

### 固定 GUI 缩放倍率

在 `other` 中配置 `forceGuiScale`，可以让该界面忽略玩家视频设置里的“界面尺寸”，始终使用固定的 GUI 缩放倍率：

```json
{
  "other": {
    "forceGuiScale": 2
  }
}
```

- `forceGuiScale`：固定 GUI 缩放倍率，通常为 `1`、`2`、`3`；设为 `0` 或不写则使用玩家当前 GUI 缩放。
- 只对配置了该字段的 CMM 界面生效；如果主菜单与 `info.json`、`credits.json` 需要保持一致的比例，请在各自 JSON 中填写相同数值。
- 推荐使用 `2`；窗口分辨率较小时不要设置过大，否则界面元素可能超出屏幕。

### 固定布局画布（所有屏幕布局比例一致）

`forceGuiScale` 只固定缩放倍率，界面逻辑宽高仍会随窗口分辨率变化。如果希望布局比例在任意分辨率和宽高比下都完全相同，可以配置 `guiLayout`：

```json
{
  "other": {
    "guiLayout": {
      "width": 480,
      "height": 270,
      "mode": "contain"
    }
  }
}
```

- `width` / `height`：设计画布的逻辑宽高，所有元素坐标按这个固定画布计算，例如 `480×270`（16:9）。
- `mode`：
  - `contain`（默认）：保持画布宽高比并完整显示，非相同宽高比的屏幕两侧或上下会留黑边。
  - `stretch`：拉伸铺满整个窗口，但宽高比不同时画面会变形。
  - `cover`：保持比例铺满窗口，多出的部分会被裁切，贴近屏幕边缘的元素可能被裁掉。
- `guiLayout` 的优先级高于 `forceGuiScale`，同时配置时使用 `guiLayout`。
- 鼠标悬停、点击和 tooltip 坐标会自动按画布变换换算，不需要额外配置。

## 12. 2K / 4K 屏幕适配

- 推荐使用 `guiLayout`（如 `480×270`，`contain` 模式），这样 2560×1440、3840×2160 等 16:9 屏幕会自动等比铺满，布局比例保持一致。
- 背景建议使用 2560×1440 或 3840×2160 贴图；4K 背景清晰度主要取决于原图分辨率。
- UI 小贴图（按钮、书页槽位、半透明面板等）建议使用设计尺寸的 4～8 倍分辨率，避免 4K 下放大发散。
- CMM 会对非 `minecraft:` 命名空间的菜单贴图启用线性过滤（`GL_LINEAR`），减少缩放后的锯齿和闪烁；原版像素风贴图仍保持最近邻过滤。
- 窗口图标建议同时配置 `icon16`、`icon32`、`icon48`、`icon64`、`icon128`，由系统按 DPI 选择合适尺寸。
- 相同路径的贴图实例会被软引用缓存复用，减少重复解码和对象占用；网络图片、APNG 上传到显存后会释放 CPU 侧临时图像缓冲，配置重载时自动清空贴图缓存。
- 加载失败的贴图会进入负缓存，避免反复重试；配置重载成功后，旧配置使用的网络图片/APNG 显存纹理会在客户端主线程显式释放。
