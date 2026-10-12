
# Precreate logs folder
mkdir -p logs

# Start app as a daemon
nohup java -jar target/spring-boot-3-template-0.0.1-SNAPSHOT.jar  --spring.profiles.active=dev > logs/sb3-template-$(date +%Y%m%d-%H%M%S).log 2>&1 &
