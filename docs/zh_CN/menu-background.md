# 菜单背景制作指南（简体中文）

本文面向整合包开发者，说明如何使用 Custom Main Menu 为游戏主菜单制作静态背景、轮播背景、全景背景和叠加图层。

## 1. 配置文件位置

- 配置文件：`config/CustomMainMenu/mainmenu.json`
- 编码：UTF-8（不支持 ANSI/GBK，否则读取时会报错）
- 首次启动且没有 `mainmenu.json` 时，会自动从模组内置模板 `assets/custommainmenu/mainmenu_default.json` 生成一份默认配置。
- 其他自定义界面使用同目录下的其他 `.json` 文件，文件名即界面名（例如 `info.json`）。它们通过按钮 `action` 中的 `openGui` 打开，`gui` 写成 `custom.<名称>`（例如 `custom.info`、`custom.credits`）。注意 `openGui` 的 `singleplayer` 打开的是原版存档列表，不是 `singleplayer.json`；要打开自定义文件应写 `custom.singleplayer`。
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

没有后缀的 `mainmenu.json` 作为标准版本。如果当前 GUI 缩放对应的专用文件不存在，会回退使用标准 `mainmenu.json`。如果不同缩放倍率下需要不同尺寸的菜单背景，可以按需添加对应文件。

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

- `title`：窗口标题，可选；按原样字符串设置，不支持 `lang:` 本地化前缀和占位符替换。
- `icon16`、`icon32`、`icon48`、`icon64`、`icon128`：16×16 到 128×128 的窗口图标（PNG），均可选；建议同时提供多个尺寸，方便 2K/4K 以及高 DPI 任务栏清晰显示，图标路径必须是资源包内的 `namespace:path`，不支持 `web:` 远程地址。
- `title` 和图标路径如果写成数组，会在加载时从数组中随机选择一项。
- 窗口图标加载失败时不会影响菜单显示，只会在日志中记录警告。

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
  - `contain`（默认）：保持画布宽高比并完整显示，UI 元素按画布居中缩放，画布以外的区域不会绘制 UI；超出画布的元素会被裁剪，适合滚动文字/名单等效果。配置了 `other.background` 时背景仍会铺满整个屏幕；没有背景或全景时画布外显示黑色。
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

## 13. 文本本地化（i18n）

菜单中的按钮文本、按钮悬浮文本、按钮 tooltip、标签文本和标签悬浮文本都支持语言键本地化，避免在 JSON 中硬编码中文或英文。

### 使用 `lang:` 前缀

在任意文本字段前加上 `lang:`（或 `i18n:`）前缀，后面填写语言文件中的键名：

```json
{
  "labels": {
    "copyright": {
      "text": "lang:dwm.fm.copyright",
      "posX": -197,
      "posY": -10,
      "color": -1,
      "alignment": "bottom_right"
    }
  },
  "buttons": {
    "credits": {
      "text": "lang:dwm.fm.credits",
      "hoverText": "lang:dwm.fm.credits.hover",
      "tooltip": "lang:dwm.fm.credits.tooltip"
    }
  }
}
```

### 使用对象形式

也可以写成对象：

```json
"text": {
  "type": "localization",
  "key": "dwm.fm.credits"
}
```

`type` 也可以写 `lang`。

### 语言文件位置

语言文件放在资源包中，遵循 Minecraft 1.12.2 的语言文件规则，编码必须为 UTF-8：

```text
resourcepacks/MyMenuPack/assets/<命名空间>/lang/zh_cn.lang
resourcepacks/MyMenuPack/assets/<命名空间>/lang/en_us.lang
```

每行一个键值对：

```text
dwm.fm.credits=开发人员名单
dwm.fm.copyright=Copyright Mojang AB. Do not distribute!
```

- 游戏语言为简体中文时读取 `zh_cn.lang`，英文时读取 `en_us.lang`，其他语言同样按对应语言代码读取。
- `lang:` 文本会在绘制时根据当前游戏语言实时获取翻译；热重载配置或切换语言后会使用新的文本。
- 标签和按钮都可以使用 `lang:`，包括 `text`、`hoverText`、`tooltip`。
- 为了兼容旧配置，按钮和 tooltip 中不带前缀的普通字符串仍会按原版方式尝试作为语言键翻译；标签的普通字符串则按字面文本显示，需要本地化时请显式使用 `lang:` 前缀。

## 14. 元素标识与相对定位

参考 FancyMenu 的元素标识（instance identifier）机制，`images`、`buttons`、`labels` 以及 `splash-text` 都拥有唯一标识。

### 自定义元素标识

每个元素默认使用 JSON 中的键名作为标识，例如 `"footer_forge"`。也可以通过字段自定义：

