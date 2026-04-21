# Vendored binary checksums

This plugin ships one third-party binary that is not fetched from a package
registry at build time. Consumers should verify the hashes below before
trusting a checkout of this repository.

## `src/android/libs/DataCollection.jar`

Honeywell AIDC (Automatic Identification and Data Capture) SDK. Provides the
`com.honeywell.aidc.*` API used by `HoneywellScannerPlugin.java` to talk to the
integrated barcode scanner on Honeywell Android devices (CT50, CT60, D75E,
etc.).

| Field | Value |
| --- | --- |
| File | `src/android/libs/DataCollection.jar` |
| Size | 48307 bytes |
| SHA-256 | `ce0564cfbbea0af6c28178ce5756637269168952ad07ad38d95d6fb3e13ace45` |
| Source | Honeywell Mobility SDK for Android (Data Collection). The exact upstream version is not stamped into the JAR manifest; this copy was imported via commit `cf74cf8` ("Added latest jar file from SDK"). |
| Upstream | https://developer.honeywell.com (Honeywell Developer Portal, Mobility SDK for Android) |

### Verifying the JAR

From the repository root:

```sh
sha256sum src/android/libs/DataCollection.jar
```

The output must match the `SHA-256` value above. If it does not, do not build
or publish this plugin; open an issue instead.

### Why not pull this from Maven?

At the time of writing, the Honeywell AIDC SDK is not available on Maven
Central and there is no publicly reachable Honeywell Maven repository that
hosts it. Once Honeywell publishes the SDK to Maven, the JAR should be removed
and replaced with a Gradle `implementation` dependency in
`src/android/build-extras.gradle`.
