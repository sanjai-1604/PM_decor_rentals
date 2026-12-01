# PM Decoration & Rental Manager

A complete starter Android project for a PM Decoration & Rental shop.

## What this app does
- Dashboard with total/available/rented vessels and chairs
- New rental form
- Customer name, phone, address
- Rental start date and number of days
- Automatic return date
- Quantity validation so you cannot rent more than available
- Active rentals
- Mark rental as returned
- Customer search
- Inventory management
- Rental history
- Local Room database (data remains after closing the app)

## Requirements
- Android Studio Ladybug or newer
- Android SDK 35
- Internet only for the first Gradle dependency download

## Open the project
1. Install Android Studio from the official Android developer website.
2. Extract this ZIP.
3. Open Android Studio -> Open.
4. Select the extracted `PMRentalManager` folder.
5. Wait for Gradle Sync.
6. Run on an Android phone/emulator.

## Build APK
Android Studio:
Build -> Generate App Bundles or APKs -> Generate APKs

The debug APK will normally be under:
app/build/outputs/apk/debug/app-debug.apk

For a release APK:
Build -> Generate Signed App Bundle / APK -> APK
Create a keystore, choose release, and build.

## Change shop name
Open:
app/src/main/res/values/strings.xml

Change:
PM Rental Manager
PM Decoration & Rental

## Change default inventory
Open:
app/src/main/java/com/pm/rentalmanager/data/AppDatabase.kt

Change the initial 100/100 values if required.

## Future upgrades
- More rental items: plates, cups, tables, decoration props, etc.
- Item-wise rental price
- Customer photo/ID
- Advance payment and balance
- Invoice/receipt PDF
- WhatsApp sharing
- Backup/restore
- Cloud sync
- Multiple staff accounts
- Daily/monthly income reports
- Barcode/QR inventory
- Low-stock alerts
- Calendar of upcoming returns
