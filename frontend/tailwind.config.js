/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{js,jsx}'],
  theme: {
    extend: {
      colors: {
        ink: {
          50: '#F8F8FC',
          100: '#EFEEF9',
          200: '#DCDAF0',
          300: '#B8B4DE',
          400: '#8A84B8',
          500: '#5F5A8C',
          600: '#413D66',
          700: '#2B2847',
          800: '#1A1830',
          900: '#0F0D1E',
        },
        // "brand" - the primary indigo/violet accent, used for gradients, CTAs, and links.
        brand: {
          50: '#F1EEFF',
          100: '#E1DBFF',
          200: '#C4B8FF',
          300: '#A088FF',
          400: '#7C5CFA',
          500: '#6236E0',
          600: '#4E28B8',
          700: '#3B1D8C',
        },
        grade: {
          strong: '#1B9C6E',
          mid: '#D68A0C',
          weak: '#DB4B5C',
        },
        paper: '#FCFBFF',
      },
      fontFamily: {
        sans: ['"Plus Jakarta Sans"', 'ui-sans-serif', 'system-ui', 'sans-serif'],
        mono: ['"JetBrains Mono"', 'ui-monospace', 'monospace'],
      },
      backgroundImage: {
        'brand-gradient': 'linear-gradient(135deg, #7C5CFA 0%, #A855F7 50%, #EC4899 100%)',
        'brand-gradient-soft': 'linear-gradient(135deg, #F1EEFF 0%, #FCE7F3 100%)',
      },
    },
  },
  plugins: [],
};
