param(
    [Parameter(Mandatory)] [string] $SourceHtml,
    [Parameter(Mandatory)] [string] $AndroidJar,
    [Parameter(Mandatory)] [string] $BuildTools,
    [Parameter(Mandatory)] [string] $OutputApk
)

$ErrorActionPreference = 'Stop'

function Invoke-BuildTool {
    param([string] $Executable, [string[]] $ToolArguments)

    & $Executable @ToolArguments
    if ($LASTEXITCODE -ne 0) {
        throw "$Executable returned exit code $LASTEXITCODE."
    }
}

$appProject = $PSScriptRoot
$build = Join-Path $appProject 'build'
$assets = Join-Path $build 'assets'
$classes = Join-Path $build 'classes'
$dex = Join-Path $build 'dex'
New-Item -ItemType Directory -Force -Path $assets, $classes, $dex | Out-Null
Copy-Item -LiteralPath $SourceHtml -Destination (Join-Path $assets 'CTFL-practice.html') -Force

$aapt2 = Join-Path $BuildTools 'aapt2.exe'
$resources = Join-Path $build 'resources.zip'
$unsignedApk = Join-Path $build 'unsigned.apk'
$alignedApk = Join-Path $build 'aligned.apk'
$manifest = Join-Path $appProject 'AndroidManifest.xml'
$sources = @(Get-ChildItem -LiteralPath (Join-Path $appProject 'src/org/personal/ctflpractice') -Filter '*.java' | ForEach-Object FullName)
$res = Join-Path $appProject 'res'

Invoke-BuildTool $aapt2 @('compile', '--dir', $res, '-o', $resources)
Invoke-BuildTool $aapt2 @('link', '-o', $unsignedApk, '-I', $AndroidJar, '--manifest', $manifest, '-A', $assets, $resources)
Invoke-BuildTool 'javac.exe' (@('-source', '8', '-target', '8', '-bootclasspath', $AndroidJar, '-d', $classes) + $sources)
$classArchive = Join-Path $build 'classes.jar'
Invoke-BuildTool 'jar.exe' @('cf', $classArchive, '-C', $classes, '.')
Invoke-BuildTool (Join-Path $BuildTools 'd8.bat') @('--min-api', '26', '--lib', $AndroidJar, '--output', $dex, $classArchive)
Invoke-BuildTool 'jar.exe' @('uf', $unsignedApk, '-C', $dex, 'classes.dex')
Invoke-BuildTool (Join-Path $BuildTools 'zipalign.exe') @('-f', '4', $unsignedApk, $alignedApk)

$keyStore = Join-Path $build 'ctfl-local-debug.jks'
if (-not (Test-Path -LiteralPath $keyStore)) {
    Invoke-BuildTool 'keytool.exe' @('-genkeypair', '-keystore', $keyStore, '-storetype', 'JKS',
        '-storepass', 'android', '-keypass', 'android', '-alias', 'ctfl-local', '-keyalg', 'RSA',
        '-keysize', '2048', '-dname', 'CN=CTFL Local Development', '-validity', '10000')
}

$apkSigner = Join-Path $BuildTools 'apksigner.bat'
Invoke-BuildTool $apkSigner @('sign', '--ks', $keyStore, '--ks-key-alias', 'ctfl-local',
    '--ks-pass', 'pass:android', '--key-pass', 'pass:android', '--out', $OutputApk, $alignedApk)
Invoke-BuildTool $apkSigner @('verify', '--verbose', $OutputApk)
