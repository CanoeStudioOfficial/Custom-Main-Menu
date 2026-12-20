# Menu Background Guide (English)

This guide is for modpack developers. It explains how to create static backgrounds, slideshow backgrounds, panorama backgrounds, and foreground overlays for the main menu with Custom Main Menu.

## 1. Config File Location

- Config file: `config/CustomMainMenu/mainmenu.json`
- Encoding: UTF-8 (ANSI/GBK is not supported and will fail to load)
- On first launch, if `mainmenu.json` does not exist, it is generated from the bundled template `assets/custommainmenu/mainmenu_default.json`.
- Other custom screens use other `.json` files in the same directory; the file name is the screen name (for example `info.json`). Open them with a button `action` of type `openGui` and `gui` set to `custom.<name>` (for example `custom.info`, `custom.credits`). Note that `openGui` with `singleplayer` opens the vanilla world list, not `singleplayer.json`; use `custom.singleplayer` to open a custom file.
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

`mainmenu.json` without a suffix is the standard version. If the scale-specific file for the current GUI scale is missing, the standard `mainmenu.json` is used as a fallback. Add the corresponding files if a background needs different dimensions at different GUI scales.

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

- `title`: optional window title; used as a literal string, without `lang:` localization or placeholder replacement.
- `icon16`, `icon32`, `icon48`, `icon64`, `icon128`: optional PNG window icons from 16×16 up to 128×128. Providing several sizes keeps the icon crisp on 2K/4K and high-DPI taskbars. Icon paths must be resource pack `namespace:path` entries; `web:` URLs are not supported.
- If `title` or an icon path is written as a JSON array, one entry is chosen randomly at load time.
- Window icon loading failures do not affect the menu; a warning is written to the log.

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
  - `contain` (default): preserves the canvas aspect ratio and shows it completely; UI elements are scaled around the canvas center and nothing is drawn outside the canvas. Elements extending past the canvas are clipped, which is useful for scrolling text/credits. When `other.background` is configured, the background still fills the entire screen; without a background or panorama, areas outside the canvas appear black.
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
| `#mcpversion#` | MCP version |
| `#modloadername#` | Mod loader name (`Forge`) |
| `#modversion:<modid>#` | Version of the specified mod ID |
| `#packversion#` | Modpack version from `other.packVersion` (`unknown` if unset) |
| `#modsloaded#` / `#modsactive#` | Loaded / active mod count |
| `#date#` / `#time#` | Date and time |
| `#username#` | Player name |
| `#element_pos_x:<identifier>#` | Final X coordinate of an element |
| `#element_pos_y:<identifier>#` | Final Y coordinate of an element |
| `#element_width:<identifier>#` | Element width |
| `#element_height:<identifier>#` | Element height |
| `#serverstatus:<ip:port>#` | Online status of the given server; appends player count when online, e.g. `Online 3/20`; refreshes every 30 seconds |

`#serverstatus:` pings the server asynchronously without blocking rendering. Localized status texts use `dwm.fm.tfch.server_status.pinging`, `.online`, and `.offline`.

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

## 16. Actions (`action`) Complete Reference

The `action` field can be used on `buttons` and `labels`, and runs when the button or clickable label is clicked. General structure:

```json
"action": {
    "type": "openGui",
    "gui": "singleplayer"
}
```

`type` selects the action type; other fields depend on it. Unknown `type` values are ignored and clicking does nothing.

### Action Type Overview

| `type` | Required fields | Optional fields | Behavior |
| --- | --- | --- | --- |
| `openLink` | `link` | — | Open an external link |
| `openGui` | `gui` | — | Open a vanilla, modded, or custom screen |
| `connectToServer` | `ip` | `serverName` | Connect directly to a multiplayer server |
| `loadWorld` | `dirName`, `saveName` | — | Load a local world save |
| `openFolder` | `folderName` | — | Open a folder inside the game directory |
| `openModConfig` | `modid` | — | Open a mod's config screen |
| `refresh` | — | — | Reload the menu config and reopen the main menu |
| `quit` | — | — | Quit the game |

