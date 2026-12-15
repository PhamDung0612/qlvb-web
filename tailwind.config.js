/** Tailwind chỉ áp trong khung giao diện mới (.tw); theme gộp từ thiết kế Stitch (DESIGN.md) */
module.exports = {
  "content": [
    "./src/main/webapp/app/**/*.{html,ts}"
  ],
  "important": ".tw",
  "darkMode": "class",
  "corePlugins": {
    "preflight": false
  },
  "theme": {
    "extend": {
      "colors": {
        "on-primary-fixed": "#001b3c",
        "primary-fixed": "#d5e3ff",
        "error-container": "#ffdad6",
        "on-error": "#ffffff",
        "inverse-primary": "#a8c8ff",
        "on-surface-variant": "#424751",
        "on-secondary": "#ffffff",
        "on-primary-container": "#bed4ff",
        "surface-variant": "#d3e4fe",
        "tertiary-container": "#0050d4",
        "surface-container-low": "#eff4ff",
        "inverse-surface": "#213145",
        "on-surface": "#0b1c30",
        "background": "#f8f9ff",
        "primary": "#004384",
        "surface-container-high": "#dce9ff",
        "on-background": "#0b1c30",
        "surface-tint": "#205ea9",
        "on-tertiary": "#ffffff",
        "on-secondary-container": "#1e4b85",
        "surface-bright": "#f8f9ff",
        "outline": "#727782",
        "surface-container-lowest": "#ffffff",
        "secondary-fixed": "#d6e3ff",
        "secondary-fixed-dim": "#a8c8ff",
        "primary-fixed-dim": "#a8c8ff",
        "on-primary": "#ffffff",
        "surface": "#f8f9ff",
        "on-secondary-fixed-variant": "#184781",
        "surface-container": "#e5eeff",
        "surface-dim": "#cbdbf5",
        "on-tertiary-fixed": "#00174b",
        "secondary-container": "#96bdfe",
        "tertiary-fixed": "#dbe1ff",
        "tertiary": "#003ba1",
        "secondary": "#365f9a",
        "on-tertiary-container": "#c6d2ff",
        "on-secondary-fixed": "#001b3d",
        "primary-container": "#1b5ba6",
        "error": "#ba1a1a",
        "on-error-container": "#93000a",
        "surface-container-highest": "#d3e4fe",
        "inverse-on-surface": "#eaf1ff",
        "tertiary-fixed-dim": "#b4c5ff",
        "outline-variant": "#c2c6d3",
        "on-primary-fixed-variant": "#00468a",
        "on-tertiary-fixed-variant": "#003ea8"
      },
      "borderRadius": {
        "DEFAULT": "0.25rem",
        "lg": "0.5rem",
        "xl": "0.75rem",
        "full": "9999px"
      },
      "spacing": {
        "space-md": "0.75rem",
        "space-sm": "0.5rem",
        "gutter": "1rem",
        "space-lg": "1.25rem",
        "space-xl": "2rem",
        "margin-desktop": "2rem",
        "margin": "1rem",
        "gutter-desktop": "1.5rem",
        "space-xs": "0.25rem"
      },
      "fontFamily": {
        "body-sm": ["Inter Variable", "Inter", "system-ui", "sans-serif"],
        "headline-md": ["Inter Variable", "Inter", "system-ui", "sans-serif"],
        "body-lg": ["Inter Variable", "Inter", "system-ui", "sans-serif"],
        "headline-lg": ["Inter Variable", "Inter", "system-ui", "sans-serif"],
        "label-md": ["Inter Variable", "Inter", "system-ui", "sans-serif"],
        "code-sm": ["Inter Variable", "Inter", "system-ui", "sans-serif"],
        "body-md": ["Inter Variable", "Inter", "system-ui", "sans-serif"],
        "label-sm": ["Inter Variable", "Inter", "system-ui", "sans-serif"],
        "title-md": ["Inter Variable", "Inter", "system-ui", "sans-serif"],
        "headline-lg-mobile": ["Inter Variable", "Inter", "system-ui", "sans-serif"],
        "title-sm": ["Inter Variable", "Inter", "system-ui", "sans-serif"],
        "headline-sm": ["Inter Variable", "Inter", "system-ui", "sans-serif"]
      },
      "fontSize": {
        "body-sm": [
          "12px",
          {
            "lineHeight": "16px",
            "fontWeight": "400"
          }
        ],
        "headline-md": [
          "22px",
          {
            "lineHeight": "28px",
            "fontWeight": "600"
          }
        ],
        "body-lg": [
          "15px",
          {
            "lineHeight": "22px",
            "fontWeight": "400"
          }
        ],
        "headline-lg": [
          "30px",
          {
            "lineHeight": "38px",
            "fontWeight": "700"
          }
        ],
        "label-md": [
          "12px",
          {
            "lineHeight": "16px",
            "fontWeight": "600"
          }
        ],
        "code-sm": [
          "11px",
          {
            "lineHeight": "14px",
            "fontWeight": "500"
          }
        ],
        "body-md": [
          "13px",
          {
            "lineHeight": "18px",
            "fontWeight": "400"
          }
        ],
        "label-sm": [
          "11px",
          {
            "lineHeight": "14px",
            "fontWeight": "500"
          }
        ],
        "title-md": [
          "15px",
          {
            "lineHeight": "20px",
            "fontWeight": "600"
          }
        ],
        "headline-lg-mobile": [
          "22px",
          {
            "lineHeight": "28px",
            "fontWeight": "700"
          }
        ],
        "title-sm": [
          "13px",
          {
            "lineHeight": "18px",
            "fontWeight": "600"
          }
        ],
        "headline-sm": [
          "18px",
          {
            "lineHeight": "24px",
            "fontWeight": "600"
          }
        ]
      }
    }
  }
};
