@echo off
setlocal

set JAVA_HOME=%JAVA_HOME%

set SRC_DIR=src
set OUT_DIR=out

if not exist %OUT_DIR% mkdir %OUT_DIR%

javac -d %OUT_DIR% -sourcepath %SRC_DIR% %SRC_DIR%/main/Main.java
if %errorlevel% neq 0 (
  echo Build failed.
  exit /b 1
)

echo Build successful.
endlocal

