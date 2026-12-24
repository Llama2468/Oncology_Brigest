# Oncology Brigest v1.0

Offline-first clinical oncology & haematology PubMed reader — **verbatim NCBI PubMed E-utilities abstracts** with zero AI summarization, 10 tumour streams (45 sub-streams), 39 curated clinical journals across 6 groups, Phase I–III trial evidence tiers, and toggleable **human-only clinical evidence** filtering (ON by default).

This single repository houses **both**:

1. **Android App (`app/`)** — Native Kotlin & Jetpack Compose APK (`Oncology-Brigest-v1.0.apk`), built automatically by GitHub Actions (`.github/workflows/build-apk.yml`) and published under **Releases**.
2. **Safari & Chrome Web App (`web/`)** — Zero-build Progressive Web App (PWA) for **iPhone (Safari)**, **iPad**, **Android (Chrome)**, and desktop browsers, deployed automatically to **GitHub Pages** by `.github/workflows/deploy-web.yml`.

## Turning on the Web App (one-time setup)

After pushing this repository to GitHub:

1. Open your repository on GitHub → **Settings** → **Pages**.
2. Under **Build and deployment → Source**, choose **GitHub Actions**.
3. Run the **Deploy Web App (GitHub Pages)** workflow (or push a change inside `web/`).
4. Open the published GitHub Pages URL on your phone:
   - **iPhone (Safari):** Tap **Share** → **Add to Home Screen**.
   - **Android (Chrome):** Tap **⋮** → **Install app** (or **Add to Home screen**).

## Installing the Android APK

Go to the **Releases** tab of your GitHub repository on an Android phone and download **`Oncology-Brigest-v1.0.apk`**. It uses an isolated app ID (`com.aistudio.oncodigest.qvkxrm`) and local database (`oncodigest_v1.db`), so it installs cleanly side-by-side with Endocrine Bri-gest.

> Personal CPD reading tool — not clinical decision support.