```json
"labels": {
    "footer_forge": {
        "identifier": "footer.forge",
        "text" : "lang:dwm.fm.footer.forge",
        "posX" : 4,
        "posY" : -18,
        "color" : -1,
        "alignment" : "bottom_left"
    }
}
```

- `identifier`：元素唯一标识；也兼容 `instance_identifier` 和 `id`。未填写时使用 JSON 键名。
- 同一界面内标识应保持唯一，重复时后加载的元素会覆盖先加载的。
- 元素标识可用于下面介绍的相对定位和 `#element_...:#` 占位符。

### 相对定位（anchorElement）

通过 `anchorElement` 可以把元素的位置锚定到另一个元素：

```json
"footer_pack": {
    "text" : "lang:dwm.fm.footer.pack",
    "posX" : 0,
    "posY" : 10,
    "color" : -1,
    "alignment" : "bottom_left",
    "anchorElement" : "footer_forge"
}
```

- 填写目标元素的标识（也兼容 `anchor_point_element`）。
- 设置后忽略自身的 `alignment`，位置按 `目标元素左上角坐标 + 自身 posX/posY` 计算。
- 支持链式锚定；检测到循环锚定时会自动回退到自身 `alignment` 定位。

### 元素与版本占位符

文本中（包括 `lang:` 翻译后的文本）支持以下占位符：

| 占位符 | 说明 |
| --- | --- |
| `#forgeversion#` | Forge 版本 |
| `#fmlversion#` | FML 版本 |
| `#mcversion#` | Minecraft 版本 |
| `#mcpversion#` | MCP 版本 |
| `#modloadername#` | 模组加载器名称（Forge） |
| `#modversion:<modid>#` | 指定 modid 的模组版本 |
| `#packversion#` | 整合包版本，来自 `other.packVersion`（未设置时输出 `unknown`） |
| `#modsloaded#` / `#modsactive#` | 已加载 / 已激活模组数 |
| `#date#` / `#time#` | 日期与时间 |
| `#username#` | 玩家名 |
| `#element_pos_x:<标识>#` | 元素最终 X 坐标 |
| `#element_pos_y:<标识>#` | 元素最终 Y 坐标 |
| `#element_width:<标识>#` | 元素宽度 |
| `#element_height:<标识>#` | 元素高度 |
| `#serverstatus:<ip:port>#` | 指定服务器的在线状态；在线时附带玩家数量，例如 `在线 3/20`，每 30 秒自动刷新 |

`#serverstatus:` 会异步 ping 服务器，不会阻塞界面渲染；服务器离线时显示本地化的离线文本。对应的语言键为 `dwm.fm.tfch.server_status.pinging`、`.online`、`.offline`。

`other.packVersion` 示例：

```json
"other": {
    "packVersion": "1.2.3"
}
```

配合语言文件即可实现左下角信息：

```properties
dwm.fm.footer.forge=Forge #forgeversion# | MC #mcversion#
dwm.fm.footer.pack=整合包版本 #packversion#
```

## 15. 自定义文字显示元素（labels）详细说明

`labels` 就是 Custom Main Menu 的自定义文字显示元素，可用于在菜单任意位置显示固定文字、本地化文字或动态版本信息。每个文字元素同样支持元素标识、相对锚定、淡入动画与占位符。

### 字段说明

| 字段 | 必填 | 说明 |
| --- | --- | --- |
| `text` | 是 | 显示文本。支持 `lang:key` 本地化、`#...#` 占位符，以及在 JSON 中写 `\n` 实现多行 |
| `hoverText` | 否 | 鼠标悬停时替换显示的文本，也支持 `lang:` 与占位符 |
| `identifier` | 否 | 元素唯一标识；也兼容 `instance_identifier`、`id`；不写时使用 JSON 键名 |
| `anchorElement` | 否 | 锚定到另一个元素的标识；也兼容 `anchor_point_element`。设置后忽略自身 `alignment` |
| `posX` / `posY` | 是 | 相对 `alignment` 的偏移；使用 `anchorElement` 时相对目标元素左上角 |
| `alignment` | 否 | 屏幕对齐锚点，默认 `top_left`，常用 `bottom_left`、`center` 等 |
| `anchor` | 否 | 文本自身对齐方式：`start`（默认）、`middle`、`end` |
| `color` / `hoverColor` | 否 | 普通 / 悬停颜色，使用 ARGB 整数，例如 `-1` 为白色 |
| `fontSize` | 否 | 字体缩放倍率，默认 `1` |
| `fadeInDelay` / `fadeInDuration` | 否 | 入场淡入延迟与时长（秒） |
| `hoverSound` / `pressSound` | 否 | 悬停 / 点击音效资源路径 |
| `action` | 否 | 点击时执行的动作，例如 `openGui`、`openLink` |

