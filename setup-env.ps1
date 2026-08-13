# 湘潭大学社团活动一站式管理系统 - 一键环境配置脚本
# 运行方式：右键 -> 使用 PowerShell 运行

$ErrorActionPreference = "Continue"
$baseDir = "D:\devtools"
$projectDir = "D:\mana"

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  社团活动管理系统 - 环境配置" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 创建目录
Write-Host "[1/5] 创建工具目录 $baseDir ..." -ForegroundColor Yellow
New-Item -ItemType Directory -Path "$baseDir\jdk" -Force | Out-Null
New-Item -ItemType Directory -Path "$baseDir\maven" -Force | Out-Null
Write-Host "      目录已创建" -ForegroundColor Green

# 下载 JDK 17
Write-Host "[2/5] 下载 JDK 17 (可能需要几分钟)..." -ForegroundColor Yellow
$jdkUrl = "https://api.adoptium.net/v3/binary/latest/17/ga/windows/x64/jdk/hotspot/normal/eclipse?project=jdk"
$jdkZip = "$baseDir\jdk17.zip"
try {
    curl.exe -L -o $jdkZip $jdkUrl --connect-timeout 30 --max-time 600 --retry 3 2>$null
    if (Test-Path $jdkZip) {
        $size = (Get-Item $jdkZip).Length / 1MB
        Write-Host "      JDK 下载完成 ($([math]::Round($size, 1)) MB)" -ForegroundColor Green
    } else {
        throw "下载失败"
    }
} catch {
    Write-Host "      JDK 下载失败，尝试备用链接..." -ForegroundColor Red
    # 备用：直接下载 GitHub release
    $jdkUrl2 = "https://github.com/adoptium/temurin17-binaries/releases/download/jdk-17.0.11%2B9/OpenJDK17U-jdk_x64_windows_hotspot_17.0.11_9.zip"
    curl.exe -L -o $jdkZip $jdkUrl2 --connect-timeout 30 --max-time 600 --retry 3 2>$null
}

# 解压 JDK
Write-Host "[3/5] 解压 JDK..." -ForegroundColor Yellow
if (Test-Path $jdkZip) {
    Expand-Archive -Path $jdkZip -DestinationPath "$baseDir\jdk" -Force
    $jdkDir = Get-ChildItem "$baseDir\jdk" -Directory | Select-Object -First 1
    $javaHome = $jdkDir.FullName
    Write-Host "      JDK 解压到: $javaHome" -ForegroundColor Green
} else {
    Write-Host "      JDK 压缩包不存在，跳过解压" -ForegroundColor Red
    $javaHome = ""
}

# 下载 Maven
Write-Host "[4/5] 下载 Maven 3.9.6..." -ForegroundColor Yellow
$mavenUrl = "https://archive.apache.org/dist/maven/maven-3/3.9.6/binaries/apache-maven-3.9.6-bin.zip"
$mavenZip = "$baseDir\maven.zip"
try {
    curl.exe -L -o $mavenZip $mavenUrl --connect-timeout 30 --max-time 300 --retry 3 2>$null
    if (Test-Path $mavenZip) {
        Write-Host "      Maven 下载完成" -ForegroundColor Green
    }
} catch {
    Write-Host "      Maven 下载失败" -ForegroundColor Red
}

# 解压 Maven
Write-Host "[5/5] 解压 Maven 并配置环境变量..." -ForegroundColor Yellow
if (Test-Path $mavenZip) {
    Expand-Archive -Path $mavenZip -DestinationPath "$baseDir\maven" -Force
    $mavenDir = Get-ChildItem "$baseDir\maven" -Directory | Select-Object -First 1
    $mavenHome = $mavenDir.FullName
    Write-Host "      Maven 解压到: $mavenHome" -ForegroundColor Green
} else {
    $mavenHome = ""
}

# 设置环境变量
if ($javaHome) {
    [Environment]::SetEnvironmentVariable("JAVA_HOME", $javaHome, "User")
    Write-Host "      JAVA_HOME 已设置: $javaHome" -ForegroundColor Green
}
if ($mavenHome) {
    [Environment]::SetEnvironmentVariable("MAVEN_HOME", $mavenHome, "User")
    Write-Host "      MAVEN_HOME 已设置: $mavenHome" -ForegroundColor Green
}

# 更新 PATH
$path = [Environment]::GetEnvironmentVariable("Path", "User")
if ($javaHome) {
    $path = "$javaHome\bin;" + $path
}
if ($mavenHome) {
    $path = "$mavenHome\bin;" + $path
}
[Environment]::SetEnvironmentVariable("Path", $path, "User")
Write-Host "      PATH 已更新" -ForegroundColor Green

# 清理压缩包
Remove-Item $jdkZip -Force -ErrorAction SilentlyContinue
Remove-Item $mavenZip -Force -ErrorAction SilentlyContinue

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  配置完成！" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "下一步操作：" -ForegroundColor White
Write-Host "  1. 关闭当前 PowerShell 窗口，重新打开一个新的" -ForegroundColor White
Write-Host "  2. 验证环境：" -ForegroundColor White
Write-Host "     java -version" -ForegroundColor Gray
Write-Host "     mvn -version" -ForegroundColor Gray
Write-Host ""
Write-Host "  3. 将项目复制到 $projectDir" -ForegroundColor White
Write-Host "  4. 启动后端：" -ForegroundColor White
Write-Host "     cd $projectDir\backend" -ForegroundColor Gray
Write-Host "     mvn spring-boot:run" -ForegroundColor Gray
Write-Host ""
Write-Host "  5. 启动前端（另开一个窗口）：" -ForegroundColor White
Write-Host "     cd $projectDir\frontend" -ForegroundColor Gray
Write-Host "     npm install" -ForegroundColor Gray
Write-Host "     npm run dev" -ForegroundColor Gray
Write-Host ""

# 打开新的 PowerShell 验证
Write-Host "正在打开新窗口验证环境..." -ForegroundColor Yellow
Start-Process powershell -ArgumentList "-NoExit", "-Command", "Write-Host 'Java:' -ForegroundColor Cyan; java -version 2>&1; Write-Host 'Maven:' -ForegroundColor Cyan; mvn -version 2>&1"
