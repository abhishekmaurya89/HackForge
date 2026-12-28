# HackForge - Backend

The backend for HackForge, a hackathon platform that handles team collaboration, project submissions, evaluations and result publishing.

There are three roles. Organizers create hackathons, define problem statements and assign judges. Participants form teams, manage tasks and submit projects. Judges evaluate submissions based on implementation, design and impact.

Each participant can belong to only one team per hackathon. Team leaders assign tasks, and assigned members update their progress. Teams can also discuss tasks and mention other members.

Each team can submit one project and update it until the submission deadline.

**How does evaluation work?** Each assigned judge scores a project out of 30. The final score is calculated by averaging all judges' scores. Organizers can track missing reviews and publish results only after all required evaluations are completed.

Once results are published, evaluations and judge assignments are locked.

## Built with

Spring Boot, Spring Security, JWT, JPA, Hibernate and MySQL. Database queries are handled using EntityManager and JPQL.

## Running it

You'll need Java, Maven and MySQL installed.

Configure the database connection and JWT environment variables according to `application.properties`.

Start the backend:

```bash
mvn spring-boot:run
```

If you're using the Maven wrapper:

```bash
./mvnw spring-boot:run
```

## Frontend

The Vue frontend is maintained in a separate repository.

[HackForge Frontend](https://github.com/abhishekmaurya89/Hackforge-frontend)
