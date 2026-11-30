# Fix mojibake in 6 files
$stamp = Get-Date -Format "yyyyMMdd_HHmmss"
$base = "C:\Users\CMC BANGLADESH\MyLifeOS\app\src\main\java\com\daksliv\mylifeos"

$files = @(
    "$base\ui\more\MoreScreen.kt",
    "$base\ui\diary\DiaryScreen.kt",
    "$base\ui\habits\HabitsScreen.kt",
    "$base\data\repository\CalendarRepository.kt",
    "$base\reminders\ReminderReceiver.kt",
    "$base\ui\calendar\CalendarScreen.kt"
)

foreach ($f in $files) {
    if (Test-Path $f) {
        Copy-Item $f "$f.bak_$stamp" -Force
        Write-Host "Backed up: $f"
    }
}

# --- FIX 1: MoreScreen.kt chevron ---
$f = "$base\ui\more\MoreScreen.kt"
$lines = Get-Content $f
for ($i = 0; $i -lt $lines.Count; $i++) {
    if ($lines[$i] -match 'MaterialTheme\.typography\.headlineSmall' -and $lines[$i] -match 'Text\(') {
        if ($lines[$i] -notmatch 'ChevronRight') {
            $indent = $lines[$i].Substring(0, $lines[$i].IndexOf('T'))
            $lines[$i] = $indent + 'Icon(Icons.Default.ChevronRight, contentDescription = null)'
            Write-Host "FIX1 OK: chevron replaced at line $($i+1)"
        }
    }
}
[System.IO.File]::WriteAllLines($f, $lines, (New-Object System.Text.UTF8Encoding $false))

# --- FIX 2-6: mojibake em-dash in strings/comments ---
# Windows-1252 mis-decoding of U+2014 em-dash produces 3 chars: 0xE2 0x80 0x94
# When re-encoded as UTF-8 and shown as latin-1, becomes: a-hat + euro + quote (3 chars)
# We rebuild the byte sequence from code points to avoid console-encoding issues.
$mojiChars = [char]0x00E2 + [char]0x20AC + [char]0x201D   # a-circ, euro, right-double-quote
$mojiChars2 = [char]0x00E2 + [char]0x20AC + [char]0x201C  # a-circ, euro, left-double-quote
$mojiChars3 = [char]0x00E2 + [char]0x20AC + [char]0x2014  # a-circ, euro, em-dash
$unicodeEmDash = '\u2014'  # Kotlin escape, renders as em-dash

function Fix-Dashes($path) {
    if (-not (Test-Path $path)) { Write-Host "SKIP: $path"; return }
    $content = [System.IO.File]::ReadAllText($path)
    $orig = $content
    $content = $content.Replace($mojiChars, $unicodeEmDash)
    $content = $content.Replace($mojiChars2, $unicodeEmDash)
    $content = $content.Replace($mojiChars3, $unicodeEmDash)
    if ($content -ne $orig) {
        [System.IO.File]::WriteAllText($path, $content, (New-Object System.Text.UTF8Encoding $false))
        Write-Host "FIXED: $path"
    } else {
        Write-Host "NO CHANGE: $path"
    }
}

Fix-Dashes "$base\ui\diary\DiaryScreen.kt"
Fix-Dashes "$base\ui\habits\HabitsScreen.kt"
Fix-Dashes "$base\data\repository\CalendarRepository.kt"
Fix-Dashes "$base\reminders\ReminderReceiver.kt"
Fix-Dashes "$base\ui\calendar\CalendarScreen.kt"

# --- VERIFY ---
Write-Host ""
Write-Host "========== VERIFY =========="

Write-Host ""
Write-Host "MoreScreen.kt:"
Select-String -Path "$base\ui\more\MoreScreen.kt" -Pattern 'ChevronRight' | Select-Object LineNumber, Line

Write-Host ""
Write-Host "DiaryScreen.kt (u2014 = Kotlin escape, should render as em-dash):"
Select-String -Path "$base\ui\diary\DiaryScreen.kt" -Pattern 'u2014' | Select-Object LineNumber, Line

Write-Host ""
Write-Host "HabitsScreen.kt:"
Select-String -Path "$base\ui\habits\HabitsScreen.kt" -Pattern 'u2014' | Select-Object LineNumber, Line

Write-Host ""
Write-Host "Checking for any remaining mojibake in the 6 files:"
$bad = 0
foreach ($f in $files) {
    if (Test-Path $f) {
        $txt = [System.IO.File]::ReadAllText($f)
        if ($txt.Contains($mojiChars) -or $txt.Contains($mojiChars2) -or $txt.Contains($mojiChars3)) {
            Write-Host "STILL BAD: $f"
            $bad++
        }
    }
}
if ($bad -eq 0) { Write-Host "CLEAN - no remaining mojibake" }