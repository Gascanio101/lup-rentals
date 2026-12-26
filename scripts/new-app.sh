#!/usr/bin/env bash
# Creates a new Android app from this template.
#
#   scripts/new-app.sh --name "My App" --package com.me.myapp [options]
#
# Options:
#   --name      App name shown on the launcher (required)
#   --package   Package / applicationId, e.g. com.me.myapp (required)
#   --dir       Where to create the project (default: ./<name-in-kebab-case>)
#   --color     Brand primary color as #RRGGBB (default: template teal)
#   --github    Also create a private GitHub repo with `gh` and push to it
#   --no-git    Don't run `git init` / first commit
set -euo pipefail

TEMPLATE_PACKAGE="com.starter.template"
TEMPLATE_NAME="Starter"
TEMPLATE_COLOR="48939C"

die() { echo "error: $*" >&2; exit 1; }
usage() { sed -n '2,13p' "$0" | sed 's/^# \{0,1\}//'; exit "${1:-0}"; }

name="" package="" dir="" color="" github=false git=true
while [[ $# -gt 0 ]]; do
    case "$1" in
        --name) name="${2:-}"; shift 2 ;;
        --package) package="${2:-}"; shift 2 ;;
        --dir) dir="${2:-}"; shift 2 ;;
        --color) color="${2:-}"; shift 2 ;;
        --github) github=true; shift ;;
        --no-git) git=false; shift ;;
        -h|--help) usage 0 ;;
        *) echo "unknown option: $1" >&2; usage 1 ;;
    esac
done

[[ -n "$name" ]] || die "--name is required"
[[ -n "$package" ]] || die "--package is required"
[[ "$package" =~ ^[a-z][a-z0-9_]*(\.[a-z][a-z0-9_]*)+$ ]] \
    || die "invalid package '$package' (lowercase segments separated by dots, e.g. com.me.myapp)"
if [[ -n "$color" ]]; then
    color="${color#\#}"
    [[ "$color" =~ ^[0-9A-Fa-f]{6}$ ]] || die "invalid --color '$color' (expected #RRGGBB)"
    color="${color^^}"
fi
if $github; then
    $git || die "--github needs git (drop --no-git)"
    command -v gh >/dev/null || die "--github needs the GitHub CLI (gh)"
fi

# "My Cool App" -> kebab "my-cool-app", Pascal "MyCoolApp"
kebab="$(echo "$name" | tr '[:upper:]' '[:lower:]' | sed -E 's/[^a-z0-9]+/-/g; s/^-+|-+$//g')"
pascal="$(echo "$name" | sed -E 's/[^A-Za-z0-9]+/ /g' | awk '{for (i = 1; i <= NF; i++) printf "%s", toupper(substr($i, 1, 1)) substr($i, 2)}')"
[[ -n "$kebab" && -n "$pascal" ]] || die "--name must contain letters or digits"
[[ "$pascal" =~ ^[A-Za-z] ]] || pascal="App$pascal"

template_root="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
dir="${dir:-./$kebab}"
[[ ! -e "$dir" || -z "$(ls -A "$dir" 2>/dev/null)" ]] || die "'$dir' already exists and is not empty"
mkdir -p "$dir"
dir="$(cd "$dir" && pwd)"

echo "Creating $name ($package) in $dir"

# 1. Copy the template: tracked + new files only, so build output and local.properties stay behind.
if git -C "$template_root" rev-parse --is-inside-work-tree >/dev/null 2>&1; then
    (cd "$template_root" && git ls-files -z --cached --others --exclude-standard) \
        | (cd "$template_root" && xargs -0 -I{} sh -c '[ -e "$1" ] && cp --parents -p "$1" "$2"' _ {} "$dir")
else
    (cd "$template_root" && tar --exclude='./.git' --exclude='build' --exclude='.gradle' \
        --exclude='.kotlin' --exclude='local.properties' -cf - .) | (cd "$dir" && tar -xf -)
fi
rm -f "$dir/scripts/new-app.sh"
rmdir "$dir/scripts" 2>/dev/null || true

