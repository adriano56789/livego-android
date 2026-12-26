#!/bin/bash
export GRADLE_HOME="/c/Users/adria/.gradle/wrapper/dists/gradle-9.6.0-bin/42k10rwplmzkhuboz9kdazi7s/gradle-9.6.0"
export JAVA_HOME="/c/jdk17/jdk-25.0.3+9"
export ANDROID_HOME="/c/Users/adria/AppData/Local/Android/Sdk"
export ANDROID_SDK_ROOT="$ANDROID_HOME"
export PATH="$GRADLE_HOME/bin:$JAVA_HOME/bin:$PATH"
cd /c/livego-android
gradle --offline assembleRelease > /c/livego-android/build_out.log 2>&1
echo "EXIT=$?" >> /c/livego-android/build_out.log
