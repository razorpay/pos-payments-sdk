# Contributing

This repository distributes the Razorpay POS SDK binary, the quick start and the Android sample app. It is read-only: it does not take issues or pull requests from outside Razorpay POS.

- Integration questions: email **pos-integrations@razorpay.com**. Never send app keys, card data or customer information; redact them from logs.
- Security problems: follow [SECURITY.md](SECURITY.md).

## Maintainers

Changes go through a pull request from a branch of `master`, with signed commits and a review from a code owner (see [`.github/CODEOWNERS`](.github/CODEOWNERS)).

Conventions:

- Examples in the README and the sample use placeholders such as `<YOUR_EXT_DEV_APP_KEY>`, never real keys. The [integration guide](https://slashdocs.razorpay.com/app/d/doc_rpkivdu4hrx4nbds) is maintained by Razorpay POS outside this repository.
- Samples never contain credentials. They read keys from a git-ignored `local.properties` or ask for them at run time.
- Do not commit build output, `node_modules`, keystores or IDE files (see `.gitignore`).

## Adding an SDK release

1. Copy the unchanged binary from the SDK build to `releases/<version>/razorpay-pos-payments-sdk-<version>.aar`.
2. Add its checksum to `releases/SHA256SUMS` (`cd releases && shasum -a 256 <version>/razorpay-pos-payments-sdk-<version>.aar >> SHA256SUMS`) and add a row to the table in [`releases/README.md`](releases/README.md).
3. Add the release notes to [`CHANGELOG.md`](CHANGELOG.md).
4. If the public API changed, update the quick start and the current version stated in [`README.md`](README.md), and add a [`CHANGELOG.md`](CHANGELOG.md) entry.
5. Check that the sample still builds against the new version (`./gradlew :app:assembleDebug` in `samples/android-native`).
