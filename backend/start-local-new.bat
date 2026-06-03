@echo off
setlocal enabledelayedexpansion

set SPRING_PROFILES_ACTIVE=local
set DB_PASSWORD=123456
set JWT_SECRET=8njxIRlL46XfQjwV4dCIox2BOTrqA5CYikkmRJGZN3UO20p/C8ugtOtNSBGP3k07
set MAIL_HOST=tylerxixi2003@163.com
set MAIL_PASSWORD=FHjkXDFLgYiDeZCf
echo Starting TxBlog application...
echo Profile: %SPRING_PROFILES_ACTIVE%

cd /d "%~dp0"
mvn spring-boot:run -Dspring-boot.run.profiles=local

pause