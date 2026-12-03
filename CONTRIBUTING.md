# Contributing

This repository distributes the Razorpay POS SDK binary, the quick start and the Android sample app. The SDK source code is maintained elsewhere, so changes here are limited to documentation, samples and release files.

## Questions and problems

- Integration questions and bug reports: open an issue (use the template) or email **pos-integrations@razorpay.com**. Never post app keys, card data or customer information; redact them from logs.
- Security problems: do not open an issue. Follow [SECURITY.md](SECURITY.md).

## Proposing a change

1. Branch from `master` and keep the change focused.
2. **Sign your commits.** The repository rejects unsigned commits.
3. Open a pull request and fill in the template. Documentation and sample changes need a review before they are merged.

Conventions:

- Examples in the README and the sample use placeholders such as `<YOUR_EXT_DEV_APP_KEY>`, never real keys. The [integration guide](https://slashdocs.razorpay.com/app/d/doc_rpkivdu4hrx4nbds) is maintained by Razorpay POS outside this repository.
- Samples never contain credentials. They read keys from a git-ignored `local.properties` or ask for them at run time.
- Do not commit build output, `node_modules`, keystores or IDE files (see `.gitignore`).

## Adding an SDK release (maintainers)

1. Copy the unchanged binary from the SDK build to `releases/<version>/razorpay-pos-payments-sdk-<version>.aar`.
2. Add its checksum to `releases/SHA256SUMS` (`cd releases && shasum -a 256 <version>/razorpay-pos-payments-sdk-<version>.aar >> SHA256SUMS`) and add a row to the table in [`releases/README.md`](releases/README.md).
3. Add the release notes to [`CHANGELOG.md`](CHANGELOG.md).
4. If the public API changed, update the quick start and the current version stated in [`README.md`](README.md), and add a [`CHANGELOG.md`](CHANGELOG.md) entry.
5. Check that the sample still builds against the new version (`./gradlew :app:assembleDebug` in `samples/android-native`).
