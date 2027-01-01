$ErrorActionPreference='Stop'
Set-Location $PSScriptRoot
gradle installDist
if ($LASTEXITCODE) {throw 'Gradle failed'}
java -cp 'build/install/Nocturne/lib/*' DesktopKt --verify
if ($LASTEXITCODE) {throw 'Checks failed'}
jpackage --type app-image --input build/install/Nocturne/lib --main-jar Nocturne.jar --main-class DesktopKt --name Nocturne --dest build/release --add-modules java.base,java.desktop,java.logging,java.management,jdk.unsupported,java.naming,java.xml,jdk.crypto.ec,jdk.charsets,jdk.localedata
if ($LASTEXITCODE) {throw 'Packaging failed. Use an empty build/release destination.'}
