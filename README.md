# SpringBooks - Library Management API

## Run the application
./mvnw clean spring-boot:run

## Authentication
All endpoints require Bearer JWT token.
Example:
Authorization: Bearer <your-token>

## Swagger UI
http://localhost:8080/swagger-ui/index.html

## H2 Console
http://localhost:8080/h2-console
JDBC URL: jdbc:h2:mem:librarydb

## Sample CURL
curl --location 'http://localhost:8080/api/books' \
--header 'Content-Type: application/json' \
--header 'Authorization: ••••••' \
--header 'Cookie: JSESSIONID=4B4A328B289EB8D561844A09A3CD93B8' \
--data '{ "title":"maths", "author":"anu", "isbn":"123458" }'

curl --location 'http://localhost:8080/api/members' \
--header 'Content-Type: application/json' \
--header 'Authorization: ••••••' \
--header 'Cookie: JSESSIONID=4B4A328B289EB8D561844A09A3CD93B8' \
--data-raw '{
"name": "siva",
"email": "siva@example.com"
}'

curl --location 'http://localhost:8080/api/books/borrow/2/member/1' \
--header 'Content-Type: text/plain' \
--header 'Authorization: ••••••' \
--header 'Cookie: JSESSIONID=4B4A328B289EB8D561844A09A3CD93B8' \
--data-raw '{
"name": "siva",
"email": "siva@example.com"
}'

curl --location 'http://localhost:8080/api/books/return/2' \
--header 'Content-Type: text/plain' \
--header 'Authorization: ••••••' \
--header 'Cookie: JSESSIONID=4B4A328B289EB8D561844A09A3CD93B8' \
--data-raw '{
"name": "siva",
"email": "siva@example.com"
}'