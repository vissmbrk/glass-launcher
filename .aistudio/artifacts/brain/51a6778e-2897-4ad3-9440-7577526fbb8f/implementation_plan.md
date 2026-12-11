# iOS 26 Liquid Glass Launcher — Implementation Plan

## 1. Product Vision & Visual System

This application is a native Android Home Screen Launcher designed to faithfully recreate every screen, proportion, widget, and interaction from the 11-page PDF specification using an authentic **iOS 26 Liquid Glass** visual language and fluid spring-based motion.

- **Liquid Glass Material System**: Every widget container, search capsule, dock, folder card, context menu, and bottom sheet uses layered depth:
  - Live backdrop blur over the active wallpaper (with smooth hardware-accelerated blur on modern Android versions and clean pre-blurred fallback on older versions).
  - Subtle refractive edge lensing and multi-stop translucent specular borders (bright top-left rim fading into a softer bottom-right highlight).
  - Adaptive luminance awareness so text and icons remain crisp over bright photos, dark gradients, or blurred wallpapers.
- **Typography & Sizing**: Clean, geometric sans-serif typography styled after SF Pro with tabular numerals for clock, temperature, dates, battery percentage, and storage metrics, paired with standard Apple-style squircle icons and generous touch targets.
- **Smooth Spring Physics**: All page swipes, Spotlight expansion, App Library transitions, jiggle-mode entry, drag-and-drop reordering, and bottom sheets use natural damped spring animations tuned for 60–120Hz responsiveness, full edge-to-edge drawing, and proper system bar / cutout insets.
- **Language & Locale**: Interface labels, menus, and settings use clean English matching the design system, while date, weekday, and month names inside the Calendar widget dynamically follow the device's active locale.

---

## 2. Core Screens & Navigation Architecture

```
  [Spotlight Search]  <── Swipe Down / Tap Search Pill ──┐
                                                         │
  [App Library: Grid / A-Z] <── Swipe Past Last Page ── [Home Screen Pager] ── Long Press ──> [Edit / Jiggle Mode]
                                                                                                    │
                                              ┌──────────────────┬──────────────────┬───────────────┴──────────────┐
                                              ▼                  ▼                  ▼                              ▼
                                       [Add Widgets]       [Edit Pages]       [Customize]                  [Wallpaper]
```

### A. Home Screen Canvas & Pager (PDF Page 11 & Page 1)
```
┌──────────────────────────────────────┐
│  [Status Bar Safe Area]              │
│  ┌────────────────────────────────┐  │
│  │  (App)  (App)  (App)  (App)    │  │  <- 4x2 Frosted Liquid Glass
│  │  (App)  (App)  (Tap/More)      │  │     Suggestions Widget
│  └────────────────────────────────┘  │
│                                      │
│  [Icon]  [Icon]  [Icon]  [Icon]      │  <- 4-Column Squircle App Row
│   Foto    Lite    Home   Google      │
│                                      │
│  ┌──────────────┐  ┌──────────────┐  │
│  │  Battery     │  │  Storage     │  │  <- 2x2 Liquid Glass
│  │  (( 📱 ))    │  │  (( 🗄️ ))    │  │     Utility Widgets
│  │    7%        │  │ 120GB/128GB  │  │
│  └──────────────┘  └──────────────┘  │
│                                      │
│                ( ● ○ ○ )             │  <- Page Indicator Capsule
│             ┌─────────────┐          │
│             │  🔍 Search  │          │  <- Floating Search Pill
│             └─────────────┘          │
│  ┌────────────────────────────────┐  │
│  │  [WA]   [Cam]  [Web]  [Photos] │  │  <- Floating 4-Icon Glass Dock
│  └────────────────────────────────┘  │
└──────────────────────────────────────┘
```
- **Real Installed Apps**: Queries all launchable apps on the device and sets the app up as a selectable Android Home Launcher, launching real installed apps cleanly with spring icon press feedback.
- **Multi-Page Pager**: Smooth horizontal paging with subtle wallpaper parallax and an interactive page-dot capsule.
- **Floating Dock**: Fixed 4-slot Liquid Glass capsule supporting drag-and-drop swapping, removal in edit mode, and automatic spacing above gesture/button navigation bars.