说明：

- 文字元素默认带阴影绘制。
- 文字元素本身不支持 `tooltip` 字段；需要悬浮提示时使用 `hoverText`。
- 需要本地化时，在 `text` 中写 `lang:语言键`；直接写普通字符串会按字面显示。
- `\n` 只在 JSON 字符串中生效，例如 `"text": "第一行\n第二行"`。

### 完整示例：左下角显示 Forge 与整合包版本

主菜单配置 `config/CustomMainMenu/mainmenu.json`：

```json
{
    "labels": {
        "footer_forge": {
            "identifier": "footer.forge",
            "text": "lang:dwm.fm.footer.forge",
            "posX": 4,
            "posY": -20,
            "color": -1,
            "alignment": "bottom_left",
            "fadeInDelay": 0.2,
            "fadeInDuration": 0.8
        },
        "footer_pack": {
            "identifier": "footer.pack",
            "text": "lang:dwm.fm.footer.pack",
            "posX": 0,
            "posY": 10,
            "color": -1,
            "alignment": "bottom_left",
            "anchorElement": "footer.forge"
        }
    },
    "other": {
        "packVersion": "1.2.3"
    }
}
```

资源包语言文件 `assets/<命名空间>/lang/zh_cn.lang`：

```properties
dwm.fm.footer.forge=Forge #forgeversion# | MC #mcversion#
dwm.fm.footer.pack=整合包版本 #packversion#
```

英文语言文件 `assets/<命名空间>/lang/en_us.lang`：

```properties
dwm.fm.footer.forge=Forge #forgeversion# | MC #mcversion#
dwm.fm.footer.pack=Modpack Version #packversion#
```

说明：

- `footer_forge` 使用 `bottom_left` 定位在左下角，`posY` 为 `-20` 表示距离底边 20 像素。
- `footer_pack` 通过 `anchorElement: "footer.forge"` 锚定到上一行，最终位置为 `footer.forge` 的坐标加上自身的 `posX` / `posY`。
- 修改 `other.packVersion` 即可统一更新整合包版本号，不需要改动语言文件。
- 语言文件中的 `#forgeversion#`、`#mcversion#`、`#packversion#` 会在渲染时实时替换。

### 引用自定义文字元素

其他按钮、图片、文字都可以通过标识锚定到自定义文字元素，或者显示它的几何信息：

```json
"labels": {
    "footer_forge": {
        "identifier": "footer.forge",
        "text": "lang:dwm.fm.footer.forge",
        "posX": 4,
        "posY": -20,
        "color": -1,
        "alignment": "bottom_left"
    },
    "footer_debug": {
        "text": "x=#element_pos_x:footer.forge# y=#element_pos_y:footer.forge# w=#element_width:footer.forge#",
        "posX": 4,
        "posY": -32,
        "color": -1,
        "alignment": "bottom_left"
    }
}
```

其中 `#element_pos_x:footer.forge#`、`#element_pos_y:footer.forge#`、`#element_width:footer.forge#`、`#element_height:footer.forge#` 会取到 `footer.forge` 的最终布局结果（包含锚定后的位置）。

## 16. 动作（action）完整参考

`action` 字段可用于 `buttons` 和 `labels`，在按钮被点击或文字被点击时执行。通用结构：

```json
"action": {
    "type": "openGui",
    "gui": "singleplayer"
}
```

`type` 为动作类型，其余字段随类型变化。未知的 `type` 会被忽略，点击不会产生任何效果。

### 动作类型一览

| `type` | 必填字段 | 可选字段 | 作用 |
| --- | --- | --- | --- |
| `openLink` | `link` | — | 打开外部链接 |
| `openGui` | `gui` | — | 打开指定原版、模组或自定义界面 |
| `connectToServer` | `ip` | `serverName` | 直接连接多人服务器 |
| `loadWorld` | `dirName`、`saveName` | — | 直接加载本地存档 |
| `openFolder` | `folderName` | — | 打开游戏目录内的文件夹 |
| `openModConfig` | `modid` | — | 打开指定模组的配置界面 |
| `refresh` | — | — | 重新加载菜单配置并刷新主菜单 |
| `quit` | — | — | 退出游戏 |

注意：`openLink` 在源码中使用区分大小写的匹配，必须写成 `openLink`；其他类型不区分大小写，但建议统一使用本文写法。

### `openLink`：打开链接

```json
"action": {
    "type": "openLink",
    "link": "https://github.com/CanoeStudioOfficial/dev_modpack"
}
```

