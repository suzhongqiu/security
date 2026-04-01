FROM java:8

COPY *.jar /SecurityAnalysis.jar

CMD ["--server.port=8080"]

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/SecurityAnalysis.jar"]