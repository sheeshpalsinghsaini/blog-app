### to enable spring security need to add the following dependency in pom.xml file

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>
```
- by default spring security will enable basic authentication, and it will create a default user with username as "user" and password as "generated password" which is printed in the console when we run the application.
- in api client we need to provide user and password in basic auth
- and in browser we need to fill the form with username and password.

---
### We will do two more types of authentication
- user login - register and then login from database
- token based authentication - implement JWT token based authentication
- role based authentication - implement role based authentication