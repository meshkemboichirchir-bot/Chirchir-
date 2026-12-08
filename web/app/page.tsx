export default function HomePage() {
  return (
    <main style={{ maxWidth: 1080, margin: "0 auto", padding: "48px 24px" }}>
      <p style={{ color: "#D4AF37", letterSpacing: 2, fontSize: 12, fontWeight: 700 }}>
        CREATIVE EMPIRE STUDIOS • KENYA
      </p>
      <h1 style={{ fontSize: 44, lineHeight: 1.15, marginTop: 12 }}>
        Crafting Iconic Visual Identities That Command Attention.
      </h1>
      <p style={{ color: "#E6E1D6", fontSize: 18, maxWidth: 680 }}>
        Graphic Design, Branding, Event &amp; Campaign Posters, Corporate Identities, and Creative Media.
      </p>
      <div style={{ display: "flex", gap: 12, marginTop: 28, flexWrap: "wrap" }}>
        <a
          href="/contact"
          style={{
            backgroundColor: "#D4AF37",
            color: "#0A0A0C",
            padding: "14px 24px",
            borderRadius: 10,
            fontWeight: 700,
            textDecoration: "none"
          }}
        >
          Hire Me
        </a>
        <a
          href="/portfolio"
          style={{
            border: "1px solid #D4AF37",
            color: "#F3D578",
            padding: "14px 24px",
            borderRadius: 10,
            fontWeight: 600,
            textDecoration: "none"
          }}
        >
          Explore My Portfolio
        </a>
      </div>
    </main>
  );
}
