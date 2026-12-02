param([string]$JavaHome = $env:JAVA_HOME)
$ErrorActionPreference = 'Stop'
$repo = Split-Path $PSScriptRoot -Parent
$java = Join-Path $JavaHome 'bin/java.exe'
if (!(Test-Path $java)) { throw 'Supply -JavaHome pointing to JDK 26 or newer.' }
$jar = Join-Path $repo 'backend/target/task-0.0.1-SNAPSHOT.jar'
if (!(Test-Path $jar)) { throw 'Build backend with Maven package first.' }
$out = Join-Path $repo 'measurement-results'
New-Item -ItemType Directory -Force $out | Out-Null
$probe = [Net.Sockets.TcpListener]::new([Net.IPAddress]::Loopback,0)
$probe.Start(); $port=$probe.LocalEndpoint.Port; $probe.Stop()
$url="http://127.0.0.1:$port/api/v1/tasks"
$process=$null
function Count-Tasks {
    $response=Invoke-WebRequest -UseBasicParsing -Uri $url -TimeoutSec 5
    $items=ConvertFrom-Json -InputObject $response.Content
    if($null -eq $items){return 0}
    return $items.Count
}
function Start-Fixture([string]$label) {
    $arguments=@('-jar',('"'+$jar+'"'),'--server.address=127.0.0.1',"--server.port=$port",'--spring.datasource.url=jdbc:h2:mem:todo_restart_evidence','--spring.jpa.hibernate.ddl-auto=create-drop')
    $p=Start-Process -FilePath $java -ArgumentList $arguments -WindowStyle Hidden -PassThru -RedirectStandardOutput (Join-Path $out "$label.stdout.log") -RedirectStandardError (Join-Path $out "$label.stderr.log")
    try {
        $deadline=[DateTime]::UtcNow.AddSeconds(45)
        while([DateTime]::UtcNow -lt $deadline) {
            if($p.HasExited) { throw 'Fixture server exited before readiness.' }
            try { Invoke-RestMethod -Uri $url -TimeoutSec 2 | Out-Null; return $p } catch { Start-Sleep -Milliseconds 200 }
        }
        throw 'Fixture server readiness timed out.'
    } catch { if(!$p.HasExited){Stop-Process -Id $p.Id -Force};throw }
}
try {
    $process=Start-Fixture 'before-restart'
    $initial=Count-Tasks
    $created=Invoke-WebRequest -UseBasicParsing -Uri $url -Method Post -ContentType 'application/json' -Body '{"title":"Restart fixture","description":"Fictional","dueDate":"2026-12-15","priority":"LOW"}'
    $before=Count-Tasks
    Stop-Process -Id $process.Id -Force; $process.WaitForExit(); $process=$null
    $process=Start-Fixture 'after-restart'
    $after=Count-Tasks
    $passed=$initial -eq 0 -and $created.StatusCode -eq 201 -and $before -eq 1 -and $after -eq 0
    [ordered]@{schemaVersion=1;utc=[DateTime]::UtcNow.ToString('o');layer='real loopback HTTP, two separate jar JVM processes';initialTasks=$initial;createHttpStatus=[int]$created.StatusCode;tasksBeforeRestart=$before;tasksAfterRestart=$after;passed=$passed;database='same named in-memory H2 URL in each JVM';limitations=@('Only harness-created fixture processes are stopped. Abrupt Stop-Process, not graceful shutdown.','Confirms in-memory lifetime, not durable storage or browser refresh behavior.','Port is dynamically selected with a small allocation race; no Docker/browser verification.')} | ConvertTo-Json -Depth 8 | Set-Content -Encoding UTF8 (Join-Path $out 'restart-evidence.json')
    if(!$passed){throw 'Storage boundary check failed; inspect saved result.'}
    Write-Output "Storage boundary passed: $before task before restart, $after after."
} finally {if($null -ne $process -and !$process.HasExited){Stop-Process -Id $process.Id -Force; $process.WaitForExit()}}
