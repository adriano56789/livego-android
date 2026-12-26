$env:JAVA_HOME = 'C:\jdk17\jdk-25.0.3+9'
& 'C:\Users\adria\AppData\Local\Android\Sdk\build-tools\36.0.0\apksigner.bat' verify --print-certs 'app\build\outputs\apk\release\app-release.apk' 2>&1 | Select-String -Pattern 'Signer #1','SHA-256','verified','ERROR' | Select-Object -First 8
