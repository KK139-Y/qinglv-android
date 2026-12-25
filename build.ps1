$ErrorActionPreference = 'Stop'

# Rebuild QingLv ledger APK from the existing source tree (same manual chain as v1.0.0)
$root = "C:\Users\Administrator\.gemini\antigravity\scratch\qinglv-android"
$build = "$root\build"
$sdk = "D:\adt-bundle-64位\adt-bundle-windows-x86_64-20140702\sdk"
$bt = "$sdk\build-tools\36.0.0"
$androidJar = "$sdk\platforms\android-36\android.jar"
$jdk = "C:\Program Files\Eclipse Adoptium\jdk-21.0.11.10-hotspot\bin"
$ks = "$root\qinglv.keystore"
$versionName = "2.4.0"
$outApk = "$build\QingLv-$versionName.apk"

foreach ($d in "$build\compiled", "$build\gen", "$build\obj", "$build\dex") {
  if (Test-Path $d) { Remove-Item -Recurse -Force $d }
  New-Item -ItemType Directory -Force -Path $d | Out-Null
}
if (Test-Path "$build\unsigned.apk") { Remove-Item -Force "$build\unsigned.apk" }
if (Test-Path "$build\aligned.apk") { Remove-Item -Force "$build\aligned.apk" }

Write-Host "[1/6] aapt2 compile..."
& "$bt\aapt2.exe" compile --dir "$root\res" -o "$build\compiled\res.zip"
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

Write-Host "[2/6] aapt2 link..."
& "$bt\aapt2.exe" link -o "$build\unsigned.apk" -I $androidJar --manifest "$root\AndroidManifest.xml" -A "$root\assets" --java "$build\gen" "$build\compiled\res.zip" --auto-add-overlay
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

Write-Host "[3/6] javac..."
$javaFiles = @(Get-ChildItem "$build\gen" -Recurse -Filter "*.java" | ForEach-Object { $_.FullName }) + @(Get-ChildItem "$root\src" -Recurse -Filter "*.java" | ForEach-Object { $_.FullName })
& "$jdk\javac.exe" -source 1.8 -target 1.8 -encoding UTF-8 -cp $androidJar -d "$build\obj" $javaFiles 2>&1 | Where-Object { $_ -notmatch 'bootstrap class path|source value 8|target value 8|deprecat' }
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

Write-Host "[4/6] d8..."
$classFiles = Get-ChildItem "$build\obj" -Recurse -Filter "*.class" | ForEach-Object { $_.FullName }
& "$bt\d8.bat" --lib $androidJar --output "$build\dex" $classFiles
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

Write-Host "[5/6] add classes.dex + zipalign..."
Add-Type -AssemblyName System.IO.Compression.FileSystem
$zip = [System.IO.Compression.ZipFile]::Open("$build\unsigned.apk", [System.IO.Compression.ZipArchiveMode]::Update)
$existing = $zip.GetEntry("classes.dex")
if ($existing) { $existing.Delete() }
[System.IO.Compression.ZipFileExtensions]::CreateEntryFromFile($zip, "$build\dex\classes.dex", "classes.dex", [System.IO.Compression.CompressionLevel]::Optimal) | Out-Null
$zip.Dispose()

& "$bt\zipalign.exe" -f -p 4 "$build\unsigned.apk" "$build\aligned.apk"
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

Write-Host "[6/6] sign + verify..."
# Signing password is never committed: prefer env QINGLV_KS_PASS, else local untracked keystore.pass (one line)
$ksPass = $env:QINGLV_KS_PASS
if (-not $ksPass -and (Test-Path "$root\keystore.pass")) { $ksPass = (Get-Content "$root\keystore.pass" -Raw).Trim() }
if (-not $ksPass) { Write-Host "[ERR] missing signing password: set env QINGLV_KS_PASS or create keystore.pass in project root"; exit 1 }
& "$bt\apksigner.bat" sign --ks $ks --ks-key-alias qinglv --ks-pass "pass:$ksPass" --key-pass "pass:$ksPass" --out $outApk "$build\aligned.apk"
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

& "$bt\apksigner.bat" verify --verbose $outApk
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

Write-Host "[OK] built: $outApk"
Get-Item $outApk | Select-Object FullName, Length, LastWriteTime | Format-List
