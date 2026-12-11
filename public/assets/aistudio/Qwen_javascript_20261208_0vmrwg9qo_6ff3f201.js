const fs = require('fs');
const path = require('path');

// Crear estructura de carpetas
const dirs = ['css', 'js'];
dirs.forEach(dir => {
  if (!fs.existsSync(dir)) {
    fs.mkdirSync(dir, { recursive: true });
  }
});

// Leer el HTML completo
const html = fs.readFileSync('NEXO_Sensorial_Configurador.html', 'utf8');

// Extraer CSS
const cssMatch = html.match(/<style>([\s\S]*?)<\/style>/g);
const allCSS = cssMatch ? cssMatch.map(m => m.replace(/<\/?style>/g, '')).join('\n\n') : '';

// Dividir CSS en archivos
const cssParts = allCSS.split(/\/\*.*?\*\//g);

// variables.css
const variablesCSS = `/* Variables de tema sensorial de bajo estímulo */
:root {
  --bg-outer: #0b0c0e;
  --bg-app: #121417;
  --bg-surface: #1b1e23;
  --bg-surface-elevated: #23272e;
  --border-subtle: rgba(255, 255, 255, 0.08);
  --text-primary: #f1f2f4;
  --text-secondary: #a4abb6;
  --text-muted: #727985;
  --accent-enfoque: #5C8D76;
  --accent-transito: #D49A42;
  --accent-activacion: #C86D51;
  --accent-descompresion: #4E7FA6;
}

body.theme-light {
  --bg-outer: #e5e3dc;
  --bg-app: #F7F6F2;
  --bg-surface: #ECEAE3;
  --bg-surface-elevated: #E2DFD5;
  --border-subtle: rgba(18, 20, 23, 0.1);
  --text-primary: #1a1c20;
  --text-secondary: #4e545f;
  --text-muted: #787f8c;
}
`;

// base.css
const baseCSS = `* {
  box-sizing: border-box;
  -webkit-tap-highlight-color: transparent;
}

body {
  background-color: var(--bg-outer);
  color: var(--text-primary);
  font-family: 'Atkinson Hyperlegible', 'Inter', sans-serif;
  transition: background-color 0.4s ease, color 0.4s ease;
  line-height: 1.5;
}

.app-shell {
  background-color: var(--bg-app);
  border-color: var(--border-subtle);
  transition: background-color 0.4s ease, border-color 0.4s ease;
}

.surface-card {
  background-color: var(--bg-surface);
  border: 1px solid var(--border-subtle);
  transition: background-color 0.35s ease, border-color 0.35s ease, transform 0.2s ease;
}

.surface-elevated {
  background-color: var(--bg-surface-elevated);
  border: 1px solid var(--border-subtle);
}

.text-main { color: var(--text-primary); }
.text-sub { color: var(--text-secondary); }
.text-dim { color: var(--text-muted); }

.no-scrollbar::-webkit-scrollbar { display: none; }
.no-scrollbar { -ms-overflow-style: none; scrollbar-width: none; }

:focus-visible { 
  outline: 3px solid #f2c66d; 
  outline-offset: 3px; 
  border-radius: 4px;
}

button { touch-action: manipulation; }

@media (prefers-reduced-motion: reduce) {
  *, *::before, *::after { 
    animation-duration: 0.01ms !important; 
    animation-iteration-count: 1 !important; 
    scroll-behavior: auto !important; 
    transition-duration: 0.01ms !important; 
  }
}
`;

// components.css
const componentsCSS = `/* Sliders táctiles accesibles */
input[type="range"].sensory-slider {
  -webkit-appearance: none;
  appearance: none;
  width: 100%;
  height: 10px;
  border-radius: 999px;
  background: var(--bg-surface-elevated);
  outline: none;
  cursor: pointer;
}

input[type="range"].sensory-slider::-webkit-slider-thumb {
  -webkit-appearance: none;
  appearance: none;
  width: 26px;
  height: 26px;
  border-radius: 50%;
  background: var(--slider-accent, #5C8D76);
  border: 3px solid var(--bg-app);
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.25);
  transition: transform 0.15s ease, background-color 0.3s ease;
}

input[type="range"].sensory-slider::-webkit-slider-thumb:active {
  transform: scale(1.12);
}

input[type="range"].sensory-slider:disabled {
  opacity: 0.45;
  cursor: not-allowed;
}

/* Animaciones suaves de hardware simulado */
@keyframes hapticPulseSlow {
  0%, 100% { transform: scale(1); opacity: 0.85; }
  50% { transform: scale(1.12); opacity: 1; }
}

@keyframes hapticPulseDynamic {
  0%, 100% { transform: scale(1); }
  20% { transform: scale(1.18); }
  40% { transform: scale(0.96); }
  60% { transform: scale(1.14); }
}

@keyframes breatheCycle {
  0%, 100% { transform: scale(0.88); opacity: 0.55; }
  40% { transform: scale(1.12); opacity: 0.95; }
}

.anim-pulse-slow {
  animation: hapticPulseSlow 3.5s ease-in-out infinite;
}

.anim-pulse-dynamic {
  animation: hapticPulseDynamic 1.6s ease-in-out infinite;
}

.anim-breathe {
  animation: breatheCycle 10s ease-in-out infinite;
}

/* Botón de emergencia con relleno progresivo */
.hold-progress-fill {
  transition: width 0.05s linear;
}
`;

// tailwind.css (extraer todo el CSS de Tailwind)
const tailwindCSS = allCSS.includes('tailwindcss') ? allCSS.substring(allCSS.indexOf('/*\n! tailwindcss')) : '';

// Escribir archivos CSS
fs.writeFileSync('css/variables.css', variablesCSS);
fs.writeFileSync('css/base.css', baseCSS);
fs.writeFileSync('css/components.css', componentsCSS);
fs.writeFileSync('css/tailwind.css', tailwindCSS);

// Extraer JavaScript
const jsMatch = html.match(/<script>([\s\S]*?)<\/script>/);
const allJS = jsMatch ? jsMatch[1] : '';

// Dividir JavaScript en módulos
const jsModules = {
  'state.js': allJS.substring(0, allJS.indexOf('// =========================================================================\n// 2. GENERADOR WEB AUDIO API')),
  'audio.js': allJS.substring(allJS.indexOf('// =========================================================================\n// 2. GENERADOR WEB AUDIO API'), allJS.indexOf('// =========================================================================\n// 3. FEEDBACK TÁCTIL')),
  'haptic.js': allJS.substring(allJS.indexOf('// =========================================================================\n// 3. FEEDBACK TÁCTIL'), allJS.indexOf('// =========================================================================\n// 4. ACTUALIZACIÓN DE INTERFAZ')),
  'breathing.js': allJS.substring(allJS.indexOf('const breathingOrb = document.getElementById'), allJS.indexOf('const microMovementChoice = document.getElementById')),
  'step-counter.js': allJS.substring(allJS.indexOf('let currentStepCount = 0;'), allJS.indexOf('const personalMusicInput = document.getElementById')),
  'speech.js': allJS.substring(allJS.indexOf('function speakSpanishText'), allJS.indexOf('const SENSORY_PROFILE_STORAGE_KEY')),
  'maps.js': allJS.substring(allJS.indexOf('const mapAreaNameInput = document.getElementById'), allJS.indexOf('function switchTab')),
  'music.js': allJS.substring(allJS.indexOf('const personalMusicInput = document.getElementById'), allJS.indexOf('const visualPaletteSelect=document.getElementById')),
  'visual.js': allJS.substring(allJS.indexOf('const visualPaletteSelect=document.getElementById'), allJS.indexOf('let visionImageObjectUrl = null;')),
  'profile.js': allJS.substring(allJS.indexOf('const SENSORY_PROFILE_STORAGE_KEY'), allJS.indexOf('const currentSupportNeed=document.getElementById')),
  'app.js': allJS.substring(allJS.indexOf('const currentSupportNeed=document.getElementById'))
};

// Escribir archivos JavaScript
Object.entries(jsModules).forEach(([filename, content]) => {
  fs.writeFileSync(`js/${filename}`, content.trim());
});

// Crear index.html simplificado
const indexHTML = `<!DOCTYPE html>
<html lang="es">
<head>
<meta charset="UTF-8" />
<meta name="viewport" content="width=device-width, initial-scale=1.0" />
<title>NEXO Sensorial — Prototipo Interactivo</title>
<link rel="stylesheet" href="css/variables.css" />
<link rel="stylesheet" href="css/base.css" />
<link rel="stylesheet" href="css/components.css" />
<link rel="stylesheet" href="css/tailwind.css" />
</head>
<body class="min-h-screen flex items-center justify-center sm:p-4">
<!-- Aquí va todo el HTML del body -->
<script src="js/state.js"></script>
<script src="js/audio.js"></script>
<script src="js/haptic.js"></script>
<script src="js/breathing.js"></script>
<script src="js/step-counter.js"></script>
<script src="js/speech.js"></script>
<script src="js/maps.js"></script>
<script src="js/music.js"></script>
<script src="js/visual.js"></script>
<script src="js/profile.js"></script>
<script src="js/app.js"></script>
</body>
</html>`;

fs.writeFileSync('index.html', indexHTML);

// Crear README.md
const readme = `# NEXO Sensorial - Prototipo Interactivo

## Estructura del Proyecto

\`\`\`
nexo-sensorial/
├── index.html              # Estructura HTML principal
├── css/
│   ├── variables.css       # Variables de tema y colores
│   ├── base.css            # Estilos base y reset
│   ├── components.css      # Componentes reutilizables
│   └── tailwind.css        # Utilidades de Tailwind CSS
├── js/
│   ├── state.js            # Estado global y persistencia
│   ├── audio.js            # Generador de ruido (Web Audio API)
│   ├── haptic.js           # Feedback táctil y notificaciones
│   ├── breathing.js        # Ejercicio de respiración guiada
│   ├── step-counter.js     # Contador de pasos mejorado
│   ├── speech.js           # Síntesis y reconocimiento de voz
│   ├── maps.js             # Gestión de mapas y ubicaciones
│   ├── music.js            # Reproductor de música personal
│   ├── visual.js           # Pantalla de color y paletas
│   ├── profile.js          # Autoperfil sensorial
│   └── app.js              # Inicialización y eventos principales
└── README.md               # Este archivo
\`\`\`

## Instalación

1. Abre \`index.html\` en tu navegador
2. No requiere servidor ni dependencias

## Características

- ✅ Accesibilidad completa (ARIA, navegación por teclado)
- ✅ Persistencia local (localStorage)
- ✅ Dictado de voz mejorado con timeout y feedback háptico
- ✅ Contador de pasos con filtro adaptativo
- ✅ Transiciones suaves entre pestañas
- ✅ Onboarding guiado para nuevos usuarios
- ✅ Efectos ripple en botones
- ✅ Modo oscuro/claro
- ✅ Exportación/importación de perfiles en JSON

## Próximos pasos (Fase 4)

Para convertir en app nativa Android:

1. Instalar Capacitor:
   \`\`\`bash
   npm install @capacitor/core @capacitor/cli
   npx cap init
   \`\`\`

2. Añadir plataforma Android:
   \`\`\`bash
   npx cap add android
   \`\`\`

3. Sincronizar y abrir en Android Studio:
   \`\`\`bash
   npx cap sync
   npx cap open android
   \`\`\`

## Licencia

Prototipo de apoyo sensorial personalizado.
`;

fs.writeFileSync('README.md', readme);

console.log('✅ Proyecto dividido exitosamente!');
console.log('📁 Estructura creada:');
console.log('   - index.html');
console.log('   - css/ (4 archivos)');
console.log('   - js/ (11 archivos)');
console.log('   - README.md');