- 点击后会先显示确认界面，确认后调用系统浏览器打开链接。
- `link` 支持占位符替换，例如 `https://example.com/user/#username#`。
- 支持 `http://`、`https://` 等系统可处理的链接。

### `openGui`：打开界面

```json
"action": {
    "type": "openGui",
    "gui": "singleplayer"
}
```

`gui` 支持的内置值：

| `gui` 值 | 打开的界面 |
| --- | --- |
| `custom.<名称>` | `config/CustomMainMenu/<名称>.json` 定义的菜单，例如 `custom.info`、`custom.credits` |
| `singleplayer` | 单人游戏存档列表（`GuiWorldSelection`） |
| `singleplayer.createworld` | 创建新世界界面（`GuiCreateWorld`） |
| `multiplayer` | 多人游戏服务器列表（`GuiMultiplayer`） |
| `mods` | Forge 模组列表（`GuiModList`） |
| `options` | 游戏设置界面（`GuiOptions`） |
| `languages` | 语言选择界面（`GuiLanguage`） |
| `options.ressourcepacks` | 资源包选择界面（注意源码拼写为 `ressourcepacks`，双 `s`） |
| `options.snooper` | Snooper 设置界面 |
| `options.sounds` | 声音设置界面 |
| `options.skinsettings` | 皮肤自定义界面 |
| `options.video` | 视频设置界面 |
| `options.controls` | 按键控制设置界面 |
| `options.multiplayer` | 聊天设置界面（`ScreenChatOptions`） |
| `mainmenu` | 原版主菜单；客户端会再次被 CustomMainMenu 接管为自定义主菜单 |
| `realms` | Realms 界面（需要 Realms 可用） |
| `credits` | 原版制作人员名单界面（`GuiWinGame`） |
| `accessibility` | RetroFutureCore 的辅助功能引导界面（`AccessibilityOnboarding$Screen`）；未安装该模组时回退到游戏设置界面 |

未列出的 `gui` 值不会执行任何操作。

### `connectToServer`：连接服务器

```json
"action": {
    "type": "connectToServer",
    "ip": "185.150.190.29:25505",
    "serverName": "HardRock Server"
}
```

- `ip`：服务器地址，可包含端口，例如 `play.example.com:25565`。
- `serverName`：服务器在服务器列表中显示的名称；省略时默认为 `Minecraft Server`。
- 点击后会直接尝试连接该服务器。

### `loadWorld`：加载存档

```json
"action": {
    "type": "loadWorld",
    "dirName": "MyWorld",
    "saveName": "My World"
}
```

- `dirName`：`saves` 目录下的存档文件夹名称。
- `saveName`：加载时使用的世界显示名称。
- 会读取存档中的 `level.dat`，读取失败时会尝试 `level.dat_old`。
- 若存档包含旧版 Forge 数据，会先显示旧存档确认界面；否则直接启动整合服务器。

### `openFolder`：打开文件夹

```json
"action": {
    "type": "openFolder",
    "folderName": "screenshots"
}
```

- `folderName`：相对于游戏目录（`.minecraft`）的文件夹路径，例如 `screenshots`、`logs`、`config`。
- 出于安全限制，路径必须位于游戏目录内部，且目标必须是存在的文件夹。
- 使用系统默认文件管理器打开；若系统不支持则不会执行操作。

### `openModConfig`：打开模组配置

```json
"action": {
    "type": "openModConfig",
    "modid": "forge"
}
```

- `modid`：目标模组的 modid。
- 通过 Forge 的 `IModGuiFactory` 打开该模组的配置界面；如果模组没有提供配置界面，则不会执行任何操作。

### `refresh`：重新加载菜单

```json
"action": {
    "type": "refresh"
}
```

- 重新加载 CustomMainMenu 的菜单配置。
- 按住左 `Shift` 点击时，还会同时刷新 Minecraft 资源包/资源管理器。
- 重载完成后会重新打开主菜单。

### `quit`：退出游戏

```json
"action": {
    "type": "quit"
}
```

点击后直接关闭 Minecraft 客户端。

### 16.1 原版按钮包装（`wrappedButton`）

`wrappedButton` 不是 `action` 类型，而是按钮字段，用于替换主菜单上由其他模组添加的原版按钮（例如 OpenEye 的按钮 ID `666`、VersionChecker 的按钮 ID `404`）：

```json
"buttons": {
    "open_eye": {
        "text": "OpenEye",
        "posX": 0,
        "posY": -40,
        "width": 60,
        "height": 20,
        "alignment": "bottom_center",
        "wrappedButton": 666
    }
}
```

工作方式：

