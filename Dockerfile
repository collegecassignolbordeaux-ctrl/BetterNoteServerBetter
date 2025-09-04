FROM openjdk:17
COPY BetterNoteServer.java /app/BetterNoteServer.java
WORKDIR /app
RUN javac BetterNoteServer.java
CMD ["java", "BetterNoteServer"]
EXPOSE 8080