Note: `openLink` is matched case-sensitively in the source and must be written exactly as `openLink`; other types are case-insensitive, but using the spellings above is recommended.

### `openLink`: Open a Link

```json
"action": {
    "type": "openLink",
    "link": "https://github.com/CanoeStudioOfficial/dev_modpack"
}
```

- Shows a confirmation screen first, then opens the link in the system browser.
- `link` supports placeholder replacement, for example `https://example.com/user/#username#`.
- Supports links the system can handle, such as `http://` and `https://`.

### `openGui`: Open a Screen

```json
"action": {
    "type": "openGui",
    "gui": "singleplayer"
}
```

Supported `gui` values:

| `gui` value | Opened screen |
| --- | --- |
| `custom.<name>` | Menu defined by `config/CustomMainMenu/<name>.json`, for example `custom.info`, `custom.credits` |
| `singleplayer` | World selection (`GuiWorldSelection`) |
| `singleplayer.createworld` | Create New World (`GuiCreateWorld`) |
| `multiplayer` | Multiplayer server list (`GuiMultiplayer`) |
| `mods` | Forge mod list (`GuiModList`) |
| `options` | Game options (`GuiOptions`) |
| `languages` | Language selection (`GuiLanguage`) |
| `options.ressourcepacks` | Resource pack selection (note the source spelling `ressourcepacks` with double `s`) |
| `options.snooper` | Snooper settings |
| `options.sounds` | Sound settings |
| `options.skinsettings` | Skin customization |
| `options.video` | Video settings |
| `options.controls` | Controls |
| `options.multiplayer` | Chat settings (`ScreenChatOptions`) |
| `mainmenu` | Vanilla main menu; CustomMainMenu intercepts it again and shows the custom main menu |
| `realms` | Realms screen (when available) |
| `credits` | Vanilla credits (`GuiWinGame`) |
| `accessibility` | RetroFutureCore accessibility onboarding screen (`AccessibilityOnboarding$Screen`); falls back to game options if the mod is not installed |

Unlisted `gui` values do nothing.

### `connectToServer`: Connect to a Server

```json
"action": {
    "type": "connectToServer",
    "ip": "185.150.190.29:25505",
    "serverName": "HardRock Server"
}
```

- `ip`: server address, optionally including port, e.g. `play.example.com:25565`.
- `serverName`: name shown in the server list; defaults to `Minecraft Server` when omitted.
- Clicking directly attempts to connect to the server.

### `loadWorld`: Load a World

```json
"action": {
    "type": "loadWorld",
    "dirName": "MyWorld",
    "saveName": "My World"
}
```

- `dirName`: save folder name under `saves`.
- `saveName`: display name used when loading.
- Reads `level.dat`, falls back to `level.dat_old` if unreadable.
- Shows the old-save confirmation screen for legacy Forge data; otherwise starts the integrated server directly.

### `openFolder`: Open a Folder

```json
"action": {
    "type": "openFolder",
    "folderName": "screenshots"
}
```

- `folderName`: folder path relative to the game directory (`.minecraft`), e.g. `screenshots`, `logs`, `config`.
- For safety, the path must resolve inside the game directory and point to an existing folder.
- Opens with the system file manager; does nothing if unsupported.

### `openModConfig`: Open Mod Config

```json
"action": {
    "type": "openModConfig",
    "modid": "forge"
}
```

- `modid`: target mod ID.
- Uses Forge's `IModGuiFactory` to open the mod's config screen; does nothing if the mod provides no config GUI.

### `refresh`: Reload the Menu

```json
"action": {
    "type": "refresh"
}
```

- Reloads CustomMainMenu configurations.
- Holding Left `Shift` while clicking also refreshes Minecraft resources/resource packs.
- Reopens the main menu after reloading.

