# Menu Background Guide (English)

This guide is for modpack developers. It explains how to create static backgrounds, slideshow backgrounds, panorama backgrounds, and foreground overlays for the main menu with Custom Main Menu.

## 1. Config File Location

- Config file: `config/CustomMainMenu/mainmenu.json`
- Encoding: UTF-8 (ANSI/GBK is not supported and will fail to load)
- On first launch, if `mainmenu.json` does not exist, it is generated from the bundled template `assets/custommainmenu/mainmenu_default.json`.
- Other custom screens use other `.json` files in the same directory; the file name is the screen name (for example `singleplayer.json`).
- Hot reload: press `Ctrl + R` in the main menu to reload configs; press `Ctrl + Shift + R` to reload configs and resource pack textures together.

## 2. Where to Put Textures

Menu textures follow Minecraft resource pack rules and use the `<namespace>:<path>` format.

For example, if the config contains:

```json
"image": "mypack:textures/gui/menu_bg.png"
```

the file must be placed at:

```text
resourcepacks/MyMenuPack/assets/mypack/textures/gui/menu_bg.png
```

Example resource pack structure:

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

Example `pack.mcmeta` (Minecraft 1.12.2):

```json
{
  "pack": {
    "pack_format": 3,
    "description": "My Menu Pack"
  }
}
```

Place the pack in `resourcepacks/` and enable it in the in-game resource pack screen. Notes:

- Keep namespaces and paths lowercase letters, digits, and underscores.
- Use `minecraft:textures/...` for vanilla textures and `custommainmenu:textures/...` for textures bundled with the mod.
- PNG is recommended for backgrounds; alpha transparency is supported.
- Image strings can also use `web:<URL>` to load from the network. Paths ending in `.apng` are loaded as animated APNG textures.

## 3. Static Background (`other.background`)

Menu backgrounds are configured under `other.background`. Minimal full-screen background:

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

Supported `mode` values (case-insensitive):

| mode | Description |
| --- | --- |
| `fill` (default) | Scales proportionally to cover the whole screen; overflow is clipped |
| `stretch` | Stretches to the whole screen without preserving aspect ratio |
| `center` | Displays at the texture's native pixel size, centered, without scaling |
| `tile` | Tiles the texture at its native pixel size across the whole screen |

To restore the vanilla options-screen dirt background:

```json
{
  "other": {
    "background": "options"
  }
}
```

## 4. Slideshow Background

`other.background` supports a slideshow with fade transitions:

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

Details:

- `image`: still required; used as the initial background texture before the slideshow takes over.
- `images`: list of textures used by the slideshow.
- `displayDuration`: time each image stays visible in game ticks (20 ticks = 1 second); default `60`.
- `fadeDuration`: fade transition time in game ticks; default `20`.
- `shuffle`: randomize playback order; default `false`.
- `synced`: when `true`, other custom screens reuse the main menu's slideshow. Only meaningful on non-main-menu screens.

## 5. Panorama Background (`other.panorama`)

A panorama background consists of 6 cubemap faces. It is drawn beneath the background image and can be used alone or together with a background image:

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

Details:

- `images`: path pattern for the 6 faces; `%c` is replaced with `0` through `5`.
- `blur`: enable or disable the blur effect.
- `gradient`: toggle the gradient shading overlay.
- `animate`: rotate automatically; default `true`.
- `animationSpeed`: rotation speed; default `1`.
- `position`: fixed rotation position when `animate` is `false`.
- `synced`: when `true`, share rotation progress with other screens.

Draw order: the panorama is at the bottom. If `other.background` is also configured, the background image is drawn over the panorama. If neither is configured, the bottom layer is solid black.

## 6. Foreground Overlays (`images`)

Besides a full-screen background, you can add logos, frames, and other foreground images under `images`. They are drawn above the background and below buttons and labels:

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

