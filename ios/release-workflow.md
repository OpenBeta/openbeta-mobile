# iOS Release Workflow

This document covers how to release the iOS app to the App Store using Fastlane.

Code signing uses a manually exported certificate and provisioning profile stored as GitHub Secrets. The App Store Connect API key is used for authentication with Apple.

> **Note:** Since this is an Individual Apple Developer account, only the account holder (e.g. Viet Nguyen) can generate and export signing assets. These must be refreshed once a year when the Apple Distribution certificate expires.

---

## Access Requirements

Apple uses two separate portals with independent role systems that share the same Apple ID login.

**Apple Developer Portal** (developer.apple.com) controls certificates, App IDs, devices, and provisioning profiles.

**App Store Connect** (appstoreconnect.apple.com) controls app metadata, builds, and App Store submissions.

| Task | Developer Portal | App Store Connect |
|---|---|---|
| Create App ID / Bundle ID | ✓ | |
| Generate distribution certificate | ✓ | |
| Create provisioning profile | ✓ | |
| Create API keys for CI | | ✓ |
| Upload builds | | ✓ |
| Submit for App Store review | | ✓ |

For most contributors, access to neither portal is needed. They build locally with their own Apple ID. Only the account holder needs access to both.

---

## Prerequisites

The following must be in place before any release can run:

