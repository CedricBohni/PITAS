FROM maven AS build

COPY . /app

RUN mvn -f app/pom.xml --batch-mode --update-snapshots verify

FROM openjdk:21

COPY --from=build /app/target/pitas-auction-house-0.0.1.jar ./pitas-auction-house-0.0.1.jar

CMD java -jar pitas-auction-house-0.0.1.jar
