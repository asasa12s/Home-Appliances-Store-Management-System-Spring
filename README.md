# Home Appliances Store

## Run on Windows

1. Install JDK 17 or a compatible Java 17 distribution.
2. Install and configure MariaDB.
3. Configure the database connection settings according to your local MariaDB installation.
4. Build the application using Maven 3.9 or a compatible version.
5. Deploy the generated WAR file to a compatible Apache Tomcat server.
6. Open the application in your browser using the configured local server address.

**Note:** The `_redist/` directory containing bundled runtime distributions is excluded from this repository. Java, MariaDB, Maven, and Tomcat must be installed separately.


## Files and data

| Location | Contents |
|---|---|
| `dist/home-appliances-store.war` | Ready-to-run application |
| `_redist/` | Windows x64 OpenJDK 17, MariaDB 11.4, Tomcat 10.1, Maven 3.9, and archive checksums. Tomcat 9 is also included for the original project. |
| `database/schema.sql` | Fresh-install schema, 15 catalog products, sample messages, and both demo accounts |
| `%LOCALAPPDATA%\HomeAppliancesStore` | Per-Windows-user runtime, database, uploaded profile pictures, local connection settings, and logs |

After stopping the store, back up the entire per-user runtime folder to retain its data and local credentials. The packaged project distributes the demo database seed. A fresh installation creates its own database credentials.

## Project structure

The Struts 2 front controller handles storefront pages, cart operations, order submission, and administration. Public JSP addresses and form URLs are configured in `WEB-INF/web.xml` and `src/main/resources/struts.xml`. JSP templates, images, styles, and browser scripts are in `src/main/webapp`.

Spring creates and injects the account and checkout services. Its MVC dispatcher handles account requests and the JSON endpoints under `/api/`. Spring manages checkout as a single database transaction. The MyBatis interface is `com.appliances.data.StoreMapper` and its SQL is in `src/main/resources/com/appliances/data/StoreMapper.xml`.

## Rebuild after source changes

The regular launcher uses the supplied WAR. To rebuild, use JDK 17 and Maven 3.9. The following PowerShell commands run from the project folder after a first launch. Maven downloads build dependencies on the first rebuild.

```powershell
$runtime = Join-Path $env:LOCALAPPDATA 'HomeAppliancesStore'
$env:JAVA_HOME = Join-Path $runtime 'jdk-17.0.21.1+2'
tar.exe -xf '_redist/apache-maven-3.9.11.zip' -C $runtime
& (Join-Path $runtime 'apache-maven-3.9.11/bin/mvn.cmd') clean package
if ($LASTEXITCODE -ne 0) { throw 'Build failed' }
& '.\Stop Store.cmd'
Copy-Item -LiteralPath 'target/home-appliances-store.war' -Destination 'dist/home-appliances-store.war' -Force
& '.\Start Store.cmd'
```
