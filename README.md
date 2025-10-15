# System to Manage Properties

This project is a Property Management System designed to handle the complete lifecycle 
of properties in a real estate context. It allows users to perform CRUD operations 
(Create, Read, Update, Delete) on property records, including details such as location, 
price, and description.
The system is built with a frontend for user interaction, a backend API that manages 
business logic and persistence, and a database where all property data is stored. 
Its main goal is to provide an efficient, scalable, and user-friendly solution for 
managing property information.

---

## 📦 Installation

1. Clone this repository:

   ```bash
   git clone https://github.com/LauraRo166/AREP_SecureApplication.git
   cd AREP_SecureApplication
   ```

2. Make sure you have Java 17+, Maven and Docker installed:

   ```bash
   java -version
   mvn -version
   docker -v
   ```
3. Build the project:

   ```bash
   mvn clean install
   ```

Should look something like this:

![build.png](img/build.png)

## ▶️ How to Run

Before, verify that in `application.properties` you have:

   ```
    spring.datasource.url=jdbc:mysql://localhost:3306/properties?createDatabaseIfNotExist=true
    spring.datasource.username=root
    spring.datasource.password=secret
    spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
    spring.jpa.hibernate.ddl-auto=update
   ```
And in `Dockerfile`:

   ```
    ENV SPRING_DATASOURCE_URL jdbc:mysql://localhost:3306/properties?createDatabaseIfNotExist=true
   ```


1. Run the following command to create the database:

    ```bash
    docker run -p 3306:3306 --name mysqlproperties -e MYSQL_ROOT_PASSWORD=secret -e MYSQL_DATABASE=properties -e MYSQL_ROOT_HOST=% -d mysql:latest
    ```

2. Run the following command to run the project:

   ```bash
    mvn spring-boot:run
    ```

3. The server will listen on port 8080, you can open your browser and try the index file with:
   ```
   http://localhost:8080/
   ```
![img.png](img/login.png)
---

## 🏗️ Architecture

![img.png](img/architecture.png)

The system follows a **three-layer architecture** composed of **frontend**, **backend**, and **database**:

### Frontend (Web Application)
- Built with **HTML, CSS, and JavaScript**.
- Provides a user-friendly interface to manage properties.
- Sends requests (via **REST API calls**) to the backend for creating, viewing, updating, and deleting properties.

### Backend (Spring Boot Application)
- Implements the business logic of the system.
- Exposes **REST endpoints** (CRUD operations) to manage property data.
- Connects with the **MySQL database** using **Spring Data JPA** for persistence.
- Packaged and deployed as a **Docker container**.

### Database (MySQL)
- Stores property data in relational tables.
- Ensures persistence, data integrity, and query optimization.
- Runs as a container managed through **Docker Compose**.

### Interaction Flow
1. The **frontend** sends an HTTP request to the **backend** (e.g., to create, update, or query properties).
2. The **backend** processes the request, applies business rules, and communicates with the **MySQL database** through JPA.
3. The **database** returns the requested data to the backend.
4. The **backend** sends the response back to the **frontend**, which updates the user interface dynamically.

## ✈️ Deployment

### For the Backend

The dockerfile is created in the root directory with the following content:

```
FROM openjdk:21

WORKDIR /usrapp/bin

ENV PORT 8080
ENV SPRING_DATASOURCE_URL jdbc:mysql://100.26.21.192:3306/properties?createDatabaseIfNotExist=true
ENV SPRING_DATASOURCE_USERNAME root
ENV SPRING_DATASOURCE_PASSWORD secret

COPY /target/classes /usrapp/bin/classes
COPY /target/dependency /usrapp/bin/dependency

CMD ["java","-cp","./classes:./dependency/*","co.edu.escuelaing.properties.PropertiesManager"]
```

and the same goes for the docker-compose.yml file:

```
version: '2'

services:

  app:
    build: .
    container_name: properties
    restart: always
    depends_on:
      - mysql
    environment:
      SPRING_DATASOURCE_URL: jdbc:mysql://100.26.21.192:3306/properties?createDatabaseIfNotExist=true
      SPRING_DATASOURCE_USERNAME: root
      SPRING_DATASOURCE_PASSWORD: secret
    ports:
      - "8080:8080"
    networks:
      - app_network

networks:
  app_network:
```

