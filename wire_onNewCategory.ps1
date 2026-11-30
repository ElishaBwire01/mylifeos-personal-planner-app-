# Wire onNewCategory at all 3 ActivityEditorDialog call sites
$stamp = Get-Date -Format "yyyyMMdd_HHmmss"
$base = "C:\Users\CMC BANGLADESH\MyLifeOS\app\src\main\java\com\daksliv\mylifeos"

# Backup
$files = @(
    "$base\ui\dashboard\DashboardScreen.kt",
    "$base\ui\planner\MyDayScreen.kt"
)
foreach ($f in $files) {
    if (Test-Path $f) { Copy-Item $f "$f.bak_$stamp" -Force; Write-Host "Backed up: $f" }
}

# Helper: for a given ActivityEditorDialog call site, find its matching closing ) at the same indent
function Add-OnNewCategoryToCallSite {
    param($filePath, $dialogStartLine)
    # $dialogStartLine is 1-based, the line containing "ActivityEditorDialog("
    $lines = Get-Content $filePath
    $startIdx = $dialogStartLine - 1
    if ($lines[$startIdx] -notmatch 'ActivityEditorDialog\(') {
        Write-Host "FAILED: line $dialogStartLine in $filePath is not ActivityEditorDialog( - got: $($lines[$startIdx])"
        return $false
    }
    # Find the closing ) by counting parens
    $depth = 0
    $endIdx = -1
    for ($i = $startIdx; $i -lt $lines.Count; $i++) {
        $depth += ($lines[$i].ToCharArray() | Where-Object { $_ -eq '(' }).Count
        $depth -= ($lines[$i].ToCharArray() | Where-Object { $_ -eq ')' }).Count
        if ($depth -eq 0 -and $i -gt $startIdx) { $endIdx = $i; break }
    }
    if ($endIdx -lt 0) {
        Write-Host "FAILED: closing ) for dialog at line $dialogStartLine not found"
        return $false
    }
    # The closing line is $lines[$endIdx], typically "    )" or ")"
    # Insert our new arg BEFORE the closing line, matching the indentation of existing args
    # Determine indent from the first arg line (startIdx+1)
    $indent = "            "
    for ($j = $startIdx + 1; $j -lt $endIdx; $j++) {
        if ($lines[$j].Trim().Length -gt 0) {
            $leading = $lines[$j].Length - $lines[$j].TrimStart().Length
            $indent = " " * $leading
            break
        }
    }
    $newArg = "${indent}onNewCategory = { name -> vm.addCategory(name) { } },"
    # Insert at endIdx (before the closing paren line)
    $newLines = @()
    if ($endIdx -gt 0) { $newLines += $lines[0..($endIdx-1)] }
    $newLines += $newArg
    if ($endIdx -lt $lines.Count) { $newLines += $lines[$endIdx..($lines.Count-1)] }
    [System.IO.File]::WriteAllLines($filePath, $newLines, (New-Object System.Text.UTF8Encoding $false))
    Write-Host "OK: inserted onNewCategory at line $($endIdx+1) in $filePath"
    return $true
}

# Process each file. Because inserts SHIFT line numbers, process bottom-up within each file.
# Dashboard: 1 call site at line 117
Add-OnNewCategoryToCallSite "$base\ui\dashboard\DashboardScreen.kt" 117

# MyDay: 2 call sites at lines 60 and 72 -- process 72 first so 60 stays at 60
Add-OnNewCategoryToCallSite "$base\ui\planner\MyDayScreen.kt" 72
Add-OnNewCategoryToCallSite "$base\ui\planner\MyDayScreen.kt" 60

# VERIFY
Write-Host ""
Write-Host "========== VERIFY =========="
Write-Host ""
Write-Host "DashboardScreen.kt:"
Select-String -Path "$base\ui\dashboard\DashboardScreen.kt" -Pattern 'onNewCategory' | Select-Object LineNumber, Line
Write-Host ""
Write-Host "MyDayScreen.kt:"
Select-String -Path "$base\ui\planner\MyDayScreen.kt" -Pattern 'onNewCategory' | Select-Object LineNumber, Line
Write-Host ""
Write-Host "Count check - should be 3 total:"
$c = @()
$c += Select-String -Path "$base\ui\dashboard\DashboardScreen.kt" -Pattern 'onNewCategory ='
$c += Select-String -Path "$base\ui\planner\MyDayScreen.kt" -Pattern 'onNewCategory ='
Write-Host "Total: $($c.Count) (expected 3)"