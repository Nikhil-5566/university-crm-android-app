# University CRM Mobile — Design System

**Platform:** Android (Kotlin + Jetpack Compose + Material 3)  
**Theme Mode:** **STRICTLY LIGHT MODE ONLY** (Zero dark mode tokens, zero `isSystemInDarkTheme()`, zero `darkColorScheme()`)  
**Motion Language:** Unified Compose **Spring Physics** (`CrmMotion`)  
**Guideline Reference:** Clean enterprise SaaS/CRM light-mode rules from [`nextlevelbuilder/ui-ux-pro-max-skill`](https://github.com/nextlevelbuilder/ui-ux-pro-max-skill)

---

## 1. Visual Philosophy

This app is an operational enterprise CRM for University Admissions Counsellors, Team Leads / Managers, and Super Admins. It prioritizes:

1. **Airy Daylight Clarity:** Soft cool canvas (`#F6F8FC`) separating pure white cards (`#FFFFFF`) framed by crisp hairline slate borders (`#E2E8F0`).
2. **High Contrast & Readability:** All primary text (`#0F172A`) and semantic status pill text exceed **WCAG AA (>= 4.5:1)** contrast ratios against their surfaces.
3. **Purposeful Brand Accents:** Royal Blue (`#2563EB`) is reserved strictly for primary CTAs, active tabs, and focus rings; soft pastel tints carry semantic status without visual noise.
4. **Spring Physics Everywhere:** Every press, chip toggle, bottom navigation pill slide, OTP slot focus, card reveal, and audio progress update moves with real damped harmonic spring curves.
5. **Accessible Touch Discipline:** All interactive controls maintain a **48dp minimum touch target** and at least **8dp gap** between adjacent actions.

---

## 2. Color Tokens (`com.university.crm.ui.theme.CrmColors`)

### Canvas, Surfaces & Borders
| Token | Hex | Usage |
|---|---|---|
| `Canvas` | `#F6F8FC` | Primary screen background |
| `CanvasAlt` | `#F8FAFC` | Search bar / subtle inset panels |
| `Surface` | `#FFFFFF` | Cards, top bar, bottom nav bar, sheets |
| `SurfaceInset` | `#F1F5F9` | Disabled surfaces, nested chips |
| `Border` | `#E2E8F0` | Standard hairline card border |
| `BorderSubtle` | `#EDF2F7` | Soft section dividers |
| `BorderStrong` | `#CBD5E1` | Outlined button borders, sheet drag handle |

### Brand & Accent
| Token | Hex | Usage |
|---|---|---|
| `Primary` | `#2563EB` | Primary buttons, active nav icon, focus |
| `PrimaryPressed` | `#1D4ED8` | Pressed primary emphasis |
| `PrimaryContainer` | `#EFF6FF` | Active nav pill, selected chip fill |
| `PrimaryBorder` | `#BFDBFE` | Active borders & focused outlines |
| `Accent` | `#4F46E5` | Super Admin / special platform highlights |
| `AccentContainer` | `#EEF2FF` | Indigo soft pill background |

### Text Hierarchy
| Token | Hex | Usage |
|---|---|---|
| `TextPrimary` | `#0F172A` | Headings, KPI values, card titles |
| `TextSecondary` | `#475569` | Body copy, subtitles, descriptions |
| `TextTertiary` | `#64748B` | Metadata, timestamps, helper captions |
| `TextDisabled` | `#94A3B8` | Placeholders, disabled controls |

### Semantic Status Tones (`SemanticTone`)
Every badge uses a **soft tinted fill + matching border + high-contrast dark label**:

| Tone | Solid | Text / Content | Container | Border |
|---|---|---|---|---|
| `SUCCESS` (Emerald) | `#059669` | `#047857` | `#ECFDF5` | `#A7F3D0` |
| `WARNING` (Amber) | `#D97706` | `#B45309` | `#FFFBEB` | `#FDE68A` |
| `DANGER` (Rose) | `#E11D48` | `#BE123C` | `#FFF1F2` | `#FECDD3` |
| `INFO` (Sky) | `#0284C7` | `#0369A1` | `#F0F9FF` | `#BAE6FD` |
| `ACCENT` (Indigo) | `#4F46E5` | `#3730A3` | `#EEF2FF` | `#C7D2FE` |
| `NEUTRAL` (Slate) | `#64748B` | `#475569` | `#F8FAFC` | `#E2E8F0` |

### Tinted Ambient Shadows
Shadows avoid harsh pure black and use soft slate-blue alpha tints:
- `ShadowAmbient`: `#140F172A`
- `ShadowSpot`: `#1A1E3A8A`

---

## 3. Typography (`CrmTypography` & `CrmMonoStyle`)

- **Display / KPI Headlines:** 28–32sp Bold, tight negative letter-spacing (`-0.4sp` to `-0.5sp`).
- **Screen Titles:** 20–24sp SemiBold.
- **Card Titles:** 15–17sp SemiBold.
- **Body Text:** 14–15sp Regular, comfortable line-height (20–22sp).
- **Badges / Metadata:** 11–12sp Medium/SemiBold, `maxLines = 1`, no awkward wrapping.
- **Monospace (`CrmMonoStyle`):** Used for Lead Numbers, OTP codes, webhook IDs, and SHA-256 audit hash fragments.

---

## 4. Spacing, Radii & Elevation

- **Spacing Scale (`CrmSpacing`):** `2, 4, 8, 12, 16, 20, 24, 32 dp`
- **Minimum Touch Target:** `48.dp` (`CrmSpacing.MinTouchTarget`)
- **Minimum Gap Between Controls:** `8.dp` (`CrmSpacing.MinTouchGap`)
- **Screen Horizontal Padding:** `16.dp`
- **Card Padding:** `16.dp` (14.dp for dense metric tiles & list rows)
- **Corner Radii (`CrmShapes`):** Cards `16.dp`, Buttons/Inputs `14.dp`, Chips/Badges `20.dp` / `999.dp`, Bottom Nav Bar `22.dp`, Sheets `24.dp` top corners.

---

## 5. Spring Physics (`com.university.crm.ui.theme.CrmMotion`)

| Spec | Damping Ratio | Stiffness | Use Cases |
|---|---|---|---|
| `BouncySpring` | `MediumBouncy` | `Medium` | Button/card press bounce, nav icon scale, chip select, OTP slot pop |
| `SnappySpring` | `LowBouncy` | `High` | Bottom nav pill slide, border/color state shifts, tab switches |
| `SmoothSpring` | `NoBouncy` | `MediumLow` | Screen transitions, sheets, card elevation, audio progress |
| `GentleSpring` | `LowBouncy` | `Low` | Staggered list entrances, animated KPI counters |

### `Modifier.springPress(...)`
Attaches tactile scale-down compression on press with automatic `BouncySpring` rebound and optional subtle haptic feedback.

---

## 6. Reusable Component Library (`com.university.crm.ui.components.*`)

- **Surfaces & Lists:** `SpringCard`, `SpringListItem`, `MetricTile`, `StaggeredSpringItem`
- **Actions & Filters:** `SpringButton`, `SpringOutlinedButton`, `SpringIconButton`, `SpringChip`, `FilterChipRow`
- **Navigation & Overlays:** `BottomNavItem`, `SpringBottomNavBar`, `SpringTopBar`, `SpringSheet`
- **Badges:** `StatusBadge`, `RoleBadge`, `AvatarBadge`, `BadgeTone`
- **Inputs:** `OtpInputField`, `CrmSearchBar`
- **Feedback & Media:** `EmptyState`, `SkeletonLoader`, `ConfirmDialog`, `AudioMiniPlayer`

---

## 7. Strictly Light-Mode Guardrails (CI / Verification)

- **Forbidden:** `isSystemInDarkTheme`, `darkColorScheme`, `DayNight`, dark canvas backgrounds.
- **Required:** Root activity & `themes.xml` use light Material parent and light status/navigation bar icons.
