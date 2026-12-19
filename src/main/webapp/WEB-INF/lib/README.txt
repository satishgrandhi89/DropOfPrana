MANUAL JDBC DRIVER INSTALLATION — REQUIRED

1. Download the official MySQL Connector/J ZIP from:
   https://dev.mysql.com/downloads/connector/j/
2. Select Platform Independent and extract the downloaded archive.
3. Copy mysql-connector-j-<version>.jar into this WEB-INF/lib folder.
   MySQL Connector/J 8.4.x is a suitable choice for MySQL 8 and Java 21.
4. Refresh the Eclipse project (F5), then clean/redeploy the server.

The actual driver JAR is NOT bundled with this project.
The Tomcat 9 runtime supplies javax.servlet-api; do not copy it here.
No Maven or Gradle is needed.