- The app is registered in App Store Connect with bundle ID `io.openbeta`
- An App Store Connect API key exists (Key ID, Issuer ID, `.p8` file)
- A valid App Store Distribution certificate and provisioning profile have been exported and stored as GitHub Secrets (`APP_STORE_CERT`, `APP_STORE_CERT_PASSWORD`, `APP_STORE_PROFILE`)
- The API key is stored as GitHub Secrets (`APP_STORE_CONNECT_KEY_ID`, `APP_STORE_CONNECT_ISSUER_ID`, `APP_STORE_CONNECT_API_KEY_CONTENT`)
- The `io.openbeta` App ID has the **Associated Domains** capability enabled, and the provisioning profile was generated after enabling it (the app's entitlements declare `applinks:openbeta.io`, so signing fails without it)
- Ruby is installed locally at the version in `ios/.ruby-version` (for example `rbenv install`), and Fastlane at the version pinned in `Gemfile.lock` (run `bundle install` in `ios/`)

See `fastlane/Fastfile` for lane definitions and `.github/workflows/deploy-ios.yml` for the CI workflow.

---

## First-Time Setup

The release workflow needs six iOS signing and App Store Connect secrets, in addition to the app secrets it shares with CI and the Android workflow (`TYPE_SENSE_API_KEY`, `MAP_TILER_KEY`, `AUTH_PROD_SECRET`). Add them at **Settings → Secrets and variables → Actions → New repository secret**. They must be *repository* secrets: the workflow does not name a GitHub Environment, so environment secrets are not visible to it. The workflow checks for all six at the start and fails with the name of any that is missing.

| Secret | Value | Where it comes from |
|---|---|---|
| `APP_STORE_CONNECT_KEY_ID` | Key ID, for example `ABC123DEFG` | App Store Connect API key (below) |
| `APP_STORE_CONNECT_ISSUER_ID` | Issuer ID (a UUID) | App Store Connect API key (below) |
| `APP_STORE_CONNECT_API_KEY_CONTENT` | Base64-encoded `.p8` file | App Store Connect API key (below) |
| `APP_STORE_CERT` | Base64-encoded `.p12` file | Signing assets (below) |
| `APP_STORE_CERT_PASSWORD` | Password chosen when exporting the `.p12` | Signing assets (below) |
| `APP_STORE_PROFILE` | Base64-encoded `.mobileprovision` file | Signing assets (below) |

### App Store Connect API key

1. Go to [App Store Connect → Users and Access → Integrations → App Store Connect API](https://appstoreconnect.apple.com/access/integrations/api) and open **Team Keys**. On an Individual account the account holder may first have to request access to the API on this page.
2. Click **+**, name the key (for example `GitHub Actions`), and give it the **App Manager** role, which can upload builds and submit them for review.
3. Copy the **Issuer ID** shown above the key list. This is `APP_STORE_CONNECT_ISSUER_ID`.
4. Copy the new key's **Key ID** from the list. This is `APP_STORE_CONNECT_KEY_ID`.
5. Download the key (`AuthKey_<Key ID>.p8`). Apple only lets you download it once, so keep it somewhere safe.
6. Base64-encode the file and store the result as `APP_STORE_CONNECT_API_KEY_CONTENT`:
   ```bash
   base64 -i AuthKey_ABC123DEFG.p8 | pbcopy
   ```

The API key does not expire, so it is not part of the annual rotation. Revoke and replace it if it is ever exposed.

### Signing assets

Create the distribution certificate and provisioning profile, and store them as `APP_STORE_CERT`, `APP_STORE_CERT_PASSWORD`, and `APP_STORE_PROFILE`, by following steps 2 to 6 of [Annual Certificate Rotation](#annual-certificate-rotation). The first-time procedure is the same as a rotation, except that there is no old certificate to revoke and no existing profile to delete. Enable the Associated Domains capability on the `io.openbeta` App ID before creating the profile, because the app's entitlements declare `applinks:openbeta.io`.

---

## Releasing via GitHub Actions

iOS releases are tagged independently from Android using the format `ios-vX.Y.Z`.

1. Publish a GitHub Release with a new `ios-vX.Y.Z` tag, either from **Releases → Draft a new release** or with the CLI:
   ```bash
   gh release create ios-v1.0.0 --title "[iOS] v1.0.0" --generate-notes
   ```
2. Publishing the release triggers the **Deploy iOS** workflow, which builds the app and submits it to App Store review. Pushing a tag on its own does not trigger it.

To trigger manually or do a **dry run** (build only, no upload):
- Go to **Actions → Deploy iOS → Run workflow**
- Check **dry_run** to build without submitting

Once Apple approves the review, the release must be **manually published** in App Store Connect. It will not go live automatically.

---

## Releasing Locally

To run a release from your machine, ensure the following environment variables are set (e.g. via a gitignored `.env` file):

```
APP_STORE_CONNECT_KEY_ID=...
APP_STORE_CONNECT_ISSUER_ID=...
APP_STORE_CONNECT_API_KEY_CONTENT=...   # base64-encoded .p8
APP_STORE_CERT=...                      # base64-encoded .p12
APP_STORE_CERT_PASSWORD=...
APP_STORE_PROFILE=...                   # base64-encoded .mobileprovision
CERT_PATH=/tmp/cert.p12
PROFILE_PATH=/tmp/profile.mobileprovision
```

Decode the signing assets, then run Fastlane:

```bash
echo "$APP_STORE_CERT" | base64 --decode > /tmp/cert.p12
echo "$APP_STORE_PROFILE" | base64 --decode > /tmp/profile.mobileprovision
cd ios && bundle exec fastlane release
```

On CI, Fastlane creates a temporary keychain for the certificate (`setup_ci`). On your machine it imports the certificate into your login keychain instead, and asks for your login keychain password the first time so that `codesign` can use the key without a prompt.

---

## Annual Certificate Rotation

> NOTE: In the future, we should be able to streamline this using `fastlane match`. These are the manual steps required to get us off the ground without also requiring a new private repo for managing certificates and profiles.

Apple Distribution certificates expire after one year. When that happens, the account holder must regenerate the certificate, export it, and update GitHub Secrets.

### 1. Revoke the expired certificate (optional but recommended)

1. Go to [developer.apple.com → Certificates](https://developer.apple.com/account/resources/certificates/list)
2. Find the expired **Apple Distribution** certificate and revoke it

### 2. Generate a Certificate Signing Request (CSR)

Before creating a certificate, you need a CSR from your Mac:

1. Open **Keychain Access**
2. Go to **Keychain Access → Certificate Assistant → Request a Certificate From a Certificate Authority**
3. Enter your Apple ID email, leave CA Email blank, and select **Saved to disk**
4. Save the `.certSigningRequest` file somewhere accessible

### 3. Generate a new certificate

1. Go to [developer.apple.com → Certificates](https://developer.apple.com/account/resources/certificates/list) and click **+**
2. Select **Apple Distribution** and click **Continue**
3. Upload the `.certSigningRequest` file from the previous step
4. Download the new `.cer` file and double-click it to install it into Keychain Access

### 4. Export the certificate as a `.p12`

1. Open **Keychain Access** and navigate to login > Certificates category.
2. Find the new **Apple Distribution: [name]** certificate (it will have a private key nested under it)
3. Right-click the certificate and choose **Export**
4. Save as a `.p12` file and set a strong password when prompted (this becomes `APP_STORE_CERT_PASSWORD`)

### 5. Regenerate the provisioning profile

Revoking a certificate invalidates all provisioning profiles that used it. You must create a new one:

1. Go to [developer.apple.com → Profiles](https://developer.apple.com/account/resources/profiles/list)
2. Delete or edit the existing App Store profile for OpenBeta
3. Create a new Distribution > **App Store Connect** profile for OpenBeta
4. Select the certificate you created in the previous step
5. Review, name and generate the new OpenBeta distribution profile.
6. Download the new `.mobileprovision` file.

### 6. Update GitHub Secrets

Base64-encode both files and update the secrets at **Settings → Secrets and variables → Actions**:

```bash
base64 -i Certificates.p12 | pbcopy        # update APP_STORE_CERT
base64 -i OpenBeta.mobileprovision | pbcopy # update APP_STORE_PROFILE
```

Update the following secrets:

| Secret | Updated value |
|---|---|
| `APP_STORE_CERT` | New base64-encoded `.p12` |
| `APP_STORE_CERT_PASSWORD` | Password set in step 4 (if changed) |
| `APP_STORE_PROFILE` | New base64-encoded `.mobileprovision` |

No changes to the Fastfile, workflow, or API key are needed.