### B. Official iOS 26 / Apple HIG Widget Suite (PDF Pages 1, 7, 11)
Widgets follow Apple Human Interface Guidelines for grid sizing (2×2 and 4×2), 16dp safe internal padding, semantic contrast, and Liquid Glass appearance adaptation (adapting when icon mode changes to Clear or Tinted):
1. **Suggestions Widget (4×2)**: Frosted Liquid Glass container showing smart app suggestions based on recent/frequent launches with a tap shortcut into App Library.
2. **Weather Widget (4×2 & 2×2)**: Official iOS Weather styling with dynamic sky gradient matching live conditions (clear day, dusk, night, rain, clouds), large light-weight temperature readout, condition icon, High/Low range, and a 5-hour horizontal forecast row. Powered by coarse device location and live weather data with a graceful manual/fallback refresh.
3. **Calendar Widget (4×2 & 2×2)**: Split official Apple Calendar layout:
   - Left column: Locale-formatted weekday and large date numeral (`10`), plus upcoming real calendar events when permission is granted — or the exact interactive prompt card (*"No Calendar permission. Tap to grant!"*) when ungranted.
   - Right column: Full monthly calendar grid with the locale-formatted month header and red circular indicator highlighting today's date.
4. **Battery Widget (2×2)**: Frosted Liquid Glass card displaying real-time Android battery level, circular arc progress ring around a smartphone glyph, dynamic green/amber/red status ring color, and charging indicator when plugged in.
5. **Storage Widget (2×2)**: Frosted Liquid Glass card displaying real-time device internal storage usage (`Used GB / Total GB`), red-coral circular progress gauge, and database/storage glyph.

### C. Spotlight Search Overlay (PDF Page 2)
```
┌──────────────────────────────────────┐
│  [Heavily Blurred Wallpaper]         │
│                                      │
│  Suggestions                         │
│  ┌────────────────────────────────┐  │
│  │  [WA]   [Web]  [AI]   [Files]  │  │
│  │  App 1  App 2  App 3  App 4    │  │
│  └────────────────────────────────┘  │
│                                      │
│  [Filtered Search Results List...]   │
│                                      │
│  ┌────────────────────────────────┐  │
│  │ 🔍 Search                   🎙️ │  │
│  └────────────────────────────────┘  │
└──────────────────────────────────────┘
```
- Triggered by swiping down on any Home Screen page or tapping the floating `Search` pill.
- Opens with an interactive frosted blur backdrop, top `Suggestions` glass strip of 4 apps, live keyboard-ready bottom `Search` Liquid Glass capsule with microphone voice-input action, and real-time filtering across installed apps.

### D. App Library — Category Grid & A–Z List (PDF Pages 3 & 4)
- **Category Grid (Page 3)**: Reached by swiping past the rightmost Home Screen page. Displays a top `App Library` search bar and a 2-column grid of Liquid Glass folder cards (*Suggestions, Recently Added, Social, Productivity, Music & Audio, Photo & Video, Utilities, Games*). Each card renders 3 main app icons plus a 2×2 cluster of 4 smaller icons that open an expanded folder overlay when tapped, while tapping any main icon launches the app directly.
- **Alphabetical List (Page 4)**: Tapping the `App Library` search bar reveals a `Cancel` action and transitions smoothly into a grouped A–Z alphabetical list of all installed apps separated by hairline dividers, paired with an interactive right-edge A–Z `#` scrubber bar for rapid letter jumping.

### E. Home Screen Edit Mode & Context Menu (PDF Pages 5 & 6)
- **Jiggle & Reorder Mode (Page 5)**: Long-pressing empty wallpaper space or any icon/widget enters edit mode:
  - Synchronized gentle rotational jiggle across all Home Screen icons, widgets, and Dock items.
  - Circular `-` removal badges on the top-left of every removable item.
  - Drag-and-drop repositioning within a page, between pages, or into the Dock.
  - Top bar reveals left Liquid Glass Edit button (paintbrush icon) and right Liquid Glass Done button (checkmark).
- **Edit Dropdown Menu (Page 6)**: Tapping the top-left Edit capsule opens a frosted Liquid Glass popover menu with:
  1. **Add Widgets**
  2. **Edit Pages**
  3. **Customize**
  4. **Wallpaper**
  5. **Set Default Launcher** (opens Android system Home role chooser when not yet set as default)

