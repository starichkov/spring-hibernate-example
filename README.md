Spring Hibernate example
=

Small example how to use Hibernate ORM in a Spring application.

### Disclaimer

This project is using plain Spring Framework without Spring Boot **intentionally**.

It also shows the old way of configuring Spring Context for deployable `.war` - using XML.

## Technical information

| Piece of tech | Version |
|---------------|---------|
| Java          | 25      |
| Spring        | 7.0.x   |
| Hibernate     | 7.4.x   |
| Tomcat        | 11.0.x  |
| Wildfly       | Servlet 6.1-compatible release |

Spring 7 requires Servlet 6.1. Tomcat 11 is the deployment-test target used by
the automated smoke test. WildFly 27 provides Servlet 6.0 and is therefore
kept only as a legacy Spring 6 target.

Spring 5 can only work with Tomcat 9 (and prior) or Wildfly 26 (and prior).

## Deploy

The automated deployment test uses Tomcat 11 with Java 25. The WAR can still
be deployed manually to any server that provides the Servlet 6.1 API.

### Tomcat

If you've installed Tomcat via SdkMan and observing `permission denied` error during a Tomcat launch attempt,
check the permissions on catalina.sh script.

```
-rw-r--r-- 1 starichkov starichkov  23445 May  9 14:30 catalina.sh 
```

With SdkMan you must make this script executable yourself:

```shell
chmod u+x ./catalina.sh
```

```
-rwxr--r-- 1 starichkov starichkov  23445 May  9 14:30 catalina.sh
```

### Database

Even with this old-style example, I will still suggest that you use Docker to run PostgreSQL server.

#### Server

This was my container:

```shell
docker run -d --name postgres17a \
      -e POSTGRES_USER=REPLACE_WITH_ACTUAL_USER \
      -e POSTGRES_PASSWORD=REPLACE_WITH_ACTUAL_PASSWORD \
      --network=localnet \
      -p 5432:5432 \
      postgres:18.7-alpine3.25
```

#### Schema and table

Pretty simple and straightforward script to create basic objects.

```postgresql
create database examples;

create schema examples.spring_hibernate;

create table if not exists examples.spring_hibernate.users
(
    id         serial  not null,
    first_name varchar not null,
    last_name  varchar not null
);

alter table examples.spring_hibernate.users
    owner to postgres;
```

## Endpoints

After deployment, see the table with sample users under the following endpoint:

```
http://localhost:8080/hibernate-examples-1.0.0-SNAPSHOT/
```

## Test

The Maven test lifecycle has three layers:

* `mvn test` runs fast service and Spring MVC tests.
* `mvn -Dit.test=UserPostgresIT verify` runs Hibernate CRUD tests against a
  disposable PostgreSQL 18.7 Testcontainer.
* `mvn -Dit.test=TomcatDeploymentIT verify` builds the WAR, deploys it to
  Tomcat 11, and checks the rendered users page.
* `mvn verify` runs all of the above and requires a working Docker daemon.

The integration tests create their own database and schema. Normal deployment
configuration can be overridden with `JDBC_URL`, `JDBC_SCHEMA`,
`JDBC_USERNAME`, and `JDBC_PASSWORD` environment variables.
