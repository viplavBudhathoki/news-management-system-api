@echo off
setlocal
if not exist "%JAVA_HOME%\bin\java.exe" (
  if exist "C:\Program Files\Eclipse Adoptium\jdk-25.0.3.9-hotspot\bin\java.exe" (
    set "JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-25.0.3.9-hotspot"
  )
)
set "MVN_CMD=C:\Users\user\.m2\wrapper\dists\apache-maven-3.9.16\0daed3be3ebd1c706f0e69e8b07c6b73f5cc4ea3dfce72a8d0ec2e849ca2ddb0\bin\mvn.cmd"
cd /d "%~dp0"
if exist "%MVN_CMD%" (
  call "%MVN_CMD%" spring-boot:run
) else (
  mvn spring-boot:run
)
