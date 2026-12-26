$ErrorActionPreference = 'Stop'
$javac = 'C:\Program Files\Java\jdk-21\bin\javac.exe'
$java  = 'C:\Program Files\Java\jdk-21\bin\java.exe'
$out   = 'desktop\out'

if (Test-Path $out) { Remove-Item $out -Recurse -Force }
New-Item -ItemType Directory -Path $out | Out-Null

$sources = Get-ChildItem -Path 'desktop\src' -Recurse -Filter '*.java' | ForEach-Object { $_.FullName }
& $javac -d $out $sources
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

& $java -cp $out com.familygrid.desktop.FamilyGridDesktopApp
