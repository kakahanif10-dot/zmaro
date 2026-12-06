import type { Config } from "tailwindcss";

const config: Config = {
  content: [
    "./src/pages/**/*.{js,ts,jsx,tsx,mdx}",
    "./src/components/**/*.{js,ts,jsx,tsx,mdx}",
    "./src/app/**/*.{js,ts,jsx,tsx,mdx}"
  ],
  theme: {
    extend: {
      colors: {
        coral: "#FF5A5F",
        amberWarm: "#FFB400",
        mint: "#00C48C",
        charcoal: "#1A1A2E",
        offwhite: "#FAFAFC"
      },
      boxShadow: {
        soft: "0 8px 24px rgba(26, 26, 46, 0.06)"
      },
      borderRadius: {
        card: "24px"
      }
    }
  },
  plugins: []
};

export default config;
