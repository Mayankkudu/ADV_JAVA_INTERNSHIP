# Day 02 — Jakarta Servlet Web Application (`MyApp_Assignement`)

Maven WAR project built with Java 21 and Jakarta Servlet API 6.0.0.

## Project Highlights
- **Build configuration:** `MyApp_Assignement/pom.xml` (`com.demo:MyApp:1.0`, `war` packaging, Java 21)
- **Servlets (`src/main/java`):**
  - Basics & Lifecycle: `HelloServlet.java`, `XmlHelloServlet.java`, `LifeCycleServlet.java`, `InfoServlet.java`, `GreetServlet.java`
  - Navigation & Error Handling: `RedirectServlet.java`, `ErrorServlet.java`, `HeaderServlet.java`, `FooterServlet.java`
  - Context Attributes: `SetAttributeServlet.java`, `GetAttributeServlet.java`, `RemoveAttributeServlet.java`
  - Cookies & Sessions: `CookieServlet.java`, `VisitServlet.java`, `LoginServlet.java`, `LogoutServlet.java`, `SessionLoginServlet.java`, `RegisterServlet.java`, `WelcomeServlet.java`, `DashboardServlet.java`, `AdminServlet.java`, `StatsServlet.java`
  - Filters & Listeners: `AuthFilter.java`, `LogFilter.java`, `AppListener.java`
- **Web resources (`src/main/WebApp`):** `index.html`, `login.html`, `register.html`, `attributes.html`, `notfound.html`, `WEB-INF/web.xml`
