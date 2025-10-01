@echo off
echo Deleting duplicate XML files...
cd /d "D:\AppHocTiengAnh\app\src\main\res\drawable"

if exist "bgquestion.xml" del /f /q "bgquestion.xml"
if exist "dienkhuyet.xml" del /f /q "dienkhuyet.xml"
if exist "icboss.xml" del /f /q "icboss.xml"
if exist "listening.xml" del /f /q "listening.xml"
if exist "profile.xml" del /f /q "profile.xml"
if exist "volumn.xml" del /f /q "volumn.xml"

echo Done! Duplicate XML files have been removed.
pause
