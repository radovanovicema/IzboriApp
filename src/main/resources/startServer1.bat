@echo off
echo Покретање сервера 1 на порту 9001...
java -cp IzboriApp-1.0.jar;lib/* rs.raf.pds.faulttolerance.izbori.ElectionAppServer localhost:2181 9001 server1.log
pause
