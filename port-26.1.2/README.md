# Sable Companion for Minecraft 26.1.2

Unofficial NeoForge port of Sable Companion 1.6.0. Requires Minecraft 26.1.2 and Java 25. The source and original MIT license are credited in `UPSTREAM.md` and `LICENSE`.

The port updates chunk-coordinate access for 26.1.2 and fixes a fallback distance calculation that previously ignored the Y and Z coordinates. The dedicated-server fixture verified service discovery, fallback behavior, three-dimensional distances, pose transformations, and pose serialization. An isolated client fixture verified service discovery, client-level access, and fallback position and distance behavior.

Standalone fallback checks run without Sable. The matching native Sable port also passed packaged client, dedicated server, native physics and saved-structure reload checks with this companion installed.

To build, select Java 25 and run `./port-26.1.2/gradlew -p port-26.1.2 build`. Test fixtures use `-PportVerify` and disposable run directories under `.local`; the server fixture requires a loopback-only, ephemeral-port `server.properties` and EULA acceptance. Test-only classes are not included in the release JAR.
