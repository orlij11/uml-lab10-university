$ErrorActionPreference = 'Stop'
Set-Location -LiteralPath $PSScriptRoot
$env:PYTHONIOENCODING = 'utf-8'
python generate.py
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
New-Item -ItemType Directory -Force 'build' | Out-Null
$sources = @(Get-ChildItem -LiteralPath 'src/uis' -Filter '*.java' -File | ForEach-Object FullName)
Write-Host '> javac --release 17 -encoding UTF-8 -parameters -d build <Java sources>'
javac --release 17 -encoding UTF-8 -parameters -d build @sources
$code = $LASTEXITCODE
Write-Host "javac exit code: $code"
if ($code -ne 0) { exit $code }
Write-Host '> java -cp build uis.ConsoleApp demo.txt'
java -cp build uis.ConsoleApp demo.txt
$code = $LASTEXITCODE
Write-Host "java exit code: $code"
if ($code -ne 0) { exit $code }
Write-Host '> python reverse.py'
python reverse.py
exit $LASTEXITCODE
