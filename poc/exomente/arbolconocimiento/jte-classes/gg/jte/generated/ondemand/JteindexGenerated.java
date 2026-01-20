package gg.jte.generated.ondemand;
import com.arbolconocimiento.nucleo.i18n.Localizador;
@SuppressWarnings("unchecked")
public final class JteindexGenerated {
	public static final String JTE_NAME = "index.jte";
	public static final int[] JTE_LINE_INFO = {0,0,2,2,2,2,4,4,8,8,9,9,10,10,10,10,10,2,2,2,2};
	public static void render(gg.jte.html.HtmlTemplateOutput jteOutput, gg.jte.html.HtmlInterceptor jteHtmlInterceptor, Localizador i18n) {
		jteOutput.writeContent("\r\n");
		gg.jte.generated.ondemand.nucleo.Jteplantilla_baseGenerated.render(jteOutput, jteHtmlInterceptor, i18n, new gg.jte.html.HtmlContent() {
			public void writeTo(gg.jte.html.HtmlTemplateOutput jteOutput) {
				jteOutput.writeContent("\r\n        ");
				gg.jte.generated.ondemand.funcionalidades.nodos.JtelistaGenerated.render(jteOutput, jteHtmlInterceptor, i18n);
				jteOutput.writeContent("\r\n    ");
			}
		}, i18n.t("app.titulo"));
	}
	public static void renderMap(gg.jte.html.HtmlTemplateOutput jteOutput, gg.jte.html.HtmlInterceptor jteHtmlInterceptor, java.util.Map<String, Object> params) {
		Localizador i18n = (Localizador)params.get("i18n");
		render(jteOutput, jteHtmlInterceptor, i18n);
	}
}
