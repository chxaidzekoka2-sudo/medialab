import type { NextConfig } from "next";

const nextConfig: NextConfig = {
  // ბრაუზერი ბექს /api-ით მიმართავს, Next.js კი მოთხოვნას ბექზე გადაამისამართებს.
  async rewrites() {
    return [{ source: "/api/:path*", destination: `${process.env.BACKEND_URL}/api/:path*` }];
  },
};

export default nextConfig;
