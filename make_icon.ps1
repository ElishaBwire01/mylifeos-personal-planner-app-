# Generate launcher icon from FB_IMG_1743920823475.jpg
# Tunable crop: change these and rerun if the face is not centered

$CropZoom    = 0.60   # 0.40 = very zoomed in, 0.70 = barely zoomed, 1.0 = whole image
$CropCenterX = 0.50   # 0.5 = center horizontally. Lower = crop moves left, higher = right.
$CropCenterY = 0.35   # 0.35 = upper-center (typical for face). Lower = higher up, higher = lower down.

Add-Type -AssemblyName System.Drawing

$root   = "C:\Users\CMC BANGLADESH\MyLifeOS"
$res    = "$root\app\src\main\res"
$srcImg = "$root\FB_IMG_1743920823475.jpg"
$stamp  = Get-Date -Format "yyyyMMdd_HHmmss"

# --- 0. Backup manifest ---
$manifestPath = "$root\app\src\main\AndroidManifest.xml"
Copy-Item $manifestPath "$manifestPath.bak_$stamp" -Force
Write-Host "Backed up manifest: $manifestPath.bak_$stamp"

# --- 1. Create folders ---
$folders = @(
    "$res\mipmap-mdpi",
    "$res\mipmap-hdpi",
    "$res\mipmap-xhdpi",
    "$res\mipmap-xxhdpi",
    "$res\mipmap-xxxhdpi",
    "$res\mipmap-anydpi-v26",
    "$res\drawable",
    "$res\values"
)
foreach ($f in $folders) {
    if (-not (Test-Path $f)) { New-Item -ItemType Directory -Path $f -Force | Out-Null; Write-Host "Created: $f" }
    else { Write-Host "Exists:  $f" }
}

# --- 2. Load source image ---
if (-not (Test-Path $srcImg)) { Write-Host "FATAL: source image not found: $srcImg"; return }
$src = [System.Drawing.Image]::FromFile($srcImg)
Write-Host "Source: $($src.Width) x $($src.Height)"

# --- 3. Compute square crop rect ---
$shortSide = [Math]::Min($src.Width, $src.Height)
$cropSize  = [int]($shortSide * $CropZoom)
$cropX = [int](($src.Width  * $CropCenterX) - ($cropSize / 2))
$cropY = [int](($src.Height * $CropCenterY) - ($cropSize / 2))
# Clamp so crop stays in bounds
if ($cropX -lt 0) { $cropX = 0 }
if ($cropY -lt 0) { $cropY = 0 }
if (($cropX + $cropSize) -gt $src.Width)  { $cropX = $src.Width  - $cropSize }
if (($cropY + $cropSize) -gt $src.Height) { $cropY = $src.Height - $cropSize }
Write-Host "Crop rect: X=$cropX Y=$cropY Size=$cropSize (zoom=$CropZoom centerX=$CropCenterX centerY=$CropCenterY)"

# --- 4. Helper: render a resized PNG from the crop, with optional inset for adaptive foreground ---
function Save-IconPng {
    param($outPath, $targetSize, $insetPercent = 0)
    # insetPercent shrinks the crop inside the canvas (for adaptive icon safe zone, 0.15 = 15% inset)
    $canvas = New-Object System.Drawing.Bitmap $targetSize, $targetSize
    $g = [System.Drawing.Graphics]::FromImage($canvas)
    $g.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
    $g.PixelOffsetMode   = [System.Drawing.Drawing2D.PixelOffsetMode]::HighQuality
    $g.SmoothingMode     = [System.Drawing.Drawing2D.SmoothingMode]::HighQuality
    # Transparent background
    $g.Clear([System.Drawing.Color]::Transparent)
    $drawSize = [int]($targetSize * (1 - $insetPercent))
    $offset   = [int](($targetSize - $drawSize) / 2)
    $srcRect  = New-Object System.Drawing.Rectangle $cropX, $cropY, $cropSize, $cropSize
    $dstRect  = New-Object System.Drawing.Rectangle $offset, $offset, $drawSize, $drawSize
    $g.DrawImage($src, $dstRect, $srcRect, [System.Drawing.GraphicsUnit]::Pixel)
    $g.Dispose()
    $canvas.Save($outPath, [System.Drawing.Imaging.ImageFormat]::Png)
    $canvas.Dispose()
    Write-Host "  wrote $outPath ($targetSize x $targetSize, inset=$insetPercent)"
}

# --- 5. Write legacy mipmap PNGs (48/72/96/144/192) ---
Save-IconPng "$res\mipmap-mdpi\ic_launcher.png"    48
Save-IconPng "$res\mipmap-hdpi\ic_launcher.png"    72
Save-IconPng "$res\mipmap-xhdpi\ic_launcher.png"   96
Save-IconPng "$res\mipmap-xxhdpi\ic_launcher.png" 144
Save-IconPng "$res\mipmap-xxxhdpi\ic_launcher.png" 192

# --- 6. Adaptive foreground (108dp canvas, with 15% inset so launcher mask doesn't crop face) ---
Save-IconPng "$res\drawable\ic_launcher_foreground.png" 432 0.15
# 432 = 108dp * 4 (xxxhdpi density factor for adaptive icon)

# --- 7. Store icon (512x512, no inset) ---
Save-IconPng "$root\ic_launcher_512.png" 512

# --- 8. Adaptive icon XML ---
$adaptiveXml = @"
<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@color/ic_launcher_background" />
    <foreground android:drawable="@drawable/ic_launcher_foreground" />
</adaptive-icon>
"@
[System.IO.File]::WriteAllText("$res\mipmap-anydpi-v26\ic_launcher.xml", $adaptiveXml, (New-Object System.Text.UTF8Encoding $false))
Write-Host "  wrote mipmap-anydpi-v26\ic_launcher.xml"

# --- 9. Background color ---
$colorsXml = @"
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="ic_launcher_background">#1E3A5F</color>
</resources>
"@
[System.IO.File]::WriteAllText("$res\values\ic_launcher_background.xml", $colorsXml, (New-Object System.Text.UTF8Encoding $false))
Write-Host "  wrote values\ic_launcher_background.xml"

# --- 10. Add android:icon + android:roundIcon to <application> ---
$mtext = Get-Content $manifestPath -Raw
if ($mtext -match 'android:icon=') {
    Write-Host "Manifest already has android:icon - leaving as-is"
} else {
    # Insert right after <application
    $mtext = $mtext -replace '(<application\s)', '`$1`r`n        android:icon="@mipmap/ic_launcher"`r`n        android:roundIcon="@mipmap/ic_launcher"`r`n'
    [System.IO.File]::WriteAllText($manifestPath, $mtext, (New-Object System.Text.UTF8Encoding $false))
    Write-Host "  added android:icon + android:roundIcon to <application>"
}

$src.Dispose()

# --- VERIFY ---
Write-Host ""
Write-Host "========== VERIFY =========="
Write-Host ""
Write-Host "mipmap files:"
Get-ChildItem "$res\mipmap-*" -Recurse -File | Select-Object FullName, Length
Write-Host ""
Write-Host "adaptive foreground + background:"
Get-Item "$res\drawable\ic_launcher_foreground.png" | Select-Object FullName, Length
Get-Item "$res\values\ic_launcher_background.xml" | Select-Object FullName, Length
Write-Host ""
Write-Host "manifest icon refs:"
Select-String -Path $manifestPath -Pattern "android:icon|android:roundIcon"
Write-Host ""
Write-Host "DONE. If the face is off-center or too zoomed, edit CropZoom/CropCenterX/CropCenterY at top and rerun."