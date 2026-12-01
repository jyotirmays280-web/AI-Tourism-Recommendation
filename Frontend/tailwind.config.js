/** @type {import('tailwindcss').Config} */
export default {
  darkMode: 'class',
  content: ['./index.html', './src/**/*.{js,ts,jsx,tsx}'],
  theme: {
    extend: {
      colors: {
        terracotta: {
          50: '#fdf4f0',
          100: '#fbe7de',
          200: '#f6d0bf',
          300: '#eead93',
          400: '#e58262',
          500: '#de633d',
          600: '#cf4b29',
          700: '#ab3a1e',
          800: '#8b321e',
          900: '#712d1d',
          950: '#3e140d',
        },
        navy: {
          800: '#151e32',
          900: '#0f172a',
          950: '#090e1a',
        },
      },
    },
  },
  plugins: [],
};
