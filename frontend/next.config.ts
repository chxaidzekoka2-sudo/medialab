import type { NextConfig } from "next";

const nextConfig: NextConfig = {
  cacheComponents: true,
  partialPrefetching: true,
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

export default nextConfig;
