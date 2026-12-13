@echo off
setlocal
cd /d "%~dp0"
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\javac.exe" goto java_ready
set "JAVA_HOME="
for /d %%D in ("%ProgramFiles%\Java\jdk*") do if exist "%%~D\bin\javac.exe" set "JAVA_HOME=%%~D"
if defined JAVA_HOME goto java_ready
where javac >nul 2>&1
if errorlevel 1 (echo JDK 11 or later is required.& pause& exit /b 1)
:java_ready
if defined JAVA_HOME (set "JAVAC=%JAVA_HOME%\bin\javac.exe"&set "JAVA=%JAVA_HOME%\bin\java.exe") else (set "JAVAC=javac"&set "JAVA=java")
echo Compiling camp register...
"%JAVAC%" -encoding UTF-8 DonorRegistration.java CampRegisterApp.java
if errorlevel 1 (echo Compilation failed. Check the Java file names.& pause& exit /b 1)
echo Starting camp register. Keep this window open.
"%JAVA%" -cp "%CD%" CampRegisterApp
pause
