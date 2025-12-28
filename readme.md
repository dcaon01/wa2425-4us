# Web Application - 4US group

## Group Members
* Sofia Maule
* Damiano Caon
* Javier Martinez Gonzalez
* Kidistandarge Kassa
* Riccardo Dal Maschio

## Project description
4US is a web-based platform integrating a note-sharing system, a forum for academic discussions, and a course rating module. It includes user authentication and file management for study materials, providing an interactive and structured environment for university students.

## Documentation
The documentation describing the Homemwork 1 project can be found in `hw1/Latex document/main.pdf`.
The presentation of the application needed for Homework 2 can be found in `hw2/4US-slides.pdf`
The javadoc documentation can be generated, running the command `mvn javadoc:javadoc`.

## Installation and Execution
1. Clone or download this repository.
2. Move to one of the homework project folders.
3. Install the dependencies with:
```
mvn clean install
```
If you have not installed Maven yet, download it from the following link: [Maven download](https://maven.apache.org/download.cgi). You need to have Java 21 correctly intalled in your system.
4. Create the docker containers with:
```
docker-compose up --build
```
If you have not installed Docker yet, download it from the following link: [Docker download](https://www.docker.com/products/docker-desktop/)<br>
5. Open the browser at the following link `http://localhost:8080/forus/index`
6. At the end, close the process in the shell and shut down the containers:
```
docker-compose down
```
7. For the next executions, just run:
```
docker-compose up
...
docker-compose down
```
To start and delete (if you want) the containers.