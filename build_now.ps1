$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-17.0.21.10002-hotspot"
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
$env:ANDROID_SDK_ROOT = $env:ANDROID_HOME
Set-Location C:\livego-android
& .\gradlew.bat assembleDebug --console=plain --rerun-tasks 2>&1 | Tee-Object -FilePath build_now.log
exit $LASTEXITCODE
