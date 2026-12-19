# DropOfPrana — Blood Donor Management System

A Java web application for a student project, built using JSP, HTML, CSS, Java Servlets, JDBC and MySQL. It is not an emergency or clinical service: use fictional/demo information only.

## Implemented

- Public home page with donor motivation quotes, links to eight blood groups and responsive layout.
- Account signup, username/password login, protected donor registration, server-calculated age display, personal/profile updates, preferences, immediate account activation without admin approval, request notifications, accept/decline matching requests, consent-restricted requester contact, donation history and printable demo donation records.
- Public seeker search by stated blood group, city, district, state or PIN; anonymous active and available donor listings.
- Submit normal/emergency blood requests without a seeker login. Track a request with its private random code.
- Admin-only dashboard, count cards, search and CRUD for donors, requests and donations; donor activation/deactivation; CSV export of selected fields.
- Hospital name is a field on requests only. There is no separate hospital or blood bank module.
- All recent blood requests are visible on the homepage without login for seven days after creation. They disappear from the public list automatically on later page loads; they remain in MySQL for administration.
- Numbers are shown on public cards only when the requester explicitly selects the optional public mobile-number sharing checkbox and the request remains Open. The existing consent for sharing contact with accepted donors is separate. Requester names, tracking codes and non-consented mobile numbers stay private. Administrators can revoke public contact consent and changing the contact number revokes it.
- Each donor must have a unique email address and primary mobile number. Registration, profile editing and admin donor CRUD all use the same DAO checks; MySQL UNIQUE keys prevent duplicate saves even during concurrent submissions. Email case is ignored; mobile spaces, separators and Indian +91 / 0091 / 0 prefixes are normalized. The optional alternate mobile is not an account identifier.
- No email or SMS; website notifications only.

## No JavaScript

All interactions use standard HTML forms and Java Servlet requests. JSP displays the calculated age after the record is saved. Password matching and form validation take place on the server, while native HTML validation assists before submission. Admin deletion uses a confirmation page, mobile navigation wraps into multiple rows, and records can be printed from the browser.

## Technologies

| Technology | Purpose |
|---|---|
| Java 21 | Backend programming |
| JSP | Dynamic web pages |
| Java Servlets (javax.servlet API 4.0.1) | Controller and request handling |
| JDBC | Database connectivity |
| MySQL | Database management |
| HTML5 | Web page structure |
| CSS3 | UI styling |
| Apache Tomcat 9 | Web application server |
| Eclipse IDE for Enterprise Java and Web Developers | Development and local testing |
| MySQL Connector/J 8.4.0 | MySQL JDBC driver |
| Eclipse Dynamic Web Project (WTP) | Project build, deployment and WAR export |

No JavaScript is used. Tomcat 9 supplies javax.servlet; do not use jakarta.servlet (Tomcat 10+).

## Project architecture

```text
USER / ADMIN (and guest blood seekers)
                  |
              JSP PAGES (View)
                  |
              SERVLETS (Controller)
                  |
              DAO LAYER (Database Operations)
                  |
              DBConnection (JDBC)
                  |
              MySQL Database
```

The browser displays a JSP-generated HTML page and submits a standard HTML form to a Servlet. The Servlet validates the input, manages the session and calls the appropriate DAO. The DAO opens a connection through DBConnection, uses prepared SQL statements and returns models. The Servlet forwards the model data to a JSP, which displays the result. No SQL is present in JSPs or Servlets.

### Package structure

