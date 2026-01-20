package gg.jte.generated.ondemand.funcionalidades.nodos;
import com.arbolconocimiento.nucleo.i18n.Localizador;
@SuppressWarnings("unchecked")
public final class JtelistaGenerated {
	public static final String JTE_NAME = "funcionalidades/nodos/lista.jte";
	public static final int[] JTE_LINE_INFO = {0,0,2,2,2,2,6,6,6,6,7,7,7,13,21,24,25,25,25,2,2,2,2};
	public static void render(gg.jte.html.HtmlTemplateOutput jteOutput, gg.jte.html.HtmlInterceptor jteHtmlInterceptor, Localizador i18n) {
		jteOutput.writeContent("\r\n<div>\r\n    <div style=\"display:flex; justify-content:space-between; align-items:center; margin-bottom: 12px;\">\r\n        <h2 style=\"margin:0;\">");
		jteOutput.setContext("h2", null);
		jteOutput.writeUserContent(i18n.t("app.titulo"));
		jteOutput.writeContent("</h2>\r\n        <button data-on-click=\"@get('/sse/nodos/modal/crear')\">+ ");
		jteOutput.setContext("button", null);
		jteOutput.writeUserContent(i18n.t("header.nuevo_nodo"));
		jteOutput.writeContent("</button>\r\n    </div>\r\n\r\n    <div id=\"contenedor-nodos\"\r\n         data-star\r\n         style=\"margin-top: 16px;\">\r\n        ");
		jteOutput.writeContent("\r\n    </div>\r\n\r\n    <div style=\"margin-top: 12px;\">\r\n        <button data-on-click=\"@get('/sse/nodos/raiz')\">Cargar nodos raíz</button>\r\n    </div>\r\n</div>\r\n<script>\r\n    ");
		jteOutput.writeContent("\n    setTimeout(() => {\r\n        console.log('Datastar debería estar inicializado ahora.');\r\n    }, 1500); ");
		jteOutput.writeContent("\n</script>");
	}
	public static void renderMap(gg.jte.html.HtmlTemplateOutput jteOutput, gg.jte.html.HtmlInterceptor jteHtmlInterceptor, java.util.Map<String, Object> params) {
		Localizador i18n = (Localizador)params.get("i18n");
		render(jteOutput, jteHtmlInterceptor, i18n);
	}
}
