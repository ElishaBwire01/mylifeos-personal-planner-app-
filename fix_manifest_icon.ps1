$root = "C:\Users\CMC BANGLADESH\MyLifeOS"
$manifestPath = "$root\app\src\main\AndroidManifest.xml"

# 1. Find the most recent manifest backup and restore it
$dir = Split-Path $manifestPath -Parent
$name = Split-Path $manifestPath -Leaf
$bak = Get-ChildItem $dir -Filter "$name.bak_*" | Sort-Object LastWriteTime -Descending | Select-Object -First 1
if (-not $bak) { Write-Host "FATAL: no manifest backup found"; return }
Copy-Item $bak.FullName $manifestPath -Force
Write-Host "Restored manifest from: $($bak.Name)"

# 2. Read manifest as text
$text = [System.IO.File]::ReadAllText($manifestPath)

# 3. Check if android:icon already exists (it won't, after restore from pre-icon backup)
if ($text -match 'android:icon=') {
    Write-Host "Manifest already has android:icon - checking syntax..."
    # If it has the broken `r`n literals, strip them
    if ($text -match '`r`n') {
        $text = $text -replace '`r`n', "`r`n"
        [System.IO.File]::WriteAllText($manifestPath, $text, (New-Object System.Text.UTF8Encoding $false))
        Write-Host "Stripped literal ``r``n sequences"
    }
} else {
    # 4. Insert properly using real newline chars (not escaped)
    $nl = [Environment]::NewLine
    $indent = "        "
    $insert = $nl + $indent + 'android:icon="@mipmap/ic_launcher"' + $nl + $indent + 'android:roundIcon="@mipmap/ic_launcher"'
    # Find <application and insert after it, before the next attribute
    # Match: <application followed by whitespace/newline
    $pattern = '(<application)(\s+)'
    if ($text -match $pattern) {
        $text = [regex]::Replace($text, $pattern, ('$1' + $insert + $nl + $indent), 1)
        [System.IO.File]::WriteAllText($manifestPath, $text, (New-Object System.Text.UTF8Encoding $false))
        Write-Host "Inserted android:icon + android:roundIcon correctly"
    } else {
        Write-Host "FATAL: <application tag not found"
        return
    }
}

# 5. Backup the now-good manifest before any further work
$stamp = Get-Date -Format "yyyyMMdd_HHmmss"
Copy-Item $manifestPath "$manifestPath.bak_$stamp" -Force
Write-Host "New backup: $manifestPath.bak_$stamp"

# 6. VERIFY - show the application block
Write-Host ""
Write-Host "========== MANIFEST APPLICATION BLOCK =========="
$lines = Get-Content $manifestPath
$appIdx = -1
for ($i = 0; $i -lt $lines.Count; $i++) { if ($lines[$i] -match '<application') { $appIdx = $i; break } }
if ($appIdx -ge 0) {
    $endIdx = [Math]::Min($appIdx + 15, $lines.Count - 1)
    for ($i = $appIdx; $i -le $endIdx; $i++) { "{0,3}: {1}" -f ($i+1), $lines[$i] }
}

Write-Host ""
Write-Host "========== ICON REFS =========="
Select-String -Path $manifestPath -Pattern 'android:icon=|android:roundIcon=' | Select-Object LineNumber, Line