```text
DropOfPrana/
├── .project
├── .classpath
├── .settings/ (Eclipse project facets and deployment settings)
├── database/schema.sql
├── database/upgrade_existing.sql
├── database/check_duplicate_donors.sql
├── src/main/java/com/demo/
│   ├── controller/
│   │   ├── BaseServlet.java
│   │   ├── HomeServlet.java
│   │   ├── SignupServlet.java
│   │   ├── RegisterServlet.java
│   │   ├── LoginServlet.java
│   │   ├── LogoutServlet.java
│   │   ├── DashboardServlet.java
│   │   ├── ProfileServlet.java
│   │   ├── UpdateProfileServlet.java
│   │   ├── SearchDonorsServlet.java
│   │   ├── BloodRequestServlet.java
│   │   ├── TrackRequestServlet.java
│   │   ├── RespondRequestServlet.java
│   │   ├── CertificateServlet.java
│   │   ├── AdminLoginServlet.java
│   │   ├── AdminDashboardServlet.java
│   │   ├── AdminRecordServlet.java
│   │   ├── AdminLogoutServlet.java
│   │   └── ReportServlet.java
│   ├── dao/
│   │   ├── DonorDAO.java
│   │   ├── BloodRequestDAO.java
│   │   ├── DonationDAO.java
│   │   ├── ResponseDAO.java
│   │   ├── AdminDAO.java
│   │   ├── RecordDAO.java
│   │   └── JdbcDAO.java
│   ├── model/
│   │   ├── Entity.java
│   │   ├── Donor.java
│   │   ├── Admin.java
│   │   ├── BloodRequest.java
│   │   ├── Donation.java
│   │   └── DonorResponse.java
│   └── util/
│       ├── DBConnection.java
│       ├── Fields.java
│       ├── FormValidator.java
│       ├── DonorContact.java
│       ├── Passwords.java
│       └── View.java
├── src/main/webapp/
│   ├── index.jsp
│   ├── assets/styles.css
│   └── WEB-INF/
│       ├── web.xml
│       ├── lib/ (copy MySQL Connector/J JAR here)
│       └── views/
│           ├── home.jsp
│           ├── login.jsp
│           ├── signup.jsp
│           ├── register.jsp
│           ├── dashboard.jsp
│           ├── profile.jsp
│           ├── searchDonors.jsp
│           ├── bloodRequest.jsp
│           ├── trackRequest.jsp
│           ├── certificate.jsp
│           ├── adminLogin.jsp
│           ├── adminDashboard.jsp
│           ├── adminDonors.jsp
│           ├── adminRequests.jsp
│           ├── adminDonations.jsp
│           ├── adminEdit.jsp
│           ├── confirmDelete.jsp
│           └── error.jsp
├── VALIDATION.md
└── README.md
```

JSPs are inside WEB-INF/views so that visitors cannot bypass the Servlet controllers.

### Login-first registration

1. A new visitor creates an account at /signup using a unique username, unique email address, unique primary mobile and password.
2. The visitor must log in at /login. Account creation itself does not establish an authenticated session.
3. The login controller directs an account that has not completed donor registration to /register. The GET and POST registration controllers enforce an active authenticated account on the server.
4. The donor fills the remaining personal, address, blood group and availability details. Registration updates the same account row and makes it a registered donor immediately: no administrator approval. Subsequent login opens the dashboard.
5. The donors table contains both account and donor records, with a boolean registered flag. Incomplete accounts have registered=FALSE and are excluded from the donor search, dashboard, admin donor list/count, reports and donation records. The flag is completion status, not approval. Existing donors are migrated with registered=TRUE and keep their previous username/password. Administrators may still add a complete donor record as part of their authenticated management workflow. Guests can still search for donors, submit blood requests and track requests without logging in.

 Each JSP includes its own complete header, page content and footer; there are no JSP fragment files. JSP source and responses are configured for UTF-8. The public index.jsp redirects to HomeServlet. AdminRecordServlet uses the corresponding donor/request/donation DAO for CRUD; AdminDAO authenticates against configured environment variables rather than a default admin account in MySQL.

### Servlet routes

| URL | Controller | Method |
|---|---|---|
| /home | HomeServlet | GET |
| /signup | SignupServlet | GET / POST |
| /register | RegisterServlet | GET / POST (login required) |
| /login | LoginServlet | GET / POST |
| /logout | LogoutServlet | POST |
| /donor | DashboardServlet | GET |
| /profile | ProfileServlet | GET |
| /update-profile | UpdateProfileServlet | POST |
| /search | SearchDonorsServlet | GET |
| /request | BloodRequestServlet | GET / POST |
| /track | TrackRequestServlet | GET |
| /respond | RespondRequestServlet | POST |
| /certificate | CertificateServlet | GET |
| /admin-login | AdminLoginServlet | GET / POST |
| /admin-logout | AdminLogoutServlet | POST |
| /admin | AdminDashboardServlet | GET |
| /edit, /confirm-delete | AdminRecordServlet | GET |
| /admin-save, /admin-delete | AdminRecordServlet | POST |
| /csv | ReportServlet | GET |

