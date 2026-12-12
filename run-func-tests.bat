
echo "Run functional tests. Check reports at ./func-test/build/spock-reports/index.html"

cd func-test
call gradlew.bat clean build
