#!/usr/bin/env bash
# Run in Termux from the project folder: bash scripts/publish.sh [repo-name]
set -euo pipefail
cd "$(dirname "$0")/.."
pkg install -y git gh
gh auth status >/dev/null 2>&1 || gh auth login -s workflow
gh auth refresh -h github.com -s workflow
gh auth setup-git
[ -d .git ] || git init -b main
user=$(gh api user -q .login)
git config user.name >/dev/null || git config user.name "$user"
git config user.email >/dev/null || git config user.email "$user@users.noreply.github.com"
git add .
git diff --cached --quiet || git commit -m "Update DockDroid"
if git remote get-url origin >/dev/null 2>&1; then
    git push -u origin main
else
    gh repo create "${1:-dockdroid}" --public --source=. --push
fi
echo "Pushed. Watch the APK build with: gh run watch"
