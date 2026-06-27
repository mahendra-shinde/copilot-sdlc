# GitHub Projects Backlog Import Guide

## Source Backlog File
- `user-stories/github-projects-product-backlog.csv`

## Suggested Import Steps
1. Open your GitHub Project.
2. Use **Add item** -> **Import from CSV** (or paste from spreadsheet, depending on your Project UI).
3. Upload `user-stories/github-projects-product-backlog.csv`.
4. Map columns to fields:
   - `Title` -> Title
   - `Body` -> Notes / Body
   - `Status` -> Status
   - `Priority` -> Priority (create single-select field if missing)
   - `Type` -> Type (create single-select field if missing)
   - `Estimate (SP)` -> Estimate (number field)
   - `Role` -> Role (single-select)
   - `Story ID` -> Story ID (text field)
   - `Labels` -> Labels (if your project supports label mapping via issue sync)
   - `Acceptance Criteria` -> Acceptance Criteria (text field)
5. Save and verify all 20 items are created in Backlog status.

## Backlog Scope
- Total items: 20
- Priority split:
  - High: 12
  - Medium: 8
