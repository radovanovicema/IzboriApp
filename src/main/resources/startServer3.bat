@echo off
echo Покретање сервера 3 на порту 9003...
java -cp IzboriApp-1.0.jar;lib/* rs.raf.pds.faulttolerance.izbori.ElectionAppServer localhost:2181 9003 server3.log
pause
