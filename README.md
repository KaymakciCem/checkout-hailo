# Supermarket Checkout Assignment
___
### Spring Boot Application

#### 
- This project provides an API where users can add items to their cart, remove items from their cart, view their cart, and checkout.

### Tech Stack
- Java 21
- Spring Boot
- Restful API
- PostgreSQL
- Redis
- Docker

### Prerequisites

---
- Gradle
- Docker

### Build & Run

first go to the terminal and open up the project directory. "~/checkout-hailo"

### build

./gradlew clean build

### Run tests

./gradlew test

### Run the project via docker-compose

- to run the project via docker-compose go to the project directory and run the command below (I have already pushed the image to my own docker hub account so it will be downloaded via this command from the docker hub.
  By default it will pull the image from my docker hub account. If you want to build the image yourself you can skip this step.)


    docker-compose up -d

- to stop the project


    docker-compose down

### Run the project locally
1 - execute the below commands separately in the terminal. Application needs postgres database and redis to run. You can use docker to create postgres and redis containers.

    docker run -d --name hailo-postgres -e POSTGRES_DB=hailo_checkout -e POSTGRES_USER=postgres -e POSTGRES_PASSWORD=postgres -p 5432:5432 postgres:15-alpine
    docker run -d --name hailo-redis -p 6379:6379 redis:7-alpine

2 - then execute gradle run command like below


    ./gradlew bootRun

### Explicitly building docker images
- I used the jib plugin to build the docker image. You can find the jib plugin in the build.gradle file.
- You can build the docker image by running the command below.


    ./gradlew jibDockerBuild


### API DOCUMENTATION (Swagger)

- After project runs you will be able to reach the url below where you can see the API doc.
- http://localhost:8080/swagger-ui/index.html

### Metrics

- Metrics are enabled on the actuator api. We can observe the system on production.
- http://localhost:8080/actuator

### Prometheus
http://localhost:8080/actuator/prometheus