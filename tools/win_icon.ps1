# NEW, PORT-ONLY (build tool, 2026-11-30). Windows icon for the PC .exe, from the original 2012 launcher PNG.
#   -Ico <file>  writes a multi-size .ico (16..72 px, PNG entries) for jpackage --icon (Explorer / file icon).
#   -Exe <file>  adds the same images to the .exe as the icon group "GLFW_ICON": GLFW registers its window class with
#                LoadImage(GetModuleHandle(NULL), "GLFW_ICON") and falls back to the generic IDI_APPLICATION
#                placeholder, which the Windows 11 taskbar showed for the game window (jpackage's own icon resource
#                has a numeric id, so GLFW never found it).
# Uses only the Win32 resource API (BeginUpdateResource / UpdateResource / EndUpdateResource); nothing is downloaded.
param([Parameter(Mandatory = $true)][string]$Png, [string]$Ico, [string]$Exe)
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Drawing
Add-Type @'
using System; using System.Runtime.InteropServices;
public static class Res {
    [DllImport("kernel32.dll", SetLastError = true, CharSet = CharSet.Unicode)]
    public static extern IntPtr BeginUpdateResource(string file, bool deleteExisting);
    [DllImport("kernel32.dll", SetLastError = true, CharSet = CharSet.Unicode)]
    public static extern bool UpdateResource(IntPtr h, IntPtr type, IntPtr name, ushort lang, byte[] data, uint size);
    [DllImport("kernel32.dll", SetLastError = true, CharSet = CharSet.Unicode)]
    public static extern bool UpdateResource(IntPtr h, IntPtr type, string name, ushort lang, byte[] data, uint size);
    [DllImport("kernel32.dll", SetLastError = true)]
    public static extern bool EndUpdateResource(IntPtr h, bool discard);
}
'@

$sizes = 16, 20, 24, 32, 40, 48, 64, 72
$src = [System.Drawing.Image]::FromFile((Resolve-Path $Png))
$images = foreach ($s in $sizes) {
    if ($s -eq $src.Width -and $s -eq $src.Height) { , [System.IO.File]::ReadAllBytes((Resolve-Path $Png)); continue }
    $bmp = New-Object System.Drawing.Bitmap $s, $s, ([System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    $g.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
    $g.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::HighQuality
    $g.DrawImage($src, 0, 0, $s, $s)
    $g.Dispose()
    $ms = New-Object System.IO.MemoryStream
    $bmp.Save($ms, [System.Drawing.Imaging.ImageFormat]::Png)
    $bmp.Dispose()
    , $ms.ToArray()
}
$src.Dispose()

function Write-Entry([System.IO.BinaryWriter]$w, [int]$s, [int]$len) {
    $w.Write([byte]($s % 256)); $w.Write([byte]($s % 256)); $w.Write([byte]0); $w.Write([byte]0)
    $w.Write([uint16]1); $w.Write([uint16]32); $w.Write([uint32]$len)
}

if ($Ico) {
    $ms = New-Object System.IO.MemoryStream; $w = New-Object System.IO.BinaryWriter $ms
    $w.Write([uint16]0); $w.Write([uint16]1); $w.Write([uint16]$sizes.Count)
    $offset = 6 + 16 * $sizes.Count
    for ($i = 0; $i -lt $sizes.Count; $i++) { Write-Entry $w $sizes[$i] $images[$i].Length; $w.Write([uint32]$offset); $offset += $images[$i].Length }
    foreach ($img in $images) { $w.Write($img) }
    $w.Flush(); New-Item -ItemType Directory -Force (Split-Path $Ico) | Out-Null
    [System.IO.File]::WriteAllBytes($Ico, $ms.ToArray())
    "icon file: $Ico ($($sizes.Count) sizes)"
}

if ($Exe) {
    $f = Get-Item $Exe; $ro = $f.IsReadOnly; $f.IsReadOnly = $false
    $h = [Res]::BeginUpdateResource($f.FullName, $false)
    if ($h -eq [IntPtr]::Zero) { throw "BeginUpdateResource failed: $([Runtime.InteropServices.Marshal]::GetLastWin32Error())" }
    $grp = New-Object System.IO.MemoryStream; $w = New-Object System.IO.BinaryWriter $grp
    $w.Write([uint16]0); $w.Write([uint16]1); $w.Write([uint16]$sizes.Count)
    for ($i = 0; $i -lt $sizes.Count; $i++) {
        $id = 7001 + $i
        if (-not [Res]::UpdateResource($h, [IntPtr]3, [IntPtr]$id, 0, $images[$i], [uint32]$images[$i].Length)) { throw "RT_ICON $id failed" }
        Write-Entry $w $sizes[$i] $images[$i].Length; $w.Write([uint16]$id)
    }
    $w.Flush(); $g = $grp.ToArray()
    if (-not [Res]::UpdateResource($h, [IntPtr]14, 'GLFW_ICON', 0, $g, [uint32]$g.Length)) { throw 'RT_GROUP_ICON GLFW_ICON failed' }
    if (-not [Res]::EndUpdateResource($h, $false)) { throw "EndUpdateResource failed: $([Runtime.InteropServices.Marshal]::GetLastWin32Error())" }
    $f.IsReadOnly = $ro
    "GLFW_ICON added to $($f.FullName)"
}