All mappings are in WEB-INF/web.xml. Admin-only routes check the administrator session; donor-specific routes check the active donor session; POST forms have CSRF tokens.

## Setup in Eclipse (Windows) — Dynamic Web Project

This project is a **standard Eclipse Dynamic Web Project**, not a Maven or Gradle project. Use Eclipse IDE for Enterprise Java and Web Developers (with Web Tools Platform), Java 21 and Apache Tomcat 9.

### 1. Register Java and Tomcat

- Install JDK 21, MySQL Server 8+, MySQL Workbench, Eclipse IDE for Enterprise Java and Web Developers, and Apache Tomcat 9.
- In Eclipse, open **Window > Preferences > Java > Installed JREs**. Add JDK 21 if necessary and choose it.
- Open **Window > Preferences > Server > Runtime Environments > Add**. Select Apache Tomcat v9.0, browse to the Tomcat 9 installation folder and select JDK 21. The project references the runtime name "Apache Tomcat v9.0".

### 2. Import the project

- Extract the ZIP.
- Open Eclipse **File > Import > General > Existing Projects into Workspace**.
- Select the extracted folder containing the hidden `.project` file and select DropOfPrana. Click **Finish**.
- If the earlier project named DropOfPrana is already in the workspace, back up local changes and remove the old project from the workspace without selecting deletion of its contents, or use a fresh workspace. This ZIP is based on the last delivered archive, not manual edits made only on your computer.
- Right-click the imported project > **Properties > Targeted Runtimes**. Select the installed Apache Tomcat 9 runtime. If the runtime name differs, remove the unresolved Tomcat runtime entry under Java Build Path > Libraries, and add the installed server runtime.
- Under **Properties > Project Facets**, check Java 21 and Dynamic Web Module 4.0. Under Deployment Assembly, confirm src/main/webapp maps to / and src/main/java maps to /WEB-INF/classes.
- Java source folder: src/main/java. Web content folder: src/main/webapp. Eclipse compiles to build/classes.

### 3. Add MySQL Connector/J manually

**This ZIP does not include the MySQL JDBC JAR.** Download Connector/J from the official MySQL site: https://dev.mysql.com/downloads/connector/j/ (Platform Independent ZIP). Extract the archive and copy `mysql-connector-j-<version>.jar` into:

```text
DropOfPrana/src/main/webapp/WEB-INF/lib/
```

Right-click the project and choose Refresh (F5). Eclipse should include JARs from WEB-INF/lib through Web App Libraries. If needed, verify the JAR appears under Java Build Path > Libraries and the web deployment includes WEB-INF/lib. Do not add a jakarta.servlet JAR or copy the Servlet API into the web application: Tomcat 9 supplies javax.servlet.

### 4. Prepare MySQL

Open MySQL Workbench and execute `database/schema.sql` for a new database. **If you already ran the earlier project's database schema, run `database/upgrade_existing.sql` as your MySQL administrator (e.g. root) before running the new project.** Stop Tomcat and back up your database first. The upgrade normalizes existing donor contact values, adds UNIQUE keys for emails and primary mobile numbers and adds the earlier public consent column if missing. It also adds registered and makes donor-only profile fields nullable so a new account can exist before completing donor registration. Existing donors remain registered with the same credentials and IDs. Existing duplicate contacts cause it to stop without deleting records; run `database/check_duplicate_donors.sql` to identify affected donor IDs, correct the duplicates and rerun the upgrade. The existing verification column and any old blood bank tables are left unused and are not dropped. Previously private request contacts remain private. Use MySQL 8 or later.

The new schema creates only four tables: donors, blood_requests, responses, donations.

