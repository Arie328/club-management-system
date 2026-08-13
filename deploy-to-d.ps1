# D盘部署脚本 - 将项目复制到 D:\mana
# 运行方式: 在 PowerShell 中执行 .\deploy-to-d.ps1

$sourceDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$destDir = "D:\mana"

Write-Host "=== 湘潭大学社团活动一站式管理系统部署脚本 ===" -ForegroundColor Cyan
Write-Host ""

if (!(Test-Path $destDir)) {
    New-Item -ItemType Directory -Path $destDir -Force | Out-Null
    Write-Host "已创建目录: $destDir" -ForegroundColor Green
}

Write-Host "正在复制后端项目..." -ForegroundColor Yellow
$backendDest = "$destDir\backend"
if (Test-Path $backendDest) {
    Remove-Item -Path $backendDest -Recurse -Force
}
Copy-Item -Path "$sourceDir\backend" -Destination $backendDest -Recurse -Force
Write-Host "后端已复制到: $backendDest" -ForegroundColor Green

Write-Host "正在复制前端项目..." -ForegroundColor Yellow
$frontendDest = "$destDir\frontend"
if (Test-Path $frontendDest) {
    Remove-Item -Path $frontendDest -Recurse -Force
}
Copy-Item -Path "$sourceDir\frontend" -Destination $frontendDest -Recurse -Force
Write-Host "前端已复制到: $frontendDest" -ForegroundColor Green

Write-Host "正在清理 node_modules (需要重新安装)..." -ForegroundColor Yellow
$nodeModules = "$frontendDest\node_modules"
if (Test-Path $nodeModules) {
    Remove-Item -Path $nodeModules -Recurse -Force
    Write-Host "已清理 node_modules" -ForegroundColor Green
}

Write-Host ""
Write-Host "=== 部署完成! ===" -ForegroundColor Cyan
Write-Host ""
Write-Host "后续步骤:" -ForegroundColor Yellow
Write-Host "1. 安装 JDK 17 (到 D 盘):" -ForegroundColor White
Write-Host "   winget install Microsoft.OpenJDK.17 --location D:\tools\jdk" -ForegroundColor Gray
Write-Host ""
Write-Host "2. 安装 Maven (到 D 盘):" -ForegroundColor White
Write-Host "   下载 https://maven.apache.org/download.cgi 并解压到 D:\tools\maven" -ForegroundColor Gray
Write-Host ""
Write-Host "3. 设置环境变量:" -ForegroundColor White
Write-Host "   `$env:JAVA_HOME = 'D:\tools\jdk'" -ForegroundColor Gray
Write-Host "   `$env:MAVEN_HOME = 'D:\tools\maven'" -ForegroundColor Gray
Write-Host "   `$env:PATH = " + "`$env:JAVA_HOME + '\bin;' + `$env:MAVEN_HOME + '\bin;' + `$env:PATH" -ForegroundColor Gray
Write-Host ""
Write-Host "4. 启动后端:" -ForegroundColor White
Write-Host "   cd D:\mana\backend" -ForegroundColor Gray
Write-Host "   mvn spring-boot:run" -ForegroundColor Gray
Write-Host ""
Write-Host "5. 启动前端 (新终端):" -ForegroundColor White
Write-Host "   cd D:\mana\frontend" -ForegroundColor Gray
Write-Host "   npm install" -ForegroundColor Gray
Write-Host "   npm run dev" -ForegroundColor Gray
Write-Host ""
Write-Host "6. 访问系统:" -ForegroundColor White
Write-Host "   打开 http://localhost:5173" -ForegroundColor Gray
Write-Host "   账号: admin / 密码: admin123" -ForegroundColor Gray
