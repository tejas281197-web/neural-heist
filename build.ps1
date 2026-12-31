param([string]$lib='C:\Gradle\gradle-9.6.1\lib')
$ErrorActionPreference='Stop'
Set-Location $PSScriptRoot
$std='kotlin-stdlib-2.3.21.jar'
$cp=($std,'kotlin-compiler-embeddable-2.3.21.jar','kotlin-reflect-2.3.21.jar','kotlin-script-runtime-2.3.21.jar','kotlinx-coroutines-core-jvm-1.10.2.jar','annotations-24.0.1.jar' | ForEach-Object {Join-Path $lib $_}) -join ';'
$std=Join-Path $lib $std
$classes=New-Item -ItemType Directory -Path (Join-Path $env:TEMP ([guid]::NewGuid().ToString()))
java -cp $cp org.jetbrains.kotlin.cli.jvm.K2JVMCompiler -no-stdlib -no-reflect -cp $std -jvm-target 17 -d $classes.FullName Routes.kt
if ($LASTEXITCODE) {throw 'Compilation failed'}
java -cp "$($classes.FullName);$std" RoutesKt
if ($LASTEXITCODE) {throw "Generator failed"}
node test.cjs