Create a restricted application database user using your own password:

```sql
CREATE USER 'blood_app'@'localhost' IDENTIFIED BY 'replace_with_your_database_password';
GRANT SELECT, INSERT, UPDATE, DELETE ON blood_donor_management.* TO 'blood_app'@'localhost';
```

If that database user already exists from the earlier project, keep using it with its existing password.

### 5. Configure your database and administrator credentials

Open the Servers view (Window > Show View > Servers). Create a Tomcat v9.0 Server if necessary. Double-click the server and open its launch configuration. In the Environment tab add these variables one by one:

| Name | Value |
|---|---|
| DB_URL | jdbc:mysql://localhost:3306/blood_donor_management |
| DB_USER | blood_app |
| DB_PASSWORD | Your real database password |
| ADMIN_USERNAME | admin |
| ADMIN_PASSWORD | Your chosen administrator password (at least 10 characters) |

Keep real passwords out of source code and GitHub. No default administrator password is supplied. No changes to DBConnection.java are necessary when these variables are set.

### 6. Run on server

Right-click DropOfPrana > **Run As > Run on Server**. Choose Apache Tomcat 9 and click Finish. If necessary, use Servers > Add and Remove to assign the project to the server. Visit http://localhost:8080/DropOfPrana/ . If Eclipse assigns another module context root, use its displayed URL.

Click Admin login in the footer and enter the credentials configured in step 5.

### Optional: Export a WAR without Maven

After the project builds in Eclipse, right-click DropOfPrana > Export > Web > WAR file, select a file destination, and Finish. Eclipse packages compiled classes, JSP, CSS and the Connector/J JAR. Deploy the WAR to a Tomcat 9 installation that has the database and admin environment variables configured.

## Test workflow

1. Visit Become a donor as a guest; confirm a login page opens, and unauthenticated direct access to /register cannot save a donor. Create a fictional account via signup, log in and confirm the registration form is displayed. Before completing it, verify the account is absent from donor search and admin donor counts. Complete registration with availability selected; the account becomes a registered donor immediately without admin approval.
2. Open Find blood and search the donor's blood group/location; the active available donor should appear. Sign out and try creating another account with the same email (including uppercase letters) and a different mobile, then with the same primary mobile (including +91 or spaces) and a different email. Both attempts must fail.
3. Try editing a donor using an email or mobile belonging to another donor; both profile and admin edits must fail. Saving the donor's existing contact values must succeed. Admin can still deactivate a donor to hide the listing and prevent login.
4. Submit two fictional blood requests, one with public mobile sharing enabled and one without. Save their tracking codes.
5. Log out. Open the homepage and confirm both requests appear but only the opted-in open request has a clickable mobile number. No requester name or tracking code is displayed.
6. Sign in as the donor. Accept a matching request; if the requester selected the separate consent for accepted donors, requester contact becomes visible there.
7. In a test database, update one fictional request's creation date to eight days ago (as an administrator in MySQL Workbench), then reload the homepage. It must disappear from the public list but remain available for the administrator.
8. Admin: add or modify a donation record. Set status Completed to make the donor's printable demo record available. Export CSV and test editing and deletion of fictional records.
9. In the Admin requests screen, choose the public contact consent withdrawal checkbox for an opted-in request. Save and check the public card no longer shows the number. Editing a mobile number also revokes public sharing.

## Important limits

This is a learning prototype, not a production medical service. No actual medical eligibility determination, blood-component compatibility, identity verification, SMS/email or clinical emergency handling. Donor listings are self-reported, not identity-verified or medically screened. Do not use real personal/health information. For real deployment, add HTTPS, secure session-cookie configuration, rate limiting, robust audit logs, data retention/deletion and compliance review, professional clinical validation, secure account recovery, and an independent security assessment. The sample administrator is configured via environment, not stored as a database user.

The project requires Eclipse Web Tools, Java 21, Tomcat 9, MySQL and a manually installed Connector/J JAR to build and run. Where those are unavailable, source-level validation does not establish an end-to-end deployment or database integration test.
