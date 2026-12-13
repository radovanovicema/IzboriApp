@echo off
echo Покретање клијента за симулацију гласања...
echo.
echo Аргументи:
echo   1. ZooKeeper адреса (подразумевано: localhost:2181)
echo   2. ID избора (подразумевано: parliamentary_2024)
echo   3. Почетно изборно место (подразумевано: 1)
echo   4. Крајње изборно место (подразумевано: 100)
echo.

set ZKADDR=localhost:2181
set ELECTION=parliamentary_2024
set FROM=1
set TO=100

if not "%~1"=="" set ZKADDR=%1
if not "%~2"=="" set ELECTION=%2
if not "%~3"=="" set FROM=%3
if not "%~4"=="" set TO=%4

java -cp IzboriApp-1.0.jar;lib/* rs.raf.pds.faulttolerance.izbori.ElectionClient %ZKADDR% %ELECTION% %FROM% %TO%
pause
