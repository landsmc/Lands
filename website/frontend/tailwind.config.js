/** @type {import('tailwindcss').Config} */
module.exports = {
  content: [
    "./src/pages/**/*.{js,ts,jsx,tsx}",
    "./src/components/**/*.{js,ts,jsx,tsx}",
  ],
  theme: {
    extend: {
      colors: {
        'minecraft-green': '#55FF55',
        'minecraft-dark': '#1E1E1E',
        'minecraft-gray': '#7D7D7D',
      },
      fontFamily: {
        'minecraft': ['"Minecraft"', 'sans-serif'],
      },
    },
  },
  plugins: [],
} 