### F. Add Widgets Sheet (PDF Page 7)
- Clean rounded modal sheet with `Widgets` title, circular `X` close button, pill search input, and scrollable live previews of `Weather`, `Calendar`, `Suggestions`, `Battery`, and `Storage` widgets. Tapping a widget smoothly inserts it onto the active Home Screen page.

### G. Edit Pages Overview (PDF Page 8)
- Top-right `Done` Liquid Glass pill over blurred wallpaper.
- Horizontally scrollable miniature live previews of every Home Screen page inside rounded Liquid Glass frames, each with a coral-tinted frosted `X` delete button underneath (and a `+` card to add a new blank page). Tapping a page jumps directly to it.

### H. Customize Sheet — Icon Styles & Size (PDF Page 9)
- Floating Liquid Glass bottom sheet leaving the live Home Screen visible above so every change previews immediately:
  - **Brightness / Dim Toggle** (sun icon on left): Toggles subtle wallpaper dimming for higher contrast.
  - **Icon Size Toggle** (small/large square icon on right): Switches between standard icons with labels and larger label-free icons.
  - **5 Icon Style Modes**:
    1. **Default**: Full-color native squircle app icons.
    2. **Dark**: Deep obsidian backing with rich foreground contrast.
    3. **Clear**: Translucent frosted Liquid Glass monochrome icons with specular edge glow.
    4. **Bubble**: Glossy spherical refraction treatment with top-left light sheen.
    5. **Tinted**: Unified customizable tint color applied across icons and glass accents, with an inline hue/saturation selector when active.

### I. Wallpaper Picker & Editor (PDF Page 10)
```
┌──────────────────────────────────────┐
│  (Cancel)                   (Apply)  │
│                                      │
│         ┌─────────────────┐          │
│         │      9:41       │          │
│         │  [Calendar]     │          │
│         │  [App Icons]    │          │
│         │   (Search)      │          │
│         │  [   Dock   ]   │          │
│         └─────────────────┘          │
│                                      │
│ (Lib) (Col) (Grad) (Photo) | (Blur)  │
└──────────────────────────────────────┘
```
- **Live Scaled Preview**: Shows a miniature live Home Screen preview with clock header, widgets, icons, Search pill, and Dock reacting in real time to changes.
- **Bottom Editor Controls**:
  - **Library**: Curated high-resolution bundled artistic wallpapers (including the default artistic portrait/landscape preset).
  - **Color**: Solid aesthetic color swatches.
  - **Gradient**: Multi-stop iOS mesh-style gradients.
  - **Photo**: Launches the zero-permission Android Photo Picker so the user can choose any photo from their device gallery.
  - **Blur**: Circular Liquid Glass droplet toggle that applies real-time blur to the wallpaper backdrop.

---

## 3. Permissions, Privacy & Local Persistence

- **Android Home Launcher Role**: Registers standard Home launcher intent filters and scoped app-visibility queries so all installed user apps appear automatically without requesting overly broad legacy permissions.
- **Permissions (Least-Privilege Runtime Requests)**:
  - **Calendar**: Requests calendar read permission only when the user taps the Calendar widget's permission prompt.
  - **Weather Location**: Requests coarse location when enabling automatic weather; gracefully defaults to a selectable city or fallback view if declined.
  - **Wallpaper Photo Selection**: Uses the zero-permission system Photo Picker (no broad media/storage permissions requested).
  - **Battery & Storage**: Read directly from standard system battery and storage APIs without extra permissions.
- **On-Device Persistence**: Home screen page layouts, dock assignments, placed widgets, icon style/size/tint preferences, and wallpaper/blur settings are persisted locally on the device so user customization survives app restarts.

---

## 4. Verification Plan

1. **Asset & Resource Setup**: Generate a custom adaptive launcher icon and bundled default artistic wallpaper, install crisp sans-serif fonts locally, and configure unique application identifier and app naming.
2. **Build Verification**: Compile the complete Android project and verify zero warnings/errors across resources, manifest queries, permissions, and Compose UI.
3. **Automated Logic Tests**: Run local unit/Robolectric tests verifying widget data formatting (Battery, Storage, locale-aware Calendar), A–Z grouping/search filtering, and Home Screen layout edit/persistence operations.
