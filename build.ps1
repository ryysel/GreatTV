param(
    [string]$JdkHome = $env:JAVA_HOME,
    [string]$BuildTools = "$env:ANDROID_HOME\build-tools\34.0.0",
    [string]$AndroidJar = "$env:ANDROID_HOME\platforms\android-34\android.jar",
    [string]$OutputDirectory = "$PSScriptRoot\dist",
    [string]$Keystore
)
$ErrorActionPreference = 'Stop'
$jdk = (Resolve-Path $JdkHome).Path
$bt = (Resolve-Path $BuildTools).Path
$android = (Resolve-Path $AndroidJar).Path
$app = Join-Path $PSScriptRoot 'app'
$dest = (New-Item -ItemType Directory -Force $OutputDirectory).FullName
$work = Join-Path $dest ('build-' + [guid]::NewGuid().ToString('N'))
$oldHome = $env:JAVA_HOME
$oldPath = $env:PATH
function Check([string]$stage) {
    if ($LASTEXITCODE -ne 0) { throw "$stage failed ($LASTEXITCODE)" }
}
try {
    $env:JAVA_HOME = $jdk
    $env:PATH = "$jdk\bin;$oldPath"
    New-Item -ItemType Directory "$work\gen", "$work\classes", "$work\tests" | Out-Null
    & "$bt\aapt2.exe" compile --dir "$app\res" -o "$work\res.zip"
    Check 'Resource compilation'
    & "$bt\aapt2.exe" link -I $android --manifest "$app\AndroidManifest.xml" --min-sdk-version 28 --target-sdk-version 33 --java "$work\gen" -o "$work\base.apk" "$work\res.zip"
    Check 'Resource linking'
    $sources = Get-ChildItem "$app\src","$work\gen" -Filter '*.java' -Recurse | ForEach-Object {
        '"' + $_.FullName.Replace('\', '/') + '"'
    }
    [IO.File]::WriteAllLines("$work\sources.txt", [string[]]$sources, [Text.UTF8Encoding]::new($false))
    & "$jdk\bin\javac.exe" '-J-Dfile.encoding=UTF-8' -encoding UTF-8 -source 8 -target 8 -Xlint:-options -bootclasspath "$android;$bt\core-lambda-stubs.jar" -d "$work\classes" "@$work\sources.txt"
    Check 'Java compilation'
    & "$jdk\bin\jar.exe" cf "$work\classes.jar" -C "$work\classes" .
    Check 'Class archive'
    & "$bt\d8.bat" --release --min-api 28 --lib $android --output $work "$work\classes.jar"
    Check 'DEX'

    Add-Type -AssemblyName System.IO.Compression.FileSystem
    Add-Type -AssemblyName System.IO.Compression
    $zip = [IO.Compression.ZipFile]::Open("$work\base.apk", 'Update')
    try {
        [IO.Compression.ZipFileExtensions]::CreateEntryFromFile($zip, "$work\classes.dex", 'classes.dex') | Out-Null
        # Use Android asset names even on Windows, where directory separators are backslashes.
        foreach ($file in Get-ChildItem "$app\assets" -File -Recurse) {
            $entry = $file.FullName.Substring($app.Length + 1).Replace('\', '/')
            [IO.Compression.ZipFileExtensions]::CreateEntryFromFile($zip, $file.FullName, $entry, 'NoCompression') | Out-Null
        }
    } finally { $zip.Dispose() }
    & "$bt\zipalign.exe" -f -p 4 "$work\base.apk" "$work\aligned.apk"
    Check 'Alignment'

    $tests = @(Get-ChildItem "$PSScriptRoot\tests\*.java" | ForEach-Object { $_.FullName })
    & "$jdk\bin\javac.exe" -encoding UTF-8 -cp "$work\classes" -d "$work\tests" @tests
    Check 'Test compilation'
    foreach ($test in $tests) {
        $type = [IO.Path]::GetFileNameWithoutExtension($test)
        & "$jdk\bin\java.exe" -cp "$work\tests;$work\classes" "io.github.ryysel.greattv.$type" "$work\aligned.apk"
        Check $type
    }
    if ($Keystore) {
        & "$bt\apksigner.bat" sign --ks $Keystore --v4-signing-enabled false --out "$work\signed.apk" "$work\aligned.apk"
        Check 'APK signing'
        & "$bt\apksigner.bat" verify --verbose "$work\signed.apk"
        Check 'Signature verification'
        Move-Item "$work\signed.apk" "$dest\GreatTV.apk" -Force
        Get-FileHash "$dest\GreatTV.apk" -Algorithm SHA256
    } else {
        Move-Item "$work\aligned.apk" "$dest\GreatTV-unsigned.apk" -Force
        Get-FileHash "$dest\GreatTV-unsigned.apk" -Algorithm SHA256
    }
} finally {
    $env:JAVA_HOME = $oldHome
    $env:PATH = $oldPath
    if (Test-Path -LiteralPath $work) { Remove-Item -LiteralPath $work -Recurse -Force }
}
