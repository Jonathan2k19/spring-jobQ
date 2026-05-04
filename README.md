# Job Queue

A small Spring Boot REST API application that allows clients to post jobs to be
executed by backend workers. A job simply instructs a worker to sleep for a
random number of seconds within a configurable range.

The goal of the project was to recap Java and get first experience working with
Spring Boot.

## API

- GET `/api/jobs`
  - lists all jobs
- GET `/api/jobs/<id>`
  - shows job details
- GET `/api/jobs/<id>/result`
  - shows the job's "result": the time that job slept
- POST `/api/jobs`
  - create a job
  - args: `{"minSleep": int, "maxSleep": int}` specify the min/max time (in
    seconds) to sleep
- PUT `/api/jobs/<id>`
  - update a job
  - args: `{"minSleep": int, "maxSleep": int}`
- DELETE `/api/jobs/<id>`
  - delete or abort a job

## Installation

Build the project with Maven:

```bash
mvn package
```

Then start the server (default: http://localhost:8080):

```bash
java -jar ./target/jobQ-0.0.1-SNAPSHOT.jar
```

## Interacting with the API

Currently, there's no frontend; just use `curl`:

GET

```bash
curl http://localhost:8080/api/jobs
```

POST

```bash
curl -X POST http://localhost:8080/api/jobs \
     -H "Content-Type: application/json" \
     -d '{"minSleep":1,"maxSleep":5}'
```

PUT

```bash
curl -X PUT http://localhost:8080/api/jobs/1 \
     -H "Content-Type: application/json" \
     -d '{"minSleep":1,"maxSleep":5}'
```

DELETE

```bash
curl -X DELETE http://localhost:8080/api/jobs/1
```

## TODO

An incomplete list of things to improve:

- [ ] Testing
- [ ] Better exception handling (incl. API responses)
- [ ] Become immune to path ending with-/out trailing slash
- [ ] Add a frontend
- [ ] ...
