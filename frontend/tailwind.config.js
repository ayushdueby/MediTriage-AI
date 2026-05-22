/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{js,jsx}'],
  theme: {
    extend: {
      colors: {
        medical: {
          blue: '#1e40af',
          lightblue: '#3b82f6',
          teal: '#0d9488',
        }
      }
    },
  },
  plugins: [],
}
