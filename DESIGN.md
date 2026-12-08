# SplitSheet Design Notes

The look: a clean, quiet table that reads like a spreadsheet, not a stack of cards. All tokens live in `app/src/main/java/com/splitsheet/app/ui/theme/Tokens.kt`.

## Colors

| Token | Light | Dark |
| :--- | :--- | :--- |
| Background | `#FFFFFF` | `#141416` |
| Surface | `#F7F7F8` | `#1C1C1F` |
| Table header | `#FAFAFB` | `#1A1A1D` |
| Text | `#1D1D1F` | `#F5F5F7` |
| Secondary text | `#6E6E73` | `#98989D` |
| Accent | `#007AFF` | `#0A84FF` |
| Accent text | `#0062CC` | `#409CFF` |

Status, split-mode and category pills and the member avatar rings are picked to keep text contrast at 4.5:1 or higher (WCAG AA) in both themes.

## Layout

- Table rows are `54dp` tall with `14dp` cell padding.
- Borders are thin hairlines (`0.5dp` / `1dp`).
- Money and date cells use tabular figures so columns line up.
- No cards inside cards, no emoji as icons.
- A `2dp` bar under the table header shows how the current split is divided.
