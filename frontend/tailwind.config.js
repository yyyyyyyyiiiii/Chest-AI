/** @type {import('tailwindcss').Config} */
export default {
  content: [
    "./index.html",
    "./src/**/*.{vue,js,ts,jsx,tsx}",
  ],
  theme: {
    extend: {
      colors: {
        // Dark Medical Tech 色彩规范
        'slate': {
          900: '#0f172a',  // 主背景色
          800: '#1e293b',  // 卡片背景
          700: '#334155',
          600: '#475569',
          500: '#64748b',
          400: '#94a3b8',  // 正文颜色
          300: '#cbd5e1',
          200: '#e2e8f0',
          100: '#f1f5f9',
          50: '#f8fafc',   // 标题颜色
        },
        'electric': {
          blue: '#3b82f6',     // 主色/强调色
          'blue-light': '#60a5fa',
          'blue-dark': '#2563eb',
        },
        'status': {
          success: '#10b981',  // 翡翠绿
          warning: '#f59e0b',  // 琥珀黄
          danger: '#ef4444',   // 玫瑰红
        }
      },
      fontFamily: {
        'sans': ['Inter', 'Roboto', 'system-ui', 'sans-serif'],
        'mono': ['JetBrains Mono', 'Fira Code', 'monospace'],
      },
      borderRadius: {
        'xl': '12px',
        '2xl': '16px',
        '3xl': '24px',
      },
      boxShadow: {
        'glass': '0 10px 30px -10px rgba(0, 0, 0, 0.5)',
        'glow': '0 0 20px rgba(59, 130, 246, 0.3)',
        'glow-lg': '0 0 40px rgba(59, 130, 246, 0.4)',
      },
      backdropBlur: {
        'xs': '2px',
      },
      animation: {
        'pulse-slow': 'pulse 3s cubic-bezier(0.4, 0, 0.6, 1) infinite',
        'glow': 'glow 2s ease-in-out infinite alternate',
      },
      keyframes: {
        glow: {
          '0%': { boxShadow: '0 0 5px rgba(59, 130, 246, 0.2)' },
          '100%': { boxShadow: '0 0 20px rgba(59, 130, 246, 0.4)' },
        }
      }
    },
  },
  plugins: [],
}
