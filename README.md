# JAFARIYEH — QUADRANS VI

**Time · Cosmos · Harmony**

An initial native Android Studio project for the JAFARIYEH app. The dial uses the six-position Persian numeral convention: ۶ at 12 o'clock, then ۱, ۲, ۳, ۴, ۵ clockwise.

## Current prototype
- Native Android app written in Kotlin.
- Custom-drawn astronomical dial in navy, turquoise, ivory and antique gold.
- Separate daily and annual moving markers.
- Four seasonal labels.

## Important calculation note
The current moving markers are provisional: the daily marker follows the civil day from midnight to midnight, and the annual marker follows the Gregorian year. These are demonstration conventions, not confirmed final QUADRANS VI rules. Seasonal boundaries and the daily quadrant definition still need to be specified.

## Build
Open this folder in Android Studio, allow Gradle sync, then select **Build > Build Bundle(s) / APK(s) > Build APK(s)**.

Package: `org.jafariyeh.quadransvi`
