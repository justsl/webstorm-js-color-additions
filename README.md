# JS Color Additions

Set the color and font style of JavaScript and TypeScript tokens in **Settings → Editor → Color Scheme → JavaScript Additions**. The settings are saved with the active color scheme.

![JavaScript Additions color scheme settings](.github/readme/screenshot.png)

## Build and verify

Use JDK 25. On Windows, replace `./gradlew` with `.\gradlew.bat`.

```sh
./gradlew test verifyPluginStructure verifyPlugin
./gradlew buildPlugin
```

The installable archive is in `build/distributions/`. In WebStorm 2026.2 or later, open **Settings → Plugins → Install Plugin from Disk** and select the ZIP. Restart WebStorm if prompted. Plugin Verifier checks WebStorm 2026.2 and 2026.3.0.1.

Run `./gradlew runIde` to open an isolated WebStorm instance with the plugin. To reuse local WebStorm installations, pass `-PwebstormHome=/path/to/WebStorm-2026.2` and `-PlatestWebstormHome=/path/to/WebStorm-2026.3.0.1`.

## Marketplace

Upload the ZIP through JetBrains Marketplace for the first release. For subsequent releases, `./gradlew publishPlugin` uses `PUBLISH_TOKEN`. To sign the ZIP, run `./gradlew signPlugin` with `CERTIFICATE_CHAIN`, `PRIVATE_KEY`, and `PRIVATE_KEY_PASSWORD`.

The adapted highlighting code carries the original [MIT notices](src/main/resources/META-INF/LICENSE), included in the plugin archive.
