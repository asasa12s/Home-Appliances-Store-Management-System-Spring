# Home Appliances Store

## Run on Windows

1. Copy the entire **Home Appliances Store** folder to a Windows 10 or 11 x64 PC. Keep `_redist`, `database`, and `dist` alongside the launchers.
2. Double-click **Start Store.cmd**. On first launch it extracts the bundled Java, Tomcat, and MariaDB distributions, creates the store database, and opens [the storefront](http://localhost:8081/home-appliances-store/).
3. Sign in with a customer or administrator account from **Login Details.txt**. Checkout creates a local test order. Use sample card details in the checkout form.
4. Double-click **Stop Store.cmd** to stop the web server and database. Start Store reuses the saved data on the next launch.

The app binds to this computer's loopback interface. Tomcat uses port **8081**, MariaDB uses **3307**, and Tomcat uses **8006** for shutdown. The launcher reports conflicts if another application occupies one of these ports.

If Windows reports a missing Visual C++ runtime DLL, run the bundled Microsoft installer `_redist/VC_redist.x64.exe`, then launch the store again. The packaged WAR includes the Java libraries. The existing storefront loads jQuery, fonts, icons, and some images from external providers, so use an internet connection for the full browser experience.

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
