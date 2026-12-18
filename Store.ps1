param([ValidateSet('Start','Stop')][string]$Action = 'Start')
$ErrorActionPreference = 'Stop'
$project = $PSScriptRoot
$runtime = Join-Path $env:LOCALAPPDATA 'HomeAppliancesStore'
$dbData = Join-Path $runtime 'database'
$tomcat = Join-Path $runtime 'apache-tomcat-10.1.62'
$dbBin = Join-Path $runtime 'mariadb-11.4.14-winx64/bin'
$settingsFile = Join-Path $runtime 'local-settings.json'
$site = 'http://localhost:8081/home-appliances-store/'
$war = Join-Path $project 'dist/home-appliances-store.war'
function Expand-Tool($archive, $exe) {
    if (Test-Path -LiteralPath (Join-Path $runtime $exe)) { return }
    $file = Join-Path $project "_redist/$archive"
    $line = Get-Content -LiteralPath (Join-Path $project '_redist/SHA256.txt') | Where-Object { $_.StartsWith("$archive  ") }
    if (!$line -or ($line -split '  ')[1] -ne (Get-FileHash -LiteralPath $file).Hash) { throw "Archive check failed for $archive" }
    & tar.exe -xf $file -C $runtime
    if ($LASTEXITCODE -ne 0) { throw "Could not extract $archive" }
}
function Get-Listener([int]$port) {
    Get-NetTCPConnection -LocalPort $port -State Listen -ErrorAction SilentlyContinue | Select-Object -First 1
}
function Test-Owned($listener, $marker) {
    if (!$listener) { return $false }
    $process = Get-CimInstance Win32_Process -Filter "ProcessId=$($listener.OwningProcess)"
    if (!$process -or $process.CommandLine.IndexOf($marker,[StringComparison]::OrdinalIgnoreCase) -lt 0) {
        throw "Port $($listener.LocalPort) is in use by another application."
    }
    return $true
}
function Run-Sql([string]$sql) {
    & (Join-Path $dbBin 'mariadb.exe') --no-defaults -h 127.0.0.1 -P 3307 -u root --default-character-set=utf8mb4 --abort-source-on-error -e $sql
    if ($LASTEXITCODE -ne 0) { throw 'Database command failed.' }
}
New-Item -ItemType Directory -Path $runtime -Force | Out-Null
$lockPath = Join-Path $runtime 'launcher.lock'
$lock = [IO.File]::Open($lockPath,'OpenOrCreate','ReadWrite','None')
try {
    $env:JAVA_HOME = Join-Path $runtime 'jdk-17.0.21.1+2'
    $env:CATALINA_HOME = $tomcat
    $env:CATALINA_BASE = $tomcat
    $dbRunning = Test-Owned (Get-Listener 3307) $dbData
    $webRunning = Test-Owned (Get-Listener 8081) $tomcat
    if ($Action -eq 'Stop') {
        if ($webRunning) { & (Join-Path $tomcat 'bin/catalina.bat') stop }
        if ($dbRunning) {
            $env:MYSQL_PWD = (Get-Content $settingsFile -Raw | ConvertFrom-Json).root
            & (Join-Path $dbBin 'mariadb-admin.exe') --no-defaults -h 127.0.0.1 -P 3307 -u root shutdown
            if ($LASTEXITCODE -ne 0) { throw 'Database shutdown failed.' }
        }
        Write-Output 'Store stopped.'
        return
    }
    Expand-Tool 'microsoft-jdk-17-win64.zip' 'jdk-17.0.21.1+2/bin/java.exe'
    Expand-Tool 'apache-tomcat-10.1.62.zip' 'apache-tomcat-10.1.62/bin/bootstrap.jar'
    Expand-Tool 'mariadb-11.4.14-winx64.zip' 'mariadb-11.4.14-winx64/bin/mariadbd.exe'
    if (!(Test-Path $settingsFile)) {
        if (Test-Path "$dbData/mysql") { throw 'Database exists and its local-settings.json is missing.' }
        @{root=[guid]::NewGuid().ToString('N');app=[guid]::NewGuid().ToString('N');shutdown=[guid]::NewGuid().ToString('N')} | ConvertTo-Json | Set-Content $settingsFile
    }
    $settings = Get-Content $settingsFile -Raw | ConvertFrom-Json
    if (!(Test-Path "$dbData/mysql")) {
        & (Join-Path $dbBin 'mariadb-install-db.exe') "--datadir=$dbData" "--password=$($settings.root)" --port=3307
        if ($LASTEXITCODE -ne 0) { throw 'Database initialization failed.' }
    }
    if (!$dbRunning) {
        Start-Process -FilePath (Join-Path $dbBin 'mariadbd.exe') -ArgumentList "--no-defaults --datadir=`"$dbData`" --bind-address=127.0.0.1 --port=3307 --console" -WindowStyle Hidden -RedirectStandardError "$runtime/database-error.log" -RedirectStandardOutput "$runtime/database-out.log"
    }
    $env:MYSQL_PWD = $settings.root
    $ready = $false
    for ($i=0;$i -lt 40;$i++) {
        if (Get-Listener 3307) { $ready = $true; break }
        Start-Sleep -Milliseconds 500
    }
    if (!$ready) { throw "Database failed to start. See $runtime/database-error.log" }
    $marker = Join-Path $dbData 'store-schema-v1.ready'
    if (!(Test-Path $marker)) {
        Run-Sql ('SOURCE ' + (Join-Path $project 'database/schema.sql').Replace('\','/'))
        Run-Sql "CREATE USER IF NOT EXISTS 'store_app'@'127.0.0.1' IDENTIFIED BY '$($settings.app)'; GRANT SELECT, INSERT, UPDATE, DELETE ON home_appliances_store.* TO 'store_app'@'127.0.0.1';"
        New-Item -ItemType File -Path $marker | Out-Null
    }
    Remove-Item Env:MYSQL_PWD
    $env:STORE_DB_URL = 'jdbc:mysql://127.0.0.1:3307/home_appliances_store'
    $env:STORE_UPLOADS_DIR = Join-Path $runtime 'uploads'
    New-Item -ItemType Directory -Path $env:STORE_UPLOADS_DIR -Force | Out-Null
    $env:STORE_UPLOADS_URI = ([uri]($env:STORE_UPLOADS_DIR + [IO.Path]::DirectorySeparatorChar)).AbsoluteUri
    $env:STORE_DB_USER = 'store_app'
    $env:STORE_DB_PASSWORD = $settings.app
    $apps = Join-Path $tomcat 'store-apps'
    New-Item -ItemType Directory -Path $apps -Force | Out-Null
    $deployed = Join-Path $apps 'home-appliances-store.war'
    $buildHash = (Get-FileHash $war).Hash
    $changed = !(Test-Path $deployed) -or ($buildHash -ne (Get-FileHash $deployed).Hash)
    if ($changed) {
        if ($webRunning) { throw 'Stop the store before deploying an updated WAR.' }
        Copy-Item -LiteralPath $war -Destination $deployed -Force
    }
    if (!$webRunning) {
        if (Get-Listener 8006) { throw 'Tomcat shutdown port 8006 is occupied.' }
        $config = Join-Path $tomcat 'conf/server.xml'
        [xml]$xml = Get-Content $config -Raw
        $xml.Server.port = '8006'
        $xml.Server.shutdown = $settings.shutdown
        $connector = $xml.SelectSingleNode('//Service/Connector')
        $connector.SetAttribute('port','8081')
        $connector.SetAttribute('address','127.0.0.1')
        $xml.SelectSingleNode('//Host').SetAttribute('appBase','store-apps')
        $xml.SelectSingleNode('//Host').SetAttribute('workDir', "work/store-$buildHash")
        $xml.Save($config)
        Start-Process -FilePath (Join-Path $tomcat 'bin/catalina.bat') -ArgumentList 'run' -WorkingDirectory $tomcat -WindowStyle Hidden -RedirectStandardOutput "$runtime/tomcat-out.log" -RedirectStandardError "$runtime/tomcat-error.log"
    }
    for ($i=0;$i -lt 45;$i++) {
        try {
            $page = Invoke-WebRequest -Uri ($site + 'api/products') -UseBasicParsing -TimeoutSec 3
            if ($page.StatusCode -eq 200 -and $page.Content.TrimStart().StartsWith('[')) {
                Write-Output "Store is running at $site"
                return
            }
        } catch { }
        Start-Sleep -Milliseconds 750
    }
    throw "Store did not become ready. See $runtime/tomcat-error.log and $tomcat/logs."
} finally {
    $lock.Dispose()
}