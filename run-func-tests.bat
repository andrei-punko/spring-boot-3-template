
echo "Run functional tests. The application must be running on http://localhost:9080"
echo "Reports: ./func-test/build/reports/tests/test/index.html"

cd func-test
call gradlew.bat clean build