- `alignment`: anchor point. Built-in values are `top_left`, `top_center`, `top_right`, `left_center`, `center`, `right_center`, `bottom_left`, `bottom_center`, `bottom_right`, and `button`.
- Position formula: `x = screenWidth * factorWidth + posX`, `y = screenHeight * factorHeight + posY`.
- Custom anchors can be defined in top-level `alignments`; `factorWidth` and `factorHeight` range from 0 to 1.
- `hoverImage`: optional; displayed while the mouse hovers over the image.
- An image can also use a `slideshow` object instead of `image`, with the same fields as background slideshows (`images`, `displayDuration`, `fadeDuration`, `shuffle`).

Overall draw order: panorama → `other.background` → `images` → `splash-text` → `labels` → `buttons`.

## 7. GUI Scale Variants

Config files can provide separate versions per GUI scale:

- `mainmenu_small.json`: GUI scale 1
- `mainmenu_normal.json`: GUI scale 2
- `mainmenu_large.json`: GUI scale 3
- `mainmenu_auto.json`: auto GUI scale

`mainmenu.json` without a suffix is the standard version. Add the corresponding files if a background needs different dimensions at different GUI scales.

## 8. Complete Example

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

For a single static background, remove `panorama` and `slideshow`, and keep only `image` and `mode` under `other.background`.

## 9. Window Title and Icon

Use `other.window` in the main menu config to customize the game window title and icons:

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

- `title`: optional window title.
- `icon16`, `icon32`, `icon48`, `icon64`, `icon128`: optional PNG window icons from 16×16 up to 128×128. Providing several sizes keeps the icon crisp on 2K/4K and high-DPI taskbars; texture paths follow the same rules as background images.

## 10. Entrance Fade-in Animations

Every element under `images`, `buttons`, and `labels` supports its own entrance fade-in animation. Values are in seconds:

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

- `fadeInDelay`: seconds to wait after the screen opens before fading in; default `0`.
- `fadeInDuration`: seconds to fade from fully transparent to fully opaque; when both fields are `0`, no animation plays and the element is shown immediately.
- Buttons cannot be clicked until their fade-in finishes, and hover effects also activate only after they are fully visible.
- Useful for fading in a logo, staggering buttons, or delaying decorative stickers on a book screen.

## 11. Forced GUI Scale and Fixed Layout Canvas

### Fixed GUI Scale Factor

Set `forceGuiScale` under `other` to make the screen ignore the player's "GUI Scale" video setting and always use a fixed GUI scale factor:

```json
{
  "other": {
    "forceGuiScale": 2
  }
}
```

- `forceGuiScale`: fixed GUI scale factor, usually `1`, `2`, or `3`; use `0` or omit the field to follow the player's GUI scale setting.
- Only applies to CMM screens that specify this field; if the main menu, `info.json`, and `credits.json` should share the same scale, set the same value in each JSON file.
- `2` is recommended; avoid large values on small windows, or UI elements may extend beyond the screen.

### Fixed Layout Canvas (Identical Proportions on All Screens)

`forceGuiScale` only fixes the scale factor; the logical width and height still change with the window resolution. To keep layout proportions identical across all resolutions and aspect ratios, configure `guiLayout`:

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

- `width` / `height`: logical design canvas size. All element coordinates are calculated against this fixed canvas, for example `480×270` (16:9).
- `mode`:
  - `contain` (default): preserves the canvas aspect ratio and shows it completely; screens with a different aspect ratio get black bars on the sides or top/bottom.
  - `stretch`: stretches the canvas to fill the window, distorting the aspect ratio on non-matching screens.
  - `cover`: preserves the aspect ratio and fills the window, cropping the overflow; elements near the screen edges may be clipped.
- `guiLayout` takes precedence over `forceGuiScale` when both are configured.
- Mouse hover, click, and tooltip coordinates are transformed automatically to match the canvas.

## 12. 2K / 4K Display Support

