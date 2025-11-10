#!/bin/sh

# Find and export library paths for font libraries
echo "Setting up library paths..."

# Find freetype library
FREETYPE_LIB=$(find /nix/store -name "libfreetype.so.6" -type f 2>/dev/null | head -1)
if [ -n "$FREETYPE_LIB" ]; then
    FREETYPE_DIR=$(dirname "$FREETYPE_LIB")
    echo "Found freetype at: $FREETYPE_DIR"
fi

# Find fontconfig library
FONTCONFIG_LIB=$(find /nix/store -name "libfontconfig.so.1" -type f 2>/dev/null | head -1)
if [ -n "$FONTCONFIG_LIB" ]; then
    FONTCONFIG_DIR=$(dirname "$FONTCONFIG_LIB")
    echo "Found fontconfig at: $FONTCONFIG_DIR"
fi

# Build LD_LIBRARY_PATH
export LD_LIBRARY_PATH="${FREETYPE_DIR}:${FONTCONFIG_DIR}:${LD_LIBRARY_PATH}"
echo "LD_LIBRARY_PATH: $LD_LIBRARY_PATH"

# Start the application
echo "Starting application..."
exec java -Djava.awt.headless=true -Dfile.encoding=UTF-8 -jar /app/target/*.jar