### `quit`: Quit the Game

```json
"action": {
    "type": "quit"
}
```

Closes the Minecraft client immediately.

### 16.1 Wrapping Vanilla/Mod Buttons (`wrappedButton`)

`wrappedButton` is a button field rather than an `action` type. It replaces a button added to the main menu by another mod (for example OpenEye button ID `666`, VersionChecker button ID `404`):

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

How it works:

- Only effective in `mainmenu.json`. CMM lets the vanilla main menu create its buttons first, then removes non-CMM buttons and hands the matching ID button to the `wrappedButton` configuration.
- The replaced button uses CMM texture, position, fade-in, and text styling. Clicking forwards Forge `ActionPerformedEvent.Pre` / `ActionPerformedEvent.Post` to the original button logic and plays the original button press sound.
- If no button with that ID exists, the custom button stays hidden without errors.
- The log prints `Found unsupported button, use a wrapped button to config this. (<ID>)`; `<ID>` is the value to put in `wrappedButton`.
- For vanilla main menu buttons such as singleplayer, multiplayer, options, and quit, prefer creating custom buttons with `action` instead of relying on `wrappedButton`.
- Wrapped buttons do not run their own `action` field; the wrapped original button handles the click behavior.

## 17. Complete Configuration Field Reference

### 17.1 Top-Level Structure

| Key | Type | Description |
| --- | --- | --- |
| `buttons` | object | Button elements; keys are default element identifiers |
| `labels` | object | Text elements; keys are default element identifiers |
| `images` | object | Image elements; keys are default element identifiers |
| `other` | object | Global background, panorama, window, layout, splash-text config |
| `alignments` | object | Custom alignment anchors with `factorWidth`, `factorHeight` (0–1) |

Built-in alignments: `top_left`, `top_center`, `top_right`, `left_center`, `center`, `right_center`, `bottom_left`, `bottom_center`, `bottom_right`, `button`.

### 17.2 `buttons` Fields

| Field | Default | Description |
| --- | --- | --- |
| `text` | Required | Button text; supports text source syntax (see 17.7) |
| `posX` / `posY` | Required | Coordinates relative to the alignment anchor |
| `width` / `height` | Required | Button size |
| `alignment` | `button` | Alignment anchor |
| `texture` | None | Button texture; without `hoverTexture` / `disabledTexture`, slices state frames from a spritesheet |
| `hoverTexture` | None | Hover texture; when set, drawn as a complete image |
| `disabledTexture` | None | Disabled-state texture |
| `imageWidth` / `imageHeight` | `width` / `height` | Single-frame size in spritesheet mode |
| `normalTextColor` | `14737632` | Normal text color (RGB/ARGB) |
| `hoverTextColor` | `16777120` | Hover text color |
| `shadow` | `true` | Draw text shadow |
| `textOffsetX` / `textOffsetY` | `0` | Text offset |
| `hoverText` | Same as `text` | Text shown while hovering |
| `tooltip` | None | Hover tooltip; supports multiple lines |
| `action` | None | Click action, see section 16 |
| `pressSound` | Vanilla button sound | Press sound resource path |
| `hoverSound` | None | Hover sound resource path |
| `fadeInDelay` / `fadeInDuration` | `0` | Entrance fade delay/duration in seconds; not clickable until fade completes |
| `scrollSpeed` | `0` | Vertical scroll speed in GUI pixels per second; positive scrolls upward |
| `identifier` | JSON key | Unique element ID; accepts `instance_identifier` and `id` |
| `anchorElement` | None | Anchor to another element ID; accepts `anchor_point_element` |
| `wrappedButton` | None | Wrap and replace a mod/vanilla button ID on the main menu, see section 16.1 |

Additional notes:

- The default `button` alignment means horizontally centered at 25% of the height (`factorWidth = 0.5`, `factorHeight = 0.25`).
- If a button's key is exactly `language` and no `texture` is configured, it is drawn using the vanilla language button style without custom text; configure `texture` and `action` normally instead.
- If button text is wider than the button, it is automatically scaled down proportionally to fit (down to about 0.25×); text that already fits keeps its normal size.