And the `application.properties` must be:
```
spring.datasource.url=${SPRING_DATASOURCE_URL}
spring.datasource.username=${SPRING_DATASOURCE_USERNAME}
spring.datasource.password=${SPRING_DATASOURCE_PASSWORD}
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQL8Dialect
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

We build the image, create the container and push it to the repository in `Docker hub`
```bash
docker build --tag lauraro/properties .
docker run -d -p 34000:6000 --name properties lauraro/properties
docker login
docker push lauraro/properties
```
![container.png](img/container.png)

![tag.png](img/tag.png)


Now we create two EC2 instance in AWS, access the machines and run:
```bash
sudo yum update -y
sudo yum install docker
sudo service docker start
sudo usermod -a -G docker ec2-user
docker login
```

Reboot both instances to apply changes and execute:

1. To the machine where we will have MySQL database:
```bash
docker run -p 3306:3306 --name mysqlproperties -e MYSQL_ROOT_PASSWORD=secret -e MYSQL_DATABASE=properties -e MYSQL_ROOT_HOST=% -d mysql:latest
```
And in the security group, it enables transit through the port 3306.

![port336.png](img/port3306.png)

2. To the machine where we will have our application:
```bash
docker pull lauraro/properties
docker run -d -p 8080:8080 --name properties lauraro/properties:latest
```

And in the security group, it enables transit through the port 8080.

![port8080.png](img/port8080.png)

And now you can try accessing from a browser with the machine's DNS,
for example:
```
http://ec2-54-210-160-31.compute-1.amazonaws.com:8080/
```

![testAWS.png](img/testAWS.png)

Now we will make a reverse proxy to implement the certificate. For this, we install and start nginx with:

````bash
sudo yum install -y nginx
sudo systemctl enable nginx
sudo systemctl start nginx
````

Create the file `/etc/nginx/conf.d/spring-proxy.conf` with:

````
    server {
        listen 443 ssl;
        server_name batmitoback.duckdns.org;
    
        ssl_certificate /etc/letsencrypt/live/batmitoback.duckdns.org/fullchain.pem;
        ssl_certificate_key /etc/letsencrypt/live/batmitoback.duckdns.org/privkey.pem;
    
        location / {
            proxy_pass http://127.0.0.1:8080;
            proxy_set_header Host $host;
            proxy_set_header X-Real-IP $remote_addr;
            proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
            proxy_set_header X-Forwarded-Proto $scheme;
        }
    }
    
    server {
        listen 80;
        server_name batmitoback.duckdns.org;
        return 301 https://$host$request_uri;
    }
````
Save and reload with:

````bash
sudo nginx -t
sudo systemctl restart nginx
````

In  `https://www.duckdns.org/` create two dns, one for back (`batmitoback`) and other for front (`batmito`), don't forget change IPs for each instance.

![duckdns.png](img/duckdns.png)

Add HTTPS with Let’s Encrypt:

````bash
sudo yum install -y certbot python3-certbot-nginx
sudo certbot --nginx -d api.tu-dominio.com
````
Finally, back is ready!

### For the Front

Now, in this laboratory we must create a new instance in AWS, that is, a third instance that will be an `Apache Server`
Must be like this:

![apache1.png](img/apache1.png)

![apache2.png](img/apache2.png)

![apache3.png](src/apache3.png)

![apache4.png](img/apache4.png)

![apache5.png](img/apache5.png)

For the certificate, don't forget install cerbot with `sudo dnf install -y certbot pyhton3-certbot-apache` and make:

![apache6.png](img/apache6.png)

![apache7.png](img/apache7.png)

![apache8.png](img/apache8.png)

You can install `git` for clone the statics files and copy the to `/var/www/html`

````bash
    [ec2-user@ip-172-31-25-142 ~]$ cd /var/www/html/
    [ec2-user@ip-172-31-25-142 html]$ ls
    404.html  AREP_FrontPropertiesFiles  index.html  login.html  login.js  script.js  styles.css
````

And you can access with `https://batmito.duckdns.org/login.html`

---
## ✅ Evaluation (Tests)

### Unit tests
Unit tests were created using JUnit to validate the server’s functionality:

To run the tests:

   ```bash
   mvn test
   ```

Should look something like this:

![tests.png](img/tests.png)

### Acceptance tests

#### Create User

Before, create with postman the user and password and try login from the file login.html

![loginTest.png](img/loginTest.png)

#### Create property

First, you create a property:

![create.png](img/create.png)

#### Get all properties

You can see it in the list below:

![list.png](img/list.png)

#### Get property

Or search by the ID:

![searchid.png](img/searchid.png)


#### Update property

And now you can update by the id (like before) or select the property in the list,
modify the property, and you can see that the ID doesn´t change.

![update.png](img/update.png)
 
#### Delete property

You can delete a property with the list or by the ID:

![delete.png](img/delete.png)

---
## 🎥 Videos

The video contains evidence of the correct operation of the deployment on AWS.

**Link**: https://youtu.be/O6woavkq7dE

[![TestingVideo](https://img.youtube.com/vi/O6woavkq7dE/0.jpg)](https://www.youtube.com/watch?v=O6woavkq7dE)

---

## 👩‍💻 Author

Laura Daniela Rodríguez
