# Restore from the most recent backups, then re-insert with proper comma

$base = "C:\Users\CMC BANGLADESH\MyLifeOS\app\src\main\java\com\daksliv\mylifeos"

# Find newest backup for each file and restore
function Restore-LatestBackup($filePath) {
    $dir = Split-Path $filePath -Parent
    $name = Split-Path $filePath -Leaf
    $pattern = "$name.bak_*"
    $bak = Get-ChildItem -Path $dir -Filter $pattern | Sort-Object LastWriteTime -Descending | Select-Object -First 1
    if ($bak) {
        Copy-Item $bak.FullName $filePath -Force
        Write-Host "Restored: $filePath from $($bak.Name)"
    } else {
        Write-Host "NO BACKUP for $filePath"
    }
}

Restore-LatestBackup "$base\ui\dashboard\DashboardScreen.kt"
Restore-LatestBackup "$base\ui\planner\MyDayScreen.kt"

# Now insert onNewCategory, BUT first add a trailing comma to the line above the closing )
function Add-OnNewCategoryFixed {
    param($filePath, $dialogStartLine)
    $lines = Get-Content $filePath
    $startIdx = $dialogStartLine - 1
    if ($lines[$startIdx] -notmatch 'ActivityEditorDialog\(') {
        Write-Host "FAILED: line $dialogStartLine is not ActivityEditorDialog("
        return $false
    }
    # Find closing )
    $depth = 0; $endIdx = -1
    for ($i = $startIdx; $i -lt $lines.Count; $i++) {
        $depth += ($lines[$i].ToCharArray() | Where-Object { $_ -eq '(' }).Count
        $depth -= ($lines[$i].ToCharArray() | Where-Object { $_ -eq ')' }).Count
        if ($depth -eq 0 -and $i -gt $startIdx) { $endIdx = $i; break }
    }
    if ($endIdx -lt 0) { Write-Host "FAILED: closing ) not found"; return $false }
    
    # Find the last non-empty line BEFORE endIdx (this is onSave's closing line)
    $prevIdx = $endIdx - 1
    while ($prevIdx -gt $startIdx -and $lines[$prevIdx].Trim().Length -eq 0) { $prevIdx-- }
    
    # Add a comma to that line if it doesn't already end with one
    if ($lines[$prevIdx].TrimEnd() -notmatch ',$') {
        $lines[$prevIdx] = $lines[$prevIdx].TrimEnd() + ','
        Write-Host "Added trailing comma to line $($prevIdx+1)"
    }
    
    # Recompute endIdx (shouldn't change, but be safe)
    # Insert onNewCategory right before endIdx, with correct indent
    $indent = "            "
    for ($j = $startIdx + 1; $j -lt $endIdx; $j++) {
        if ($lines[$j].Trim().Length -gt 0) {
            $leading = $lines[$j].Length - $lines[$j].TrimStart().Length
            $indent = " " * $leading
            break
        }
    }
    $newArg = "${indent}onNewCategory = { name -> vm.addCategory(name) { } }"
    $newLines = @()
    if ($endIdx -gt 0) { $newLines += $lines[0..($endIdx-1)] }
    $newLines += $newArg
    if ($endIdx -lt $lines.Count) { $newLines += $lines[$endIdx..($lines.Count-1)] }
    [System.IO.File]::WriteAllLines($filePath, $newLines, (New-Object System.Text.UTF8Encoding $false))
    Write-Host "OK: onNewCategory inserted before line $($endIdx+1)"
    return $true
}

# Backup again (fresh state)
$stamp = Get-Date -Format "yyyyMMdd_HHmmss"
Copy-Item "$base\ui\dashboard\DashboardScreen.kt" "$base\ui\dashboard\DashboardScreen.kt.bak_$stamp" -Force
Copy-Item "$base\ui\planner\MyDayScreen.kt" "$base\ui\planner\MyDayScreen.kt.bak_$stamp" -Force
Write-Host "Fresh backups: .bak_$stamp"

# Insert bottom-up (72 before 60 in MyDay)
Add-OnNewCategoryFixed "$base\ui\planner\MyDayScreen.kt" 72
Add-OnNewCategoryFixed "$base\ui\planner\MyDayScreen.kt" 60
Add-OnNewCategoryFixed "$base\ui\dashboard\DashboardScreen.kt" 117

Write-Host ""
Write-Host "========== VERIFY =========="
Write-Host "DashboardScreen.kt lines 123-128:"
$d = Get-Content "$base\ui\dashboard\DashboardScreen.kt"
$d[122..127] | ForEach-Object -Begin { $i=123 } -Process { "{0,3}: {1}" -f $i, $_; $i++ }

Write-Host ""
Write-Host "MyDayScreen.kt lines 63-72:"
$m = Get-Content "$base\ui\planner\MyDayScreen.kt"
$m[62..71] | ForEach-Object -Begin { $i=63 } -Process { "{0,3}: {1}" -f $i, $_; $i++ }