- 只在 `mainmenu.json` 中生效。CMM 会先让原版主菜单创建按钮，然后移除非 CMM 按钮，并把同 ID 的按钮交给 `wrappedButton` 配置接管。
- 被替换后的按钮使用 CMM 的贴图、位置、淡入和文字样式；点击时会把 `ActionPerformedEvent.Pre` / `ActionPerformedEvent.Post` 转发给原按钮的点击逻辑，并播放原按钮点击音效。
- 如果原 ID 对应的按钮不存在，该自定义按钮会保持隐藏，不会报错。
- 日志中会出现 `Found unsupported button, use a wrapped button to config this. (<ID>)`，其中的 `<ID>` 就是需要填写到 `wrappedButton` 的数字。
- 单机、多人、设置、退出等原版主菜单按钮建议直接用 `action` 创建自定义按钮，不依赖 `wrappedButton`。
- `wrappedButton` 按钮不会走自身的 `action` 字段，需要点击行为时由被包装的原按钮处理。

## 17. 完整配置字段速查

以下字段按配置类别汇总，便于快速查阅。

### 17.1 顶层结构

| 顶层键 | 类型 | 说明 |
| --- | --- | --- |
| `buttons` | 对象 | 按钮元素集合，键名为元素默认标识 |
| `labels` | 对象 | 文字元素集合，键名为元素默认标识 |
| `images` | 对象 | 图片元素集合，键名为元素默认标识 |
| `other` | 对象 | 背景、全景、窗口、布局、splash 等全局配置 |
| `alignments` | 对象 | 自定义对齐锚点，包含 `factorWidth`、`factorHeight`（0~1） |

内置对齐锚点：`top_left`、`top_center`、`top_right`、`left_center`、`center`、`right_center`、`bottom_left`、`bottom_center`、`bottom_right`、`button`。

### 17.2 `buttons` 按钮字段

| 字段 | 默认值 | 说明 |
| --- | --- | --- |
| `text` | 必填 | 按钮文本，支持文本来源语法（见 17.7） |
| `posX` / `posY` | 必填 | 相对对齐锚点的坐标 |
| `width` / `height` | 必填 | 按钮尺寸 |
| `alignment` | `button` | 对齐锚点 |
| `texture` | 无 | 按钮贴图；无 `hoverTexture` / `disabledTexture` 时按原版按钮样式从图集中截取状态帧 |
| `hoverTexture` | 无 | 悬停贴图；设置后完整绘制该贴图 |
| `disabledTexture` | 无 | 禁用状态贴图 |
| `imageWidth` / `imageHeight` | 等于 `width` / `height` | 图集模式下单帧图片尺寸 |
| `normalTextColor` | `14737632` | 普通文本颜色（RGB/ARGB） |
| `hoverTextColor` | `16777120` | 悬停文本颜色 |
| `shadow` | `true` | 是否绘制文字阴影 |
| `textOffsetX` / `textOffsetY` | `0` | 文本位置偏移 |
| `hoverText` | 等于 `text` | 悬停时显示的文本 |
| `tooltip` | 无 | 悬浮提示文本，支持多行 |
| `action` | 无 | 点击动作，见第 16 节 |
| `pressSound` | 原版按钮音效 | 点击音效的资源路径 |
| `hoverSound` | 无 | 悬停音效的资源路径 |
| `fadeInDelay` / `fadeInDuration` | `0` | 入场淡入延迟与时长，单位为秒；淡入完成前不可点击 |
| `scrollSpeed` | `0` | 垂直滚动速度（GUI 像素/秒），正值向上滚动，可用于滚动名单等 |
| `identifier` | JSON 键名 | 元素唯一标识，兼容 `instance_identifier`、`id` |
| `anchorElement` | 无 | 锚定到其他元素标识，兼容 `anchor_point_element` |
| `wrappedButton` | 无 | 包装并替换主菜单上的其他模组/原版按钮 ID，见 16.1 节 |

补充说明：

- 默认对齐 `button` 表示水平居中、垂直位于 25% 高度处（`factorWidth = 0.5`、`factorHeight = 0.25`）。
- 按钮键名恰好为 `language` 且没有配置 `texture` 时，会按原版语言按钮样式绘制，不绘制自定义文字；建议正常配置 `texture` 和 `action`。
- 按钮文字宽度超过按钮宽度时会自动等比缩小以适应按钮（最小缩放约 0.25 倍），不会溢出按钮边缘；未超出时保持原字号。

### 17.3 `labels` 文字字段

