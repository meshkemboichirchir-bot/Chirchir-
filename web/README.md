# CREATIVE EMPIRE STUDIOS — Public SEO Website Companion

This `/web` directory contains the SEO-optimized Next.js App Router starter for the public Creative Empire Studios website, structured for Google Search indexing (`sitemap.ts`, `robots.ts`, Open Graph metadata, and Schema.org `ProfessionalService` JSON-LD).

## Setup & Deployment
1. In `/web`, install dependencies (`npm install`) and set `NEXT_PUBLIC_SITE_URL=https://yourdomain.co.ke`.
2. To connect live Android-to-Web cloud sync in the future, enable Firebase in AI Studio (or create a Firebase project with Firestore + Storage) and point both the Android app and `/web` to the same Firebase project.
3. Deploy `/web` to Vercel or Firebase Hosting and connect your custom domain + submit `/sitemap.xml` in Google Search Console.
