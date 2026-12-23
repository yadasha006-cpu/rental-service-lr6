@echo off
set "JENKINS_HOME=C:\Users\user\AppData\Local\jenkins\home"
set "JAVA_HOME=C:\Program Files\Java\jdk-21.0.12.1"
set "PATH=%JAVA_HOME%\bin;C:\Users\user\AppData\Local\apache-maven\apache-maven-3.9.9\bin;%PATH%"

echo Jenkins: http://localhost:8080
echo Zakroyte eto okno, kogda Jenkins bolshe ne nuzhen.
echo.

java -Djenkins.install.runSetupWizard=false -Dhudson.plugins.git.GitSCM.ALLOW_LOCAL_CHECKOUT=true -jar "C:\Users\user\AppData\Local\jenkins\jenkins.war" --httpPort=8080
pause
