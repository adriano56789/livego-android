# syntax=docker/dockerfile:1
# ============================================================================
# LiveGo Android — container de BUILD do APK
#
# Build:
#   docker build -t livego-android-builder .
#
# Gera APK com URLs de ambiente injetadas (BuildConfig):
#   docker build \
#     --build-arg API_BASE_URL=https://livego.lat \
#     --build-arg WS_URL=https://livego.lat \
#     --build-arg LIVEKIT_URL=wss://rtc.livego.lat \
#     -t livego-android-builder .
#
# Ou via compose (copia o APK para ./dist):
#   docker compose run --rm frontend
# ============================================================================
FROM eclipse-temurin:17-jdk AS build

# Android SDK command-line tools
ARG ANDROID_CMDLINE_TOOLS_VERSION=13114758
ENV ANDROID_HOME=/opt/android-sdk \
    ANDROID_SDK_ROOT=/opt/android-sdk

RUN apt-get update && apt-get install -y --no-install-recommends \
        wget unzip && rm -rf /var/lib/apt/lists/*

RUN mkdir -p "$ANDROID_HOME/cmdline-tools" && \
    cd /tmp && \
    wget -q "https://dl.google.com/android/repository/commandlinetools-linux-${ANDROID_CMDLINE_TOOLS_VERSION}_latest.zip" -O cmdtools.zip && \
    unzip -q cmdtools.zip -d "$ANDROID_HOME/cmdline-tools" && \
    mv "$ANDROID_HOME/cmdline-tools/cmdline-tools" "$ANDROID_HOME/cmdline-tools/latest" && \
    rm cmdtools.zip

ENV PATH="$PATH:$ANDROID_HOME/cmdline-tools/latest/bin:$ANDROID_HOME/platform-tools"

# Aceita licenças e instala SDK mínimo para compileSdk 37
RUN yes | sdkmanager --licenses > /dev/null 2>&1 || true
RUN sdkmanager "platform-tools" "platforms;android-37.0" "build-tools;36.0.0" "build-tools;37.0.0" || \
    sdkmanager "platform-tools" "platforms;android-36" "build-tools;36.0.0"

WORKDIR /src
COPY . .

# URLs do app injetadas em tempo de build (BuildConfig)
ARG API_BASE_URL=https://livego.lat
ARG WS_URL=https://livego.lat
ARG LIVEKIT_URL=wss://rtc.livego.lat
ENV API_BASE_URL=$API_BASE_URL \
    WS_URL=$WS_URL \
    LIVEKIT_URL=$LIVEKIT_URL

# gradlew pode vir com CRLF no Windows — o shebang quebra no Linux (exit 127).
# org.gradle.java.home aponta para JDK do Windows — inválido dentro do container.
RUN sed -i 's/\r$//' gradlew && \
    sed -i '/org.gradle.java.home/d' gradle.properties && \
    chmod +x gradlew && ./gradlew assembleDebug --no-daemon

# Saída: APK debug
FROM scratch AS apk
COPY --from=build /src/app/build/outputs/apk/debug/app-debug.apk /app-debug.apk
