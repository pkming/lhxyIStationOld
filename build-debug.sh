#!/usr/bin/env sh

set -eu

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
DEFAULT_JDK11_HOME="/opt/homebrew/Cellar/openjdk@11/11.0.29/libexec/openjdk.jdk/Contents/Home"
CURRENT_JAVA_HOME="${JAVA_HOME:-}"

use_default_jdk11=true

if [ -n "$CURRENT_JAVA_HOME" ] && [ -x "$CURRENT_JAVA_HOME/bin/java" ]; then
    if "$CURRENT_JAVA_HOME/bin/java" -version 2>&1 | grep -q 'version "11\.'; then
        use_default_jdk11=false
        JAVA_HOME="$CURRENT_JAVA_HOME"
        export JAVA_HOME
    fi
fi

if [ "$use_default_jdk11" = "true" ]; then
    if [ -x "$DEFAULT_JDK11_HOME/bin/java" ]; then
        JAVA_HOME="$DEFAULT_JDK11_HOME"
        export JAVA_HOME
    else
        echo "error: JDK 11 not found: $DEFAULT_JDK11_HOME" >&2
        echo "hint: this legacy project requires JDK 11; set JAVA_HOME to a JDK 11 home before running Gradle." >&2
        exit 1
    fi
fi

echo "Using JAVA_HOME=$JAVA_HOME" >&2
"$JAVA_HOME/bin/java" -version >&2
cd "$SCRIPT_DIR"
exec ./gradlew :app:assembleDebug "$@"