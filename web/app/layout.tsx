import type { Metadata } from "next";

const SITE_URL = process.env.NEXT_PUBLIC_SITE_URL || "https://creativeempirestudios.co.ke";

export const metadata: Metadata = {
  metadataBase: new URL(SITE_URL),
  title: {
    default: "CREATIVE EMPIRE STUDIOS | Graphic Design & Branding Agency Kenya",
    template: "%s | CREATIVE EMPIRE STUDIOS"
  },
  description:
    "Official portfolio and rate card of Creative Empire Studios — graphic design, branding, logos, posters, corporate designs, and creative media in Kenya.",
  keywords: [
    "Creative Empire Studios",
    "Creative Empire Studios Kenya",
    "Creative Empire Studios graphic design",
    "Graphic Designer Kenya",
    "Branding Agency Nairobi"
  ],
  openGraph: {
    type: "website",
    locale: "en_KE",
    url: SITE_URL,
    siteName: "CREATIVE EMPIRE STUDIOS",
    title: "CREATIVE EMPIRE STUDIOS | Graphic Design & Branding",
    description:
      "Premium graphic design, brand identities, posters, corporate designs, and rate cards."
  },
  robots: {
    index: true,
    follow: true
  }
};

export default function RootLayout({ children }: { children: React.ReactNode }) {
  const jsonLd = {
    "@context": "https://schema.org",
    "@type": "ProfessionalService",
    name: "CREATIVE EMPIRE STUDIOS",
    url: SITE_URL,
    address: {
      "@type": "PostalAddress",
      addressLocality: "Nairobi",
      addressCountry: "KE"
    }
  };

  return (
    <html lang="en">
      <body style={{ backgroundColor: "#0A0A0C", color: "#FAFAFA", margin: 0, fontFamily: "system-ui, sans-serif" }}>
        <script
          type="application/ld+json"
          dangerouslySetInnerHTML={{ __html: JSON.stringify(jsonLd) }}
        />
        {children}
      </body>
    </html>
  );
}
