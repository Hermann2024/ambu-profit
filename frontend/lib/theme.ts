// Theme & Design System
export const theme = {
  colors: {
    primary: "#667eea",
    secondary: "#764ba2",
    accent: "#f093fb",
    success: "#22c55e",
    warning: "#f59e0b",
    danger: "#ef4444",
    info: "#3b82f6",

    // Dark mode
    dark: {
      bg: "#0f172a",
      surface: "#1e293b",
      surface_light: "#334155",
      text: "#e2e8f0",
      text_secondary: "#94a3b8",
      border: "rgba(148, 163, 184, 0.1)",
    },

    // Light mode
    light: {
      bg: "#f8fafc",
      surface: "#ffffff",
      surface_light: "#f1f5f9",
      text: "#1e293b",
      text_secondary: "#64748b",
      border: "rgba(148, 163, 184, 0.2)",
    },
  },

  spacing: {
    xs: "0.25rem",
    sm: "0.5rem",
    md: "1rem",
    lg: "1.5rem",
    xl: "2rem",
    "2xl": "3rem",
  },

  radius: {
    sm: "0.375rem",
    md: "0.5rem",
    lg: "1rem",
    xl: "1.5rem",
    full: "9999px",
  },

  shadows: {
    sm: "0 1px 2px 0 rgba(0, 0, 0, 0.05)",
    md: "0 4px 6px -1px rgba(0, 0, 0, 0.1)",
    lg: "0 10px 15px -3px rgba(0, 0, 0, 0.1)",
    xl: "0 20px 25px -5px rgba(0, 0, 0, 0.1)",
    glow: "0 0 20px rgba(102, 126, 234, 0.3)",
    glow_bright: "0 0 40px rgba(102, 126, 234, 0.6)",
  },

  transitions: {
    fast: "150ms ease-in-out",
    normal: "300ms ease-in-out",
    slow: "500ms ease-in-out",
  },

  gradients: {
    primary: "linear-gradient(135deg, #667eea 0%, #764ba2 50%, #f093fb 100%)",
    success: "linear-gradient(135deg, #22c55e 0%, #16a34a 100%)",
    warning: "linear-gradient(135deg, #f59e0b 0%, #d97706 100%)",
    danger: "linear-gradient(135deg, #ef4444 0%, #dc2626 100%)",
  },
};

export type Theme = typeof theme;