### 17.3 `labels` Fields

| Field | Default | Description |
| --- | --- | --- |
| `text` | Required | Display text; supports text source syntax |
| `posX` / `posY` | Required | Coordinates relative to the alignment anchor |
| `alignment` | `top_left` | Alignment anchor |
| `anchor` | `start` | Text's own alignment: `start`, `middle`, `end` |
| `color` | `-1` (white) | Normal text color |
| `hoverColor` | Same as `color` | Hover text color |
| `hoverText` | Same as `text` | Text shown while hovering |
| `fontSize` | `1` | Font scale |
| `action` | None | Click action, see section 16 |
| `pressSound` | None | Press sound |
| `hoverSound` | None | Hover sound |
| `fadeInDelay` / `fadeInDuration` | `0` | Entrance fade delay/duration in seconds |
| `scrollSpeed` | `0` | Vertical scroll speed in GUI pixels per second; positive scrolls upward; combine with `alignment: top_center` and `anchor: middle` for scrolling credits |
| `identifier` | JSON key | Unique element ID |
| `anchorElement` | None | Anchor to another element ID |

Labels have no `tooltip` field; use `hoverText` instead. Labels are drawn with a shadow by default.

Special key:

- If the JSON key of a label is exactly `fml`, its `text` is automatically replaced with the Forge/FML branding list (Forge, FML, Minecraft versions, etc. as multi-line text), overriding the configured `text`. This is useful for bottom-left version info. The key must be exactly `fml`.

### 17.4 `images` Fields

| Field | Default | Description |
| --- | --- | --- |
| `image` | One of `image` / `slideshow` | Static image texture |
| `slideshow` | One of `image` / `slideshow` | Slideshow object with `images`, `displayDuration`, `fadeDuration`, `shuffle` |
| `hoverImage` | None | Image shown while hovering |
| `posX` / `posY` | Required | Coordinates relative to the alignment anchor |
| `width` / `height` | Required | Display size |
| `alignment` | `top_left` | Alignment anchor |
| `fadeInDelay` / `fadeInDuration` | `0` | Entrance fade delay/duration in seconds |
| `scrollSpeed` | `0` | Vertical scroll speed in GUI pixels per second; positive scrolls upward |
| `identifier` | JSON key | Unique element ID |
| `anchorElement` | None | Anchor to another element ID |

### 17.5 `other` Global Fields

| Field | Description |
| --- | --- |
| `background` | Background object or string `"options"`; object supports `image`, `mode`, `slideshow` |
| `panorama` | Panorama object: `images` (`%c` template), `blur`, `gradient`, `animate`, `animationSpeed`, `position`, `synced` |
| `splash-text` | Splash text: `posX`, `posY`, `color`, `alignment`, `texts`, `synced`, legacy `file` |
| `window` | Window settings: `title`, `icon16`, `icon32`, `icon48`, `icon64`, `icon128` |
| `guiLayout` | Fixed layout canvas: `width`, `height`, `mode` (`contain` default / `cover` / `stretch`) |
| `forceGuiScale` | Forced GUI scale; ignored when `guiLayout` is configured |
| `packVersion` | Modpack version string used by `#packversion#` |

`background.mode` supports `fill` (default), `stretch`, `center`, `tile` (case-insensitive).
`background.slideshow` supports `images`, `displayDuration` (default 60 ticks), `fadeDuration` (default 20 ticks), `shuffle`, `synced`.

### 17.6 `alignments` Custom Alignments

```json
"alignments": {
    "my_anchor": {
        "factorWidth": 0.5,
        "factorHeight": 0.25
    }
}
```

`factorWidth`: 0 left, 0.5 center, 1 right; `factorHeight`: 0 top, 0.5 center, 1 bottom. Final position is `screenWidth * factorWidth + posX` and `screenHeight * factorHeight + posY`.

