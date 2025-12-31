# Project
* travel-booking-with-TemporalWorkflow-And-SpringBoot

# Use-Case
* showcase a use-case for tripBooking where activities are FlightBooking, HotelBooking & TransportBooking using SpringBoot and Temporal as Workflow engine

# Initial Setup
* To set up Temporal Server locally with the required dependency docker-compose.yaml file is place at the ${project_root}/docker-compose directory.
  * > to run the docker-compose.yaml file issue command as :: $> docker compose up
      **NOTE** to understand how .env file is loaded and key-value referenced from this automatically while issuing command 'docker compose up', refer this document 'docs/Docker Compose .env Handling.pdf'.
  * > Repository for Temporal docker-compose file: https://github.com/temporalio/docker-compose
      **NOTE:** this is used for self-hosting the temporal server with other dependencies into local development environment.
      >> This repository provides docker-compose files that enable you to run a local instance of the Temporal Server. There are a variety of docker-compose files, each utilizing a different set of dependencies. Every major or minor release of the Temporal Server has a corresponding docker-compose release.
* Once the Temporal Workflow engine started locally, start this springboot based microservices 
  > in our case we are running application from SpringTemporalApplication class which is annotated with @SpringBootApplication.
* Launching pgAdmin client to browse and query PostgreSql Database inside docker, use below command:
  > docker run --name pg_admin -p 5050:80 -e 'PGADMIN_DEFAULT_EMAIL=temporal@example.com' -e 'PGADMIN_DEFAULT_PASSWORD=temporal' --network temporal-network -d dpage/pgadmin4


# Post Launch of Temporal Server & related dependencies and also launch of spring-temporal (i mean this springboot services) launch, we will have below interfaces to access -
1. http://localhost:9191/  : to check this web service is up and running.
2. http://localhost:5050/browser/  : to access and use PGAdmin (Postgresql web-client) to peek the Temporal related schemas & tables created.
   1. Connection Parameter to connect to DB::
      - Name = any name here can be given (for simplicity i have given name as **temporalDB**)
      - Host name/address = temporal-postgresql
      - Port = 5432
      - username = temporal
      - password = temporal
3. To launch Swagger UI to place request to microservice using listed endpoint(s) : http://localhost:9191/swagger-ui/index.html#/travel-workflow-controller/bookTravel
4. To launch Temporal UI : http://localhost:8080/


# POINTS TO REMEMBER
1. in the Temporal Server all the Action is done by the ACTIVITIES (i.e. all the Actions comes under **_ACTIVITIES_**) and who Triggers that, that comes under **_Workflow_**.
![actions_are_part_of_activities.png](docs/actions_are_part_of_activities.png)
2. Now as part of this use-case, let's define the three ACTIVITIES which are -
   1. Book the Flight
   2. Book the Hotel
   3. and Book the Cab

