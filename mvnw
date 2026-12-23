#!/bin/sh
# Wrapper Maven pour FoodFlow (Linux et macOS) : telecharge Apache Maven une seule fois.
MAVEN_VERSION=3.9.9
DIST_DIR="$HOME/.m2/wrapper/dists/apache-maven-$MAVEN_VERSION"
MAVEN_HOME="$DIST_DIR/apache-maven-$MAVEN_VERSION"
MAVEN_URL="https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/$MAVEN_VERSION/apache-maven-$MAVEN_VERSION-bin.zip"

if [ ! -x "$MAVEN_HOME/bin/mvn" ]; then
    echo "Telechargement de Maven $MAVEN_VERSION (une seule fois)..."
    mkdir -p "$DIST_DIR" || exit 1
    curl -fsSL -o "$DIST_DIR/maven.zip" "$MAVEN_URL" || { echo "Echec du telechargement de Maven."; exit 1; }
    unzip -q -o "$DIST_DIR/maven.zip" -d "$DIST_DIR" || exit 1
    rm -f "$DIST_DIR/maven.zip"
fi

exec "$MAVEN_HOME/bin/mvn" "$@"
