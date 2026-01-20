@import com.arbolconocimiento.nucleo.i18n.Localizador
@import gg.jte.Content

@param Localizador i18n
@param Content contenido
@param String titulo = "Árbol de Conocimiento"

<!DOCTYPE html>
<html lang="${i18n.obtenerIdiomaActual()}" data-theme="dark">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${titulo}</title>

    <!-- Datastar local -->
    <script type="module">
        import * as Datastar from '/js/datastar.js';
        // No necesitamos llamar a nada si la librería se auto-inicializa,
        // pero el simple hecho de importar * asegura que el módulo se evalúe.
        console.log("Datastar cargado:", Datastar);
    </script>

    <style>
        :root { --bg-primary: #1a1a2e; --bg-secondary: #16213e; --text-primary: #eaeaea; --accent: #e94560; --border: #333; }
        body { background: var(--bg-primary); color: var(--text-primary); font-family: system-ui; margin: 0; min-height: 100vh; display: flex; flex-direction: column; }
        header.header { background: var(--bg-secondary); border-bottom: 1px solid var(--border); padding: 1rem 2rem; display: flex; justify-content: space-between; align-items: center; gap: 16px; }
        .logo { font-size: 1.3rem; font-weight: bold; color: var(--accent); }
        .controles { display: flex; gap: 10px; align-items: center; }
        button { background: var(--bg-primary); color: var(--text-primary); border: 1px solid var(--border); padding: 0.5rem 0.9rem; border-radius: 6px; cursor: pointer; }
        button:hover { background: #2a2a4e; }
        button.btn-nuevo { background: var(--accent); border-color: var(--accent); color: white; font-weight: 700; }
        main { flex: 1; padding: 2rem; max-width: 1200px; margin: 0 auto; width: 100%; }
        footer { text-align: center; padding: 1rem; color: #666; font-size: 0.9rem; border-top: 1px solid var(--border); }
        a { text-decoration: none; }
    </style>
</head>
<body data-store="{}">
    <header class="header">
        <div class="logo">🌳 ${i18n.t("app.titulo")}</div>

        <div class="controles">
            <!-- Idioma (enlaces normales) -->
            <div class="idioma">
                <a href="/api/idioma/cambiar?idioma=es"><button>ES</button></a>
                <a href="/api/idioma/cambiar?idioma=en"><button>EN</button></a>
            </div>

            <!-- Nuevo nodo abre modal via SSE -->
            <button class="btn-nuevo" data-on-click="@get('/sse/nodos/modal/crear')">
                + ${i18n.t("header.nuevo_nodo")}
            </button>
        </div>
    </header>

    <main id="escenario-principal">
        ${contenido}
    </main>

    <footer>
        ${i18n.t("footer.info")}
    </footer>
</body>
</html>