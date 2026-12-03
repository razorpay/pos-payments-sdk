# Security policy

## Reporting a vulnerability

Please **do not open a public issue** for a security problem.

Report it to **disclosures@razorpay.com**, following Razorpay's [Responsible Disclosure policy](https://razorpay.com/responsible-disclosure/).

Include the SDK version, a description of the problem and steps to reproduce it. Never include real app keys, card data or customer information; use EXT-DEV credentials.

## Supported versions

Security fixes are made to the latest SDK version only. Please upgrade to the version listed in the [changelog](CHANGELOG.md) before reporting.

## Keeping your keys safe

* Never commit your app keys. The sample reads them from a git-ignored `local.properties`.
* Treat your production app key like a password; ask Razorpay POS to rotate it if it may have leaked.
