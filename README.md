# OffPay

*Android app for UPI payments without internet, over `*99#` USSD and UPI 123PAY.*

- **Package:** `com.offpay.icc`
- **Version:** 1.0.0 (versionCode 1)
- **Min Android:** 10 (API 29)

## What it does

- **Scan QR → `*99#` USSD.** Scan a UPI QR code and follow your bank's USSD menu.
- **Pay Contact → UPI 123PAY.** Pick a contact or paste a number, enter the amount, and follow the voice-call flow with an on-screen guide.
- **Local history.** Payment results from matching bank SMS are kept on the phone in app-private local storage (SharedPreferences, JSON). No database, no server, no account.

Your bank handles the payment. OffPay never holds money or reads your UPI PIN.

## Design

UI palette follows `DESIGN.md` (leaf green `#318616`, yellow `#f8cb46`, light grey canvas, 12dp tiles).

## Build

```bash
./gradlew testDebugUnitTest
./gradlew assembleRelease -PallowNoMetrics   # needs keystore.properties (see keystore.properties.example)
```

The release keystore and `keystore.properties` are never committed.

## License

Apache License 2.0. OffPay is a modified version of
[Flowpay "Payments Without Internet"](https://github.com/Flowpayup/Payments-Without-Internet)
(Copyright 2026 Flowpay). See `LICENSE` and `NOTICE`.
