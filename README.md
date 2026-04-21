# Original plugin 
https://www.npmjs.com/package/cordova-honeywell-scanner-simplified

I have just copied all the code from above source and added extra properties as per my need. Original plugin was not ale to scan EAN-13 and some more. I enabled almost everyting.

**Tested on CT60 9.0**

**Works with Capacitor and React project as well**

**So all credit goes to the original one.**

Requirements
------------

- Cordova `>= 12.0.0`
- cordova-android `>= 12.0.0`
- JDK 17 (Java 17) for building

Older Cordova / cordova-android releases use Gradle versions that do not
support Java 17 and will fail to build this plugin.

Security
--------

This plugin ships the Honeywell AIDC SDK as a vendored binary JAR at
`src/android/libs/DataCollection.jar` because Honeywell does not currently
publish the SDK to a public Maven repository. Before building or publishing,
verify the JAR matches the expected SHA-256 hash documented in
[`CHECKSUMS.md`](./CHECKSUMS.md):

```sh
sha256sum src/android/libs/DataCollection.jar
```

If the hash does not match the value in `CHECKSUMS.md`, do not trust the
binary. See `CHECKSUMS.md` for the upstream source and version metadata.

Install
-------

Ionic: `ionic cordova plugin add cordova-honeywell-plugin`

Cordova: `cordova plugin add cordova-honeywell-plugin`

Capacitor: `npm i cordova-honeywell-plugin` 

Usage & implementation exactly like original one
-----

Call `.listen` to capture scans using the device's physical buttons. Call `.scan` within your application to enable a "software" triggerd scan. You can disable the capturing by calling `.release` and enable it back by calling `.claim` followed by `.listen` method. You can also simulate a softare button to enable the reader behaving in the same way as the hardware scan button(s).

TIP: In Ionic, in order to access the `window` property, you may need to add `window: any = window` just above your constructor.

### Enable listener
```javascript
window.plugins.honeywell.listen(function(data) {
  console.log('Scanned: ' + data);
}, function (error) => {
  console.log('Error occured: ' + error);
});
```

### Disable listener
```javascript
function disable() {
  window.plugins.honeywell.release();
}
```

### Re-enable listener after being disabled (.release)
```javascript
function enable() {
  window.plugins.honeywell.claim(function(){
    window.plugins.honeywell.listen(function(data) {
      console.log('Scanned: ' + data);
    }, function (error) => {
      console.log('Error occured: ' + error);
    });
  });
}
```
