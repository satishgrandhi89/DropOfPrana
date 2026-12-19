# Validation performed

- All 17 complete JSP pages include their own header, footer and content, have a UTF-8 directive, and contain no JSP fragment includes. HTML symbols use numeric entities so source encoding cannot produce mojibake.
- Removed the blood bank model, DAO, admin page, navigation, search results, forms, table creation and unused stock styles. The new MySQL schema creates four tables; existing installations can use the non-destructive upgrade script.
- Java 21 source files and all 17 JSP Java scriptlet/expression blocks compiled using Java 21 and temporary minimal javax.servlet API stubs.
- Verified XML metadata, schema fields, absence of JSPF files, JavaScript and build-tool POM.
- Public-query source checks verify seven-day expiry, open-request-only public contact and no requester name or tracking code in the public projection.
- Rendered the homepage from its JSP using simulated guest/session data: both recent requests appear, and only a request with the permitted public mobile field has a phone link.
- Tested FormValidator: public sharing defaults to false even with separate donor contact consent selected, requires explicit opt-in, and administrator-edit fields do not grant public consent.
- Full Eclipse/Tomcat 9/MySQL runtime testing is still pending; dependencies and the MySQL Connector/J JAR must be configured locally. Use fictional data in the demo.

## Direct donor registration update

- Recompiled all Java sources and all JSP scriptlet/expression blocks, including index.jsp, using Java 21 and temporary minimal Servlet API stubs.
- Tested canonical email and mobile formats, including email case, spaces and Indian +91/0091/0 prefixes, and invalid input rejection.
- Tested DonorDAO against a simulated JDBC layer: duplicate registration, admin create/edit, profile edits, unchanged own contacts and database duplicate-key error handling.
- Verified active registration, active/available search, no approval gate, unique schema keys and preservation of the public request consent and seven-day filter.
- The SQL migration and the application have not been executed against a live MySQL or Tomcat installation in this environment. Back up and test locally before deploying.

## Login-first registration update

- Compiled all current Java source files and all 19 JSP scriptlet/expression blocks/pages (including index.jsp) using Java 21 and temporary minimal javax.servlet API stubs.
- Ran a servlet flow simulation using a mock database/Servlet API: direct unauthenticated registration GET and POST redirect to login without creating a donor; signup creates only an incomplete account; signup does not log in the user; duplicate normalized email/mobile are rejected; login opens registration; incomplete accounts are excluded from search/count; profile completion updates the same account; complete donors appear in search, repeated registration is redirected, and returning donors log in to their dashboard.
- Confirmed the server checks active account state and registration completion, and the DAO's SQL transition requires registered=0 and active=1.
- Verified Eclipse XML, web.xml mappings, standalone JSPs, no JavaScript or Maven files, and existing public blood request privacy/expiry logic.
- The existing database migration adds nullable donor-only columns and registration completion status; previously registered donors retain their records and credentials.
- Full Tomcat/MySQL deployment and migration execution have not been tested against a live database here. Follow README.md and use fictional test data.
