#requires -Version 5.1
# Запуск существующей службы PostgreSQL и приложения на Windows.
$ErrorActionPreference = 'Stop'
Set-StrictMode -Version Latest

function Read-Password([string] $Prompt) {
    $secure = Read-Host $Prompt -AsSecureString
    return [System.Net.NetworkCredential]::new('', $secure).Password
}

try {
    if ($env:OS -ne 'Windows_NT') { throw 'Этот скрипт предназначен для Windows.' }
    Set-Location -LiteralPath $PSScriptRoot
    if ($env:JAVA_HOME) { $env:Path = "$(Join-Path $env:JAVA_HOME 'bin');$env:Path" }
    $java = Get-Command java.exe -ErrorAction Stop
    $maven = Get-Command mvn.cmd -ErrorAction Stop
    $version = & $java.Source --version
    if ($LASTEXITCODE -ne 0 -or ($version -join "`n") -notmatch '(?m)^(openjdk|java) 21[. ]') {
        throw 'Требуется JDK 21. Проверьте JAVA_HOME и PATH.'
    }

    $pgPort = 5432
    if ($env:PG_PORT) { $pgPort = [int] $env:PG_PORT }
    $appPort = 8080
    if ($env:SERVER_PORT) { $appPort = [int] $env:SERVER_PORT }
    if ($pgPort -lt 1 -or $pgPort -gt 65535 -or $appPort -lt 1 -or $appPort -gt 65535) {
        throw 'PG_PORT и SERVER_PORT должны быть от 1 до 65535.'
    }
    if (Get-NetTCPConnection -State Listen -LocalPort $appPort -ErrorAction SilentlyContinue) {
        throw "Порт $appPort занят. Задайте свободный порт: `$env:SERVER_PORT = '8081'"
    }
    if (-not $env:DB_URL) { $env:DB_URL = "jdbc:postgresql://127.0.0.1:$pgPort/farm_system" }
    if ($env:DB_URL -notmatch "^jdbc:postgresql://(127\.0\.0\.1|localhost):$pgPort/[^/?]+$") {
        throw 'Быстрый запуск поддерживает локальный DB_URL с портом PG_PORT без дополнительных параметров.'
    }

    $ready = $null
    if ($env:PG_BIN) {
        $ready = Join-Path $env:PG_BIN 'pg_isready.exe'
        if (-not (Test-Path -LiteralPath $ready -PathType Leaf)) { throw 'В PG_BIN нет pg_isready.exe.' }
    } else {
        $command = Get-Command pg_isready.exe -ErrorAction SilentlyContinue
        if ($command) { $ready = $command.Source }
        else {
            $candidates = @(Get-ChildItem -Path "$env:ProgramFiles\PostgreSQL\*\bin\pg_isready.exe" -ErrorAction SilentlyContinue)
            if ($candidates.Count -ne 1) { throw 'Добавьте PostgreSQL bin в PATH или задайте PG_BIN.' }
            $ready = $candidates[0].FullName
        }
    }
    & $ready -q -h 127.0.0.1 -p $pgPort
    if ($LASTEXITCODE -ne 0) {
        if ($env:PG_SERVICE) { $services = @(Get-Service -Name $env:PG_SERVICE) }
        else { $services = @(Get-Service -Name 'postgresql*' -ErrorAction SilentlyContinue) }
        if ($services.Count -ne 1) {
            throw 'Не найдена единственная служба PostgreSQL. Укажите её имя в PG_SERVICE.'
        }
        $service = $services[0]
        if ($service.Status -ne 'Running') {
            try { Start-Service -Name $service.Name }
            catch { throw "Не удалось запустить службу $($service.Name). Запустите PowerShell от администратора. $($_.Exception.Message)" }
        }
        $available = $false
        for ($i = 0; $i -lt 30; $i++) {
            & $ready -q -h 127.0.0.1 -p $pgPort
            if ($LASTEXITCODE -eq 0) { $available = $true; break }
            Start-Sleep -Seconds 1
        }
        if (-not $available) { throw "PostgreSQL не отвечает на порту $pgPort. Проверьте PG_SERVICE и PG_PORT." }
    }

    if (-not $env:DB_USERNAME) { $env:DB_USERNAME = 'farm_app' }
    if (-not (Test-Path Env:DB_PASSWORD)) { $env:DB_PASSWORD = Read-Password 'Пароль PostgreSQL' }
    if (-not $env:ADMIN_EMAIL) { $env:ADMIN_EMAIL = 'admin@farm.local' }
    if (-not $env:ADMIN_FULL_NAME) { $env:ADMIN_FULL_NAME = 'Администратор' }
    if (-not $env:ADMIN_PASSWORD) { $env:ADMIN_PASSWORD = Read-Password 'Пароль администратора приложения' }
    $env:SERVER_PORT = [string] $appPort
    Write-Host "Приложение: http://localhost:$appPort/login"
    Write-Host 'Остановка приложения: Ctrl+C. Служба PostgreSQL останется запущенной.'
    & $maven.Source spring-boot:run
    if ($LASTEXITCODE -ne 0) { throw "Приложение завершилось с кодом $LASTEXITCODE. Проверьте сообщения Maven выше." }
} catch {
    Write-Host $_.Exception.Message -ForegroundColor Red
    exit 1
}
