```bash
#!/usr/bin/env bash

set -euo pipefail

mapfile -d '' reports < <(
  find . -type f \
    -path '*/build/intermediates/lint_intermediate_text_report/androidMain/lintReportAndroidMain/lint-results-androidMain.txt' \
    -print0 |
    sort -z
)

if ((${#reports[@]} == 0)); then
  echo "No Android Main lint reports found."
  exit 0
fi

for report in "${reports[@]}"; do
  module="${report%%/build/intermediates/*}"
  module="${module#./}"

  printf '\n\n========== MODULE: %s ==========\n' "$module"
  cat "$report"
done
```