- Prefer `guiLayout` (for example `480×270` with `contain`); 2560×1440 and 3840×2160 16:9 displays then fill proportionally with identical layout proportions.
- Use 2560×1440 or 3840×2160 background images; 4K sharpness mainly depends on the source image resolution.
- Small UI textures (buttons, page slots, translucent panels, etc.) should be authored at 4–8× their design size so they do not look soft when magnified on 4K.
- CMM enables linear filtering (`GL_LINEAR`) for menu textures outside the `minecraft:` namespace to reduce aliasing and shimmering when scaled; vanilla pixel-art textures keep nearest-neighbor filtering.
- For window icons, provide `icon16`, `icon32`, `icon48`, `icon64`, and `icon128` so the OS can pick the right size for the current DPI.
- Texture instances for identical paths are reused through a soft-reference cache, reducing duplicate decoding and object overhead; web images and APNGs release their CPU-side temporary image buffers after upload, and the texture cache is cleared when the config reloads.
- Failed texture loads are negatively cached to avoid repeated retries; after a successful config reload, GPU textures owned by the old config (web images/APNGs) are explicitly released on the client main thread.

## 13. Text Localization (i18n)

Button text, button hover text, button tooltips, label text, and label hover text all support localization keys, so you do not have to hardcode Chinese or English strings in the JSON.

### Using the `lang:` prefix

Prefix any text field with `lang:` (or `i18n:`) and put the language key after it:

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

### Object form

The object form is also supported:

```json
"text": {
  "type": "localization",
  "key": "dwm.fm.credits"
}
```

`type` can also be `lang`.

### Language file location

Language files live in the resource pack and follow Minecraft 1.12.2 language file rules. They must be UTF-8:

```text
resourcepacks/MyMenuPack/assets/<namespace>/lang/zh_cn.lang
resourcepacks/MyMenuPack/assets/<namespace>/lang/en_us.lang
```

One key-value pair per line:

```text
dwm.fm.credits=Developer Credits
dwm.fm.copyright=Copyright Mojang AB. Do not distribute!
```

- Simplified Chinese uses `zh_cn.lang`, English uses `en_us.lang`; other languages load from their matching language code.
- `lang:` text resolves the translation for the current game language at draw time, so reloading the config or changing the language updates the displayed text.
- Labels and buttons both support `lang:`, including `text`, `hoverText`, and `tooltip`.
- For backward compatibility, plain strings without a prefix in buttons and tooltips are still treated as translation keys the vanilla way; plain strings in labels are displayed literally, so use the `lang:` prefix when localization is needed.

## 14. Element Identifiers and Relative Positioning

Following FancyMenu's element identifier (instance identifier) mechanism, `images`, `buttons`, `labels`, and `splash-text` all have a unique identifier.

### Custom Element Identifiers

Each element uses its JSON key as its identifier by default, for example `"footer_forge"`. You can also customize it:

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

- `identifier`: unique identifier of the element; `instance_identifier` and `id` are also accepted. If omitted, the JSON key is used.
- Identifiers should be unique within a screen; on duplicates, later elements override earlier ones.
- Identifiers are used for relative positioning and the `#element_...:#` placeholders below.

### Relative Positioning (`anchorElement`)

Use `anchorElement` to anchor an element's position to another element:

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

- Fill in the target element's identifier (`anchor_point_element` is also accepted).
- Once set, the element ignores its own `alignment`; its position is `target element's top-left + its own posX/posY`.
- Chained anchoring is supported; circular anchors automatically fall back to the element's own `alignment`.

### Element and Version Placeholders

Texts (including translated text from `lang:`) support these placeholders:

| Placeholder | Description |
| --- | --- |
| `#forgeversion#` | Forge version |
| `#fmlversion#` | FML version |
| `#mcversion#` | Minecraft version |
| `#modloadername#` | Mod loader name (`Forge`) |
| `#modversion:<modid>#` | Version of the specified mod ID |
| `#packversion#` | Modpack version from `other.packVersion` |
| `#modsloaded#` / `#modsactive#` | Loaded / active mod count |
| `#date#` / `#time#` | Date and time |
| `#username#` | Player name |
| `#element_pos_x:<identifier>#` | Final X coordinate of an element |
| `#element_pos_y:<identifier>#` | Final Y coordinate of an element |
| `#element_width:<identifier>#` | Element width |
| `#element_height:<identifier>#` | Element height |