### 17.7 Text Source Syntax

Any text field (`text`, `hoverText`, `tooltip`, etc.) accepts:

| Syntax | Description |
| --- | --- |
| `"Plain text"` | Plain text; buttons and tooltips still try it as a vanilla translation key, labels display it literally |
| `"lang:key"` / `"i18n:key"` | Translation key from the current language file |
| `"web:https://..."` | Fetch text from a URL, no automatic refresh by default |
| `"file:path"` | Read text from a resource pack text file |
| `["a", "b", "c"]` | Pick a random entry from the array at load time |
| `{"type":"localization","key":"..."}` | Localized text object; `type` can also be `lang` |
| `{"type":"web","url":"...","refreshInterval":200}` | Remote text, optional `refreshInterval` in ticks |
| `{"type":"file","location":"..."}` | Resource pack text file object |

- In `.lang` files, literal `\n` is converted to a newline, e.g. `tooltip=Line 1\nLine 2`.
- Text rendering performs the `#...#` placeholder replacement described in section 14.
- Text supports Minecraft `§` color/formatting codes (such as `§c` red, `§l` bold, `§r` reset); `&` codes are not supported and `&c` etc. are shown literally.
- `web:` text loads asynchronously on a background thread and is an empty string until loaded; multiple lines are joined with newlines. `refreshInterval` only takes effect when it is at least 60 ticks, and it never starts multiple download threads at once.
- `file:` text caches its content after the first read and returns an empty string if the resource is missing.
- Random array selection also applies to other string-read fields beyond text, including `texture`, `hoverTexture`, `disabledTexture`, `pressSound`, `hoverSound`, `window.title`, `window.icon*`, and `panorama.images`.

### 17.8 Texture Source Syntax

| Syntax | Description |
| --- | --- |
| `"namespace:textures/..."` | Minecraft resource pack texture, e.g. `sofmenu:textures/menu/logo.png` |
| `"lang:namespace:textures/...#lang#..."` | Select texture by current game language; `#lang#` is replaced with codes like `zh_cn`, `en_us` |
| `"web:https://..."` | Asynchronously loaded remote image |
| `"....apng"` | Loaded as an APNG animation when the path ends with `.apng` |

Localized texture example:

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

Corresponding resource files:

- `assets/sofmenu/textures/menu/cmm/tfch/logo_zh_cn.png`
- `assets/sofmenu/textures/menu/cmm/tfch/logo_en_us.png`

Resolution rules:

1. First uses the path for the current game language code, such as `zh_cn` for Simplified Chinese or `en_us` for English.
2. If the resource for the current language does not exist, it falls back to the `en_us` path.
3. If the `en_us` path also does not exist, it is handled as a normal missing texture.
4. Changing language does not require reloading the config; the menu re-resolves the localized texture on render.
5. Works for all texture fields: `image`, `hoverImage`, `texture`, `hoverTexture`, `disabledTexture`, `background`, slideshows, panoramas, etc. Paths must be resource pack textures; `web:` URLs are not supported.

Texture paths should include the full `textures/...` part; omitting the `.png` extension can still resolve through the vanilla resource system, but keeping full paths is recommended.

## 18. Splash Text (`other.splash-text`)

`other.splash-text` adds a vanilla-style random splash text (yellow tilted text) to the main menu.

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

| Field | Default | Description |
| --- | --- | --- |
| `posX` / `posY` | Required | Coordinates relative to the alignment anchor |
| `alignment` | `top_center` | Alignment anchor |
| `color` | `-256` (yellow) | Splash text color |
| `texts` | `texts/splashes.txt` | Candidate splash lines; supports text source syntax from 17.7; split by `\n`, one line chosen randomly each time the screen opens |
| `synced` | `false` | When `true`, uses the splash currently selected by the main menu; useful for other custom screens; keep `false` on the main menu itself |
| `file` | None | Legacy compatibility field; directly specifies a resource pack text file path such as `mypack:texts/splashes.txt` |
| `identifier` | `splash-text` | Unique element identifier, same identifier system as other elements |
| `anchorElement` | None | Anchor to another element ID |
| `scrollSpeed` | `0` | Vertical scroll speed in GUI pixels per second; positive scrolls upward |