| 字段 | 默认值 | 说明 |
| --- | --- | --- |
| `text` | 必填 | 显示文本，支持文本来源语法 |
| `posX` / `posY` | 必填 | 相对对齐锚点的坐标 |
| `alignment` | `top_left` | 对齐锚点 |
| `anchor` | `start` | 文本自身对齐方式：`start`、`middle`、`end` |
| `color` | `-1`（白色） | 普通文本颜色 |
| `hoverColor` | 与 `color` 相同 | 悬停文本颜色 |
| `hoverText` | 等于 `text` | 悬停时显示的文本 |
| `fontSize` | `1` | 字体缩放倍率 |
| `action` | 无 | 点击动作，见第 16 节 |
| `pressSound` | 无 | 点击音效 |
| `hoverSound` | 无 | 悬停音效 |
| `fadeInDelay` / `fadeInDuration` | `0` | 入场淡入延迟与时长，单位为秒 |
| `scrollSpeed` | `0` | 垂直滚动速度（GUI 像素/秒），正值向上滚动；可配合 `alignment: top_center`、`anchor: middle` 制作居中滚动致谢名单 |
| `identifier` | JSON 键名 | 元素唯一标识 |
| `anchorElement` | 无 | 锚定到其他元素标识 |

文字元素没有 `tooltip` 字段，可用 `hoverText` 代替；文字默认带阴影绘制。

特殊键名：

- 当文字元素的 JSON 键名恰好为 `fml` 时，`text` 会自动替换为 Forge/FML 的品牌信息列表（`Forge`、`FML`、`Minecraft` 版本等，多行文本），配置里的 `text` 会被覆盖，适合左下角版本信息显示。注意键名必须精确为 `fml`，不能改成其他名字。

### 17.4 `images` 图片字段

| 字段 | 默认值 | 说明 |
| --- | --- | --- |
| `image` | 与 `slideshow` 二选一 | 静态图片贴图 |
| `slideshow` | 与 `image` 二选一 | 图片轮播对象，包含 `images`、`displayDuration`、`fadeDuration`、`shuffle` |
| `hoverImage` | 无 | 鼠标悬停时显示的图片 |
| `posX` / `posY` | 必填 | 相对对齐锚点的坐标 |
| `width` / `height` | 必填 | 图片显示尺寸 |
| `alignment` | `top_left` | 对齐锚点 |
| `fadeInDelay` / `fadeInDuration` | `0` | 入场淡入延迟与时长，单位为秒 |
| `scrollSpeed` | `0` | 垂直滚动速度（GUI 像素/秒），正值向上滚动 |
| `identifier` | JSON 键名 | 元素唯一标识 |
| `anchorElement` | 无 | 锚定到其他元素标识 |

### 17.5 `other` 全局字段

| 字段 | 说明 |
| --- | --- |
| `background` | 背景对象或字符串 `"options"`；对象包含 `image`、`mode`、`slideshow` |
| `panorama` | 全景对象：`images`（`%c` 模板）、`blur`、`gradient`、`animate`、`animationSpeed`、`position`、`synced` |
| `splash-text` | 闪烁标语：`posX`、`posY`、`color`、`alignment`、`texts`、`synced`、旧版 `file` |
| `window` | 窗口设置：`title`、`icon16`、`icon32`、`icon48`、`icon64`、`icon128` |
| `guiLayout` | 固定布局画布：`width`、`height`、`mode`（`contain` 默认 / `cover` / `stretch`） |
| `forceGuiScale` | 强制 GUI 缩放倍率；设置 `guiLayout` 时以固定布局为准 |
| `packVersion` | 整合包版本字符串，供 `#packversion#` 占位符使用 |

`background.mode` 支持 `fill`（默认）、`stretch`、`center`、`tile`，不区分大小写。
`background.slideshow` 支持 `images`、`displayDuration`（默认 60 Tick）、`fadeDuration`（默认 20 Tick）、`shuffle`、`synced`。

### 17.6 `alignments` 自定义对齐

```json
"alignments": {
    "my_anchor": {
        "factorWidth": 0.5,
        "factorHeight": 0.25
    }
}
```

`factorWidth`：0 左、0.5 中、1 右；`factorHeight`：0 上、0.5 中、1 下。最终位置为 `屏幕宽 * factorWidth + posX` 与 `屏幕高 * factorHeight + posY`。

### 17.7 文本来源语法

任意文本字段（`text`、`hoverText`、`tooltip` 等）都可以使用：

| 写法 | 说明 |
| --- | --- |
| `"普通文字"` | 普通文本；按钮和 tooltip 中还会按原版方式尝试作为语言键翻译，标签中直接按字面显示 |
| `"lang:key"` / `"i18n:key"` | 使用当前语言文件中的翻译键 |
| `"web:https://..."` | 从 URL 获取文本，默认不自动刷新 |
| `"file:path"` | 从资源包中的文本文件读取 |
| `["a", "b", "c"]` | 加载时从数组中随机选择一项 |
| `{"type":"localization","key":"..."}` | 本地化文本对象形式，`type` 也可写 `lang` |
| `{"type":"web","url":"...","refreshInterval":200}` | 远程文本，可选 `refreshInterval`（单位 Tick） |
| `{"type":"file","location":"..."}` | 资源包文本文件对象形式 |

