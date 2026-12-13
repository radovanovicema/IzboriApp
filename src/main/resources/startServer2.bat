@echo off
echo Покретање сервера 2 на порту 9002...
java -cp IzboriApp-1.0.jar;lib/* rs.raf.pds.faulttolerance.izbori.ElectionAppServer localhost:2181 9002 server2.log
pause