`other.packVersion` example:

```json
"other": {
    "packVersion": "1.2.3"
}
```

Combined with language files, you can build bottom-left info displays:

```properties
dwm.fm.footer.forge=Forge #forgeversion# | MC #mcversion#
dwm.fm.footer.pack=Modpack Version #packversion#
```

## 15. Custom Text Display Elements (`labels`) in Detail

`labels` are Custom Main Menu's custom text display elements. They can show fixed text, localized text, or dynamic version info anywhere on the menu. Every text element supports element identifiers, relative anchoring, fade-in animation, and placeholders.

### Field Reference

| Field | Required | Description |
| --- | --- | --- |
| `text` | Yes | Text to display. Supports `lang:key` localization, `#...#` placeholders, and `\n` in JSON strings for multiple lines |
| `hoverText` | No | Text shown while hovering; also supports `lang:` and placeholders |
| `identifier` | No | Unique element identifier; `instance_identifier` and `id` are also accepted; defaults to the JSON key |
| `anchorElement` | No | Anchor to another element's identifier; `anchor_point_element` is also accepted. Ignores the element's own `alignment` when set |
| `posX` / `posY` | Yes | Offset relative to `alignment`; when using `anchorElement`, relative to the target element's top-left corner |
| `alignment` | No | Screen anchor, default `top_left`; commonly `bottom_left`, `center`, etc. |
| `anchor` | No | Text alignment itself: `start` (default), `middle`, or `end` |
| `color` / `hoverColor` | No | Normal / hover color as an ARGB integer, for example `-1` for white |
| `fontSize` | No | Font scale factor, default `1` |
| `fadeInDelay` / `fadeInDuration` | No | Entrance fade-in delay and duration in seconds |
| `hoverSound` / `pressSound` | No | Hover / click sound resource paths |
| `action` | No | Click action, such as `openGui` or `openLink` |

Notes:

- Text elements are drawn with a shadow by default.
- Text elements do not have a `tooltip` field; use `hoverText` for hover text.
- To localize text, use `lang:language_key` in `text`; plain strings are displayed literally.
- `\n` only works inside JSON strings, for example `"text": "Line 1\nLine 2"`.

### Complete Example: Forge and Modpack Version at Bottom-Left

Main menu config `config/CustomMainMenu/mainmenu.json`:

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

Resource pack language file `assets/<namespace>/lang/zh_cn.lang`:

```properties
dwm.fm.footer.forge=Forge #forgeversion# | MC #mcversion#
dwm.fm.footer.pack=整合包版本 #packversion#
```

English language file `assets/<namespace>/lang/en_us.lang`:

```properties
dwm.fm.footer.forge=Forge #forgeversion# | MC #mcversion#
dwm.fm.footer.pack=Modpack Version #packversion#
```

Notes:

- `footer_forge` is anchored to the bottom-left; `posY` of `-20` means 20 pixels above the bottom edge.
- `footer_pack` is anchored to the previous line via `anchorElement: "footer.forge"`; its final position is the coordinates of `footer.forge` plus its own `posX` / `posY`.
- Change `other.packVersion` to update the modpack version everywhere without editing language files.
- `#forgeversion#`, `#mcversion#`, and `#packversion#` in language files are replaced at render time.

### Referencing Custom Text Elements

Other buttons, images, and labels can anchor to custom text elements by identifier, or display their geometry:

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

`#element_pos_x:footer.forge#`, `#element_pos_y:footer.forge#`, `#element_width:footer.forge#`, and `#element_height:footer.forge#` resolve to the final layout result of `footer.forge` (including anchoring).