# 2. Move source folders to the new package path (app and every library module).
old_path="${TEMPLATE_PACKAGE//.//}"
new_path="${package//.//}"
while IFS= read -r -d '' src; do
    root="${src%/"$old_path"}"
    mkdir -p "$root/$new_path"
    # Move the contents, not the folder, so a new package nested under the old one still works.
    find "$src" -mindepth 1 -maxdepth 1 -exec mv -t "$root/$new_path" {} +
    rmdir -p "$src" 2>/dev/null || true
done < <(find "$dir" -type d -path "*/java/$old_path" -print0)

# 3. Rewrite package names, app name and theme names in text files.
xml_name="$(printf '%s' "$name" | sed -e 's/&/\&amp;/g' -e "s/'/\\\\'/g" -e 's/</\&lt;/g')"
sed_escape() { printf '%s' "$1" | sed -e 's/[\/&|]/\\&/g'; }
while IFS= read -r -d '' file; do
    grep -Iq . "$file" || continue # skip binaries
    sed -i \
        -e "s|${TEMPLATE_PACKAGE//./\\.}|$package|g" \
        -e "s|StarterApplication|${pascal}Application|g" \
        -e "s|Theme\.${TEMPLATE_NAME}|Theme.$pascal|g" \
        -e "s|rootProject.name = \"$TEMPLATE_NAME\"|rootProject.name = \"$(sed_escape "$pascal")\"|" \
        -e "s|<string name=\"app_name\">$TEMPLATE_NAME</string>|<string name=\"app_name\">$(sed_escape "$xml_name")</string>|" \
        "$file"
done < <(find "$dir" -type f -not -path '*/.git/*' -print0)
find "$dir" -name 'StarterApplication.kt' -execdir mv {} "${pascal}Application.kt" \;

# 4. Brand color: primary plus derived light/dark variants.
if [[ -n "$color" && "$color" != "$TEMPLATE_COLOR" ]]; then
    mix() { # mix <RRGGBB> <target 0|255> <percent> -> RRGGBB
        local hex=$1 target=$2 pct=$3 out="" i c
        for i in 0 2 4; do
            c=$((16#${hex:$i:2}))
            out+=$(printf '%02X' $(( c + (target - c) * pct / 100 )))
        done
        echo "$out"
    }
    tokens="$(find "$dir" -name ColorTokens.kt | head -1)"
    sed -i -E \
        -e "s/(val primary = Color\(0xFF)[0-9A-F]{6}/\1$color/" \
        -e "s/(val primaryLight = Color\(0xFF)[0-9A-F]{6}/\1$(mix "$color" 255 50)/" \
        -e "s/(val primaryDark = Color\(0xFF)[0-9A-F]{6}/\1$(mix "$color" 0 35)/" \
        "$tokens"
    sed -i "s/#FF$TEMPLATE_COLOR/#FF$color/I" "$dir/app/src/main/res/values/colors.xml"
fi

# 5. Fresh README for the new app.
cat > "$dir/README.md" <<EOF
# $name

Android app (\`$package\`) generated from the Starter template.

## Run

1. Open the folder in Android Studio, or build from the terminal: \`./gradlew installDebug\`
2. Per-machine config and secrets go in \`local.properties\` (git-ignored):

   \`\`\`properties
   api.baseUrl=https://api.example.com/
   api.key=your-key
   \`\`\`

See \`CLAUDE.md\` for the project's architecture and conventions.
EOF

# 6. Git.
if $git; then
    git -C "$dir" init -q -b main
    git -C "$dir" add -A
    git -C "$dir" commit -q -m "Initial commit from Starter template"
    echo "Initialized git repository with first commit"
    if $github; then
        (cd "$dir" && gh repo create "$kebab" --private --source . --push)
    fi
fi

cat <<EOF

Done! Next steps:
  cd "$dir"
  ./gradlew installDebug        # build and install on a connected device/emulator
  ./gradlew testDebugUnitTest   # run unit tests
EOF