Notes:

- Splash text is always tilted `-20°` and has a slight breathing scale animation; overly long text is automatically scaled down to fit the screen width.
- Draw order is after `images` and before `labels` and `buttons`.
- When `splash-text` is configured, the following dates temporarily override it with vanilla special splash text: November 9, June 1, December 24, January 1, and October 31.
- No splash text is shown when `splash-text` is not configured.

## 19. Hot Reload, Error Handling, and Behavior Details

### Hot Reload

- Pressing `Ctrl + R` (left Ctrl) on the main menu reloads all `.json` files under `config/CustomMainMenu/` and reopens the main menu.
- Holding Left `Shift` (`Ctrl + Shift + R`) also refreshes Minecraft resource packs and the resource manager.
- If a reload fails, the old configuration is kept instead of leaving a half-loaded menu. The menu shows a red `Error loading config file, see console for more information` message for 5 seconds, and details are written to the log.
- If a config file cannot be parsed on first launch, startup is aborted with an exception in the log; after editing configs, it is recommended to verify them in-game with `Ctrl + R` first.
- A successful reload clears the texture cache; GPU textures for network images/APNGs used by the old configuration are queued for release on following client ticks.

### Resource Loading and Fault Tolerance

- All configuration JSON files must be UTF-8 encoded (ANSI/GBK is not supported).
- `mainmenu.json` is loaded before other `.json` files; features on other screens such as `synced` splash text and `synced` slideshows depend on the main menu configuration.
- Missing or failed textures use a transparent placeholder and are recorded as failed so they are not retried every frame.
- `web:` images load asynchronously in the background without blocking the menu; they are not displayed until loading completes.
- With a fixed `guiLayout`, `other.background` and its slideshow fill the entire window instead of being limited by the 480×270 canvas.

### Sounds

- `pressSound` and `hoverSound` use Minecraft sound event IDs in `namespace:path` form, such as `minecraft:ui.button.click` or `mypack:menu.click` defined in a resource pack's `sounds.json`.
- When `pressSound` is omitted, buttons use the vanilla button click sound.
- `hoverSound` plays when the mouse enters a button or label region, with fixed volume and pitch `1.0`.
- Buttons do not trigger hover or click sounds until their fade-in completes.

### Clicking, Hovering, and Tooltips

- `labels` with an `action` are clickable and support `pressSound` and `hoverSound`.
- `hoverText`, `hoverColor`, and `hoverImage` only take effect while the mouse is inside the element; buttons do not enter hover state until fade-in completes.
- Button `tooltip` is shown only while hovered and supports multi-line text with `\n`.

## 20. Scrolling Text and Credits Example

All elements (`labels`, `buttons`, `images`, `splash-text`) support `scrollSpeed` in GUI pixels per second; positive values scroll upward. Combined with `alignment: "top_center"`, `anchor: "middle"`, and fixed-canvas clipping, this can create a vanilla-style scrolling credits screen:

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

Notes:

- Setting `posY` above the canvas height (`270`), such as `282`, makes text enter from below and move upward at `scrollSpeed`.
- Labels in the same scrolling group should use the same `scrollSpeed` to keep line spacing; titles and body text can use different `fontSize` and `color`.
- Fixed `guiLayout` clips content outside the canvas, so scrolling text does not spill into letterbox areas.
- A back button without `scrollSpeed` stays fixed in place.
- Anchored elements move together with their target; if the child also sets `scrollSpeed`, its own scroll is added on top.
- Scrolling restarts from 0 every time the screen is reopened.