- `.lang` 文件中可以用字面量 `\n` 表示换行，例如 `tooltip=第一行\n第二行`。
- 文本渲染时会执行第 14 节列出的 `#...#` 占位符替换。
- 文本支持 Minecraft 的 `§` 颜色/格式代码（如 `§c` 红色、`§l` 粗体、`§r` 重置）；不支持 `&` 写法，`&c` 等会原样显示。
- `web:` 文本在后台线程异步加载，加载完成前显示空字符串，多行内容用换行连接；`refreshInterval` 仅在大于等于 60 Tick 时生效，且不会同时启动多个下载线程。
- `file:` 文本首次读取后会缓存内容；资源不存在时返回空字符串。
- 数组随机选择不仅适用于文本字段，也适用于其他通过字符串读取的字段，例如 `texture`、`hoverTexture`、`disabledTexture`、`pressSound`、`hoverSound`、`window.title`、`window.icon*`、`panorama.images` 等。

### 17.8 贴图来源语法

| 写法 | 说明 |
| --- | --- |
| `"namespace:textures/..."` | Minecraft 资源包贴图，例如 `sofmenu:textures/menu/logo.png` |
| `"lang:namespace:textures/...#lang#..."` | 按当前游戏语言选择贴图，`#lang#` 会替换为 `zh_cn`、`en_us` 等语言代码 |
| `"web:https://..."` | 从 URL 异步加载图片 |
| `"....apng"` | 以 APNG 动画贴图加载（路径以 `.apng` 结尾时自动识别） |

语言贴图示例：

```json
"logo": {
    "image": "lang:sofmenu:textures/menu/cmm/tfch/logo_#lang#.png",
    "posX": -152,
    "posY": -120,
    "width": 304,
    "height": 112,
    "alignment": "center"
}
```

对应资源文件：

- `assets/sofmenu/textures/menu/cmm/tfch/logo_zh_cn.png`
- `assets/sofmenu/textures/menu/cmm/tfch/logo_en_us.png`

解析规则：

1. 优先使用当前游戏语言代码对应的路径，例如简体中文是 `zh_cn`、英文是 `en_us`。
2. 如果当前语言对应的资源不存在，则自动回退到 `en_us` 路径。
3. 若 `en_us` 路径也不存在，则按普通缺失贴图处理。
4. 语言切换后无需重载配置，菜单渲染时会自动重新选择对应语言贴图。
5. 支持所有贴图字段：`image`、`hoverImage`、`texture`、`hoverTexture`、`disabledTexture`、`background`、幻灯片、全景等；路径必须是资源包贴图，不支持 `web:` 地址。

贴图路径应包含完整的 `textures/...` 部分，不写 `.png` 扩展名也可由原版资源系统解析；建议保持完整路径以减少歧义。

## 18. 闪烁标语（`other.splash-text`）

`other.splash-text` 用于在主菜单添加类似原版的随机闪烁标语（黄色倾斜文字）。

```json
{
    "other": {
        "splash-text": {
            "posX": 0,
            "posY": 20,
            "color": -256,
            "alignment": "top_center",
            "texts": "Hello!\nWelcome to My Pack!\nHave fun!",
            "synced": false
        }
    }
}
```

| 字段 | 默认值 | 说明 |
| --- | --- | --- |
| `posX` / `posY` | 必填 | 相对对齐锚点的坐标 |
| `alignment` | `top_center` | 对齐锚点 |
| `color` | `-256`（黄色） | 标语颜色 |
| `texts` | `texts/splashes.txt` | 候选标语文本，支持第 17.7 节的文本来源语法；按 `\n` 拆分成多行，每次打开界面随机选一行 |
| `synced` | `false` | 设为 `true` 时使用主菜单当前选中的标语，适用于其他自定义界面；主菜单本身应保持 `false` |
| `file` | 无 | 旧版兼容字段，直接指定资源包内的标语文本文件路径，例如 `mypack:texts/splashes.txt` |
| `identifier` | `splash-text` | 元素唯一标识，支持与其他元素相同的标识机制 |
| `anchorElement` | 无 | 锚定到其他元素标识 |
| `scrollSpeed` | `0` | 垂直滚动速度（GUI 像素/秒），正值向上滚动 |

说明：

