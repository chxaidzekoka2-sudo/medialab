import type { NextConfig } from "next";
import createNextIntlPlugin from "next-intl/plugin";

const nextConfig: NextConfig = {
  cacheComponents: true,
  partialPrefetching: true,
  experimental: {
    // /api-ზე გადამისამართებისას 50 MB-იანი PDF არ უნდა მოიჭრას (ნაგულისხმევი ზღვარი 10 MB-ია).
    proxyClientMaxBodySize: "51mb",
    // ნელი ინტერნეტით დიდი ფაილის ატვირთვა 30 წამზე მეტხანს გრძელდება.
    proxyTimeout: 300_000,
  },
  // Tailwind-ის დამუშავება. ამის გარეშე სტილები არ იტვირთება.
  turbopack: {
    rules: {
      "*.css": {
        loaders: ["@tailwindcss/turbopack"],
        as: "*.css",
      },
    },
  },
  // ბრაუზერი ბექს /api-ით მიმართავს, Next.js კი მოთხოვნას ბექზე გადაამისამართებს.
  async rewrites() {
    return [{ source: "/api/:path*", destination: `${process.env.BACKEND_URL}/api/:path*` }];
  },
};

export default createNextIntlPlugin()(nextConfig);
