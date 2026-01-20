package gg.jte.generated.ondemand.nucleo;
import com.arbolconocimiento.nucleo.i18n.Localizador;
import gg.jte.Content;
@SuppressWarnings("unchecked")
public final class Jteplantilla_baseGenerated {
	public static final String JTE_NAME = "nucleo/plantilla_base.jte";
	public static final int[] JTE_LINE_INFO = {0,0,1,3,3,3,3,8,8,8,8,8,8,8,8,8,8,12,12,12,14,17,18,38,38,38,41,47,49,49,49,55,55,55,59,59,59,62,62,62,3,4,5,5,5,5};
	public static void render(gg.jte.html.HtmlTemplateOutput jteOutput, gg.jte.html.HtmlInterceptor jteHtmlInterceptor, Localizador i18n, Content contenido, String titulo) {
		jteOutput.writeContent("\r\n<!DOCTYPE html>\r\n<html");
		var __jte_html_attribute_0 = i18n.obtenerIdiomaActual();
		if (gg.jte.runtime.TemplateUtils.isAttributeRendered(__jte_html_attribute_0)) {
			jteOutput.writeContent(" lang=\"");
			jteOutput.setContext("html", "lang");
			jteOutput.writeUserContent(__jte_html_attribute_0);
			jteOutput.setContext("html", null);
			jteOutput.writeContent("\"");
		}
		jteOutput.writeContent(" data-theme=\"dark\">\r\n<head>\r\n    <meta charset=\"UTF-8\">\r\n    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\r\n    <title>");
		jteOutput.setContext("title", null);
		jteOutput.writeUserContent(titulo);
		jteOutput.writeContent("</title>\r\n\r\n    ");
		jteOutput.writeContent("\r\n    <script type=\"module\">\r\n        import * as Datastar from '/js/datastar.js';\r\n        ");
		jteOutput.writeContent("\n        ");
		jteOutput.writeContent("\n        console.log(\"Datastar cargado:\", Datastar);\r\n    </script>\r\n\r\n    <style>\r\n        :root { --bg-primary: #1a1a2e; --bg-secondary: #16213e; --text-primary: #eaeaea; --accent: #e94560; --border: #333; }\r\n        body { background: var(--bg-primary); color: var(--text-primary); font-family: system-ui; margin: 0; min-height: 100vh; display: flex; flex-direction: column; }\r\n        header.header { background: var(--bg-secondary); border-bottom: 1px solid var(--border); padding: 1rem 2rem; display: flex; justify-content: space-between; align-items: center; gap: 16px; }\r\n        .logo { font-size: 1.3rem; font-weight: bold; color: var(--accent); }\r\n        .controles { display: flex; gap: 10px; align-items: center; }\r\n        button { background: var(--bg-primary); color: var(--text-primary); border: 1px solid var(--border); padding: 0.5rem 0.9rem; border-radius: 6px; cursor: pointer; }\r\n        button:hover { background: #2a2a4e; }\r\n        button.btn-nuevo { background: var(--accent); border-color: var(--accent); color: white; font-weight: 700; }\r\n        main { flex: 1; padding: 2rem; max-width: 1200px; margin: 0 auto; width: 100%; }\r\n        footer { text-align: center; padding: 1rem; color: #666; font-size: 0.9rem; border-top: 1px solid var(--border); }\r\n        a { text-decoration: none; }\r\n    </style>\r\n</head>\r\n<body data-store=\"{}\">\r\n    <header class=\"header\">\r\n        <div class=\"logo\">🌳 ");
		jteOutput.setContext("div", null);
		jteOutput.writeUserContent(i18n.t("app.titulo"));
		jteOutput.writeContent("</div>\r\n\r\n        <div class=\"controles\">\r\n            ");
		jteOutput.writeContent("\r\n            <div class=\"idioma\">\r\n                <a href=\"/api/idioma/cambiar?idioma=es\"><button>ES</button></a>\r\n                <a href=\"/api/idioma/cambiar?idioma=en\"><button>EN</button></a>\r\n            </div>\r\n\r\n            ");
		jteOutput.writeContent("\r\n            <button class=\"btn-nuevo\" data-on-click=\"@get('/sse/nodos/modal/crear')\">\r\n                + ");
		jteOutput.setContext("button", null);
		jteOutput.writeUserContent(i18n.t("header.nuevo_nodo"));
		jteOutput.writeContent("\r\n            </button>\r\n        </div>\r\n    </header>\r\n\r\n    <main id=\"escenario-principal\">\r\n        ");
		jteOutput.setContext("main", null);
		jteOutput.writeUserContent(contenido);
		jteOutput.writeContent("\r\n    </main>\r\n\r\n    <footer>\r\n        ");
		jteOutput.setContext("footer", null);
		jteOutput.writeUserContent(i18n.t("footer.info"));
		jteOutput.writeContent("\r\n    </footer>\r\n</body>\r\n</html>");
	}
	public static void renderMap(gg.jte.html.HtmlTemplateOutput jteOutput, gg.jte.html.HtmlInterceptor jteHtmlInterceptor, java.util.Map<String, Object> params) {
		Localizador i18n = (Localizador)params.get("i18n");
		Content contenido = (Content)params.get("contenido");
		String titulo = (String)params.getOrDefault("titulo", "Árbol de Conocimiento");
		render(jteOutput, jteHtmlInterceptor, i18n, contenido, titulo);
	}
}