- 标语绘制时会固定倾斜 `-20°`，并带有轻微的呼吸缩放动画；文字过长时会自动缩小以适应屏幕宽度。
- 绘制顺序在 `images` 之后、`labels` 和 `buttons` 之前。
- 如果配置了 `splash-text`，以下日期会临时覆盖为原版特殊标语：11 月 9 日、6 月 1 日、12 月 24 日、1 月 1 日、10 月 31 日。
- 没有配置 `splash-text` 时不会显示任何闪烁标语。

## 19. 热重载、错误处理与行为细节

### 热重载

- 在主菜单按 `Ctrl + R`（左 Ctrl）会重新加载 `config/CustomMainMenu/` 下的所有 `.json` 文件，并重新打开主菜单。
- 按住左 `Shift` 时（`Ctrl + Shift + R`）还会同时刷新 Minecraft 资源包和资源管理器。
- 热重载失败时会保留旧配置，不会让菜单进入半加载状态；主菜单会显示 5 秒红色提示 `Error loading config file, see console for more information`，详细错误输出在日志中。
- 首次启动时如果配置文件本身无法解析，会中断启动并在日志中抛出异常；修改配置后建议先在游戏内用 `Ctrl + R` 验证。
- 热重载成功后会清空贴图缓存；旧配置使用的网络图片/APNG 显存纹理会排队到后续客户端 Tick 中释放。

### 资源加载与容错

- 所有配置 JSON 必须使用 UTF-8 编码（不支持 ANSI/GBK）。
- `mainmenu.json` 会在其他 `.json` 之前优先加载，其他界面的 `synced` 标语、`synced` 轮播等功能依赖主菜单配置。
- 贴图加载失败时会使用透明占位贴图，并记录为失败状态，避免每次渲染都重复尝试加载。
- `web:` 网络贴图在后台异步加载，不会阻塞菜单界面；加载完成前不会显示。
- 菜单中的 `guiLayout` 固定布局下，`other.background` 背景和轮播会铺满整个窗口，不受 480×270 画布黑边影响。

### 音效

- `pressSound`、`hoverSound` 使用 Minecraft 音效事件 ID，格式为 `命名空间:路径`，例如 `minecraft:ui.button.click` 或资源包 `sounds.json` 中定义的 `mypack:menu.click`。
- `pressSound` 省略时，按钮使用原版按钮点击音效。
- `hoverSound` 在鼠标进入按钮或文字区域时播放，音量与音调固定为 `1.0`。
- 按钮淡入完成前不会触发悬停和点击音效。

### 点击、悬停与提示

- `labels` 配置 `action` 后同样可以点击，并支持 `pressSound`、`hoverSound`。
- `hoverText`、`hoverColor`、`hoverImage` 只在鼠标位于元素区域内时生效；按钮在淡入完成前不会进入悬停状态。
- 按钮 `tooltip` 只在悬停时显示，支持 `\n` 多行文本。

## 20. 滚动文字与致谢名单示例

所有元素（`labels`、`buttons`、`images`、`splash-text`）都支持 `scrollSpeed` 字段，单位为 GUI 像素/秒，正值向上滚动。配合 `alignment: "top_center"`、`anchor: "middle"` 和固定画布裁剪，可以制作类似原版制作人员名单的滚动致谢界面：

```json
"labels": {
    "title": {
        "text" : "lang:example.credits.title",
        "posX" : 0,
        "posY" : 282,
        "color" : -16777216,
        "fontSize" : 1.4,
        "alignment" : "top_center",
        "anchor" : "middle",
        "fadeInDuration" : 0.8,
        "scrollSpeed" : 20.0
    },
    "line_1": {
        "text" : "lang:example.credits.line1",
        "posX" : 0,
        "posY" : 314,
        "color" : -16777216,
        "fontSize" : 0.82,
        "alignment" : "top_center",
        "anchor" : "middle",
        "fadeInDuration" : 0.8,
        "scrollSpeed" : 20.0
    }
}
```

说明：

- `posY` 设为 `282` 等大于画布高度 `270` 的值，文字会从画布下方进入，再按 `scrollSpeed` 向上移动。
- 同一组滚动标签使用相同的 `scrollSpeed`，行距保持不变；标题和正文可用不同 `fontSize`、`color`。
- 固定布局 `guiLayout` 会裁剪画布外的内容，滚动文字不会溢出到画布外的黑边区域。
- 返回按钮不设置 `scrollSpeed`，即可固定在原位不随文字滚动。
- 被锚定的元素会跟随目标元素一起滚动；如果自身也设置 `scrollSpeed`，会在跟随的基础上叠加自身滚动。
- 每次重新打开该界面时，滚动位置会从 0 重新开始。
