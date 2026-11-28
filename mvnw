#!/bin/sh
# ----------------------------------------------------------------------------
# Maven Wrapper script for POSIX systems
# ----------------------------------------------------------------------------

set -e

# Find project directory
PRG="$0"
while [ -h "$PRG" ]; do
  ls=`ls -ld "$PRG"`
  link=`expr "$ls" : '.*-> \(.*\)$'`
  if expr "$link" : '/.*' > /dev/null; then
    PRG="$link"
  else
    PRG=`dirname "$PRG"`/"$link"
  fi
done
MAVEN_PROJECTBASEDIR=`dirname "$PRG"`

# Determine user home
if [ -z "$MAVEN_USER_HOME" ]; then
  MAVEN_USER_HOME="$HOME/.m2"
fi

WRAPPER_PROPERTIES="$MAVEN_PROJECTBASEDIR/.mvn/wrapper/maven-wrapper.properties"

if [ ! -f "$WRAPPER_PROPERTIES" ]; then
  echo "Error: Could not find $WRAPPER_PROPERTIES" >&2
  exit 1
fi

DIST_URL=`grep -e '^distributionUrl=' "$WRAPPER_PROPERTIES" | cut -d= -f2- | tr -d '\r'`

if [ -z "$DIST_URL" ]; then
  echo "Error: distributionUrl not found in $WRAPPER_PROPERTIES" >&2
  exit 1
fi

DIST_FILENAME=`basename "$DIST_URL"`
DIST_BASENAME=`echo "$DIST_FILENAME" | sed 's/-bin\.zip//; s/\.zip//'`

MAVEN_HOME="$MAVEN_USER_HOME/wrapper/dists/$DIST_BASENAME"

if [ ! -d "$MAVEN_HOME" ]; then
  mkdir -p "$MAVEN_HOME"
  TMP_ZIP="$MAVEN_HOME/$DIST_FILENAME"
  echo "Downloading Maven from $DIST_URL ..."
  if command -v curl >/dev/null 2>&1; then
    curl -fsSL -o "$TMP_ZIP" "$DIST_URL"
  elif command -v wget >/dev/null 2>&1; then
    wget -q -O "$TMP_ZIP" "$DIST_URL"
  else
    echo "Error: curl or wget is required to download Maven wrapper distribution." >&2
    exit 1
  fi
  unzip -q "$TMP_ZIP" -d "$MAVEN_HOME"
  rm -f "$TMP_ZIP"
fi

# Locate maven binary inside extracted directory
MVN_BIN=`find "$MAVEN_HOME" -name mvn -type f -perm +111 2>/dev/null | head -n 1`
if [ -z "$MVN_BIN" ]; then
  MVN_BIN=`find "$MAVEN_HOME" -name mvn -type f 2>/dev/null | head -n 1`
  chmod +x "$MVN_BIN" 2>/dev/null || true
fi

if [ -z "$MVN_BIN" ] || [ ! -x "$MVN_BIN" ]; then
  echo "Error: Could not find executable mvn in $MAVEN_HOME" >&2
  exit 1
fi

exec "$MVN_BIN" "$@"
