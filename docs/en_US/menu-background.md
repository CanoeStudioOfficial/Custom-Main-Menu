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
      "icon32": "mypack:textures/gui/icon32.png"
    }
  }
}
```

- `title`: optional window title.
- `icon16`, `icon32`: optional 16×16 and 32×32 PNG window icons; texture paths follow the same rules as background images.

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
