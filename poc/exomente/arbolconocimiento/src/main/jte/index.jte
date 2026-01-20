@import com.arbolconocimiento.nucleo.i18n.Localizador

@param Localizador i18n

@template.nucleo.plantilla_base(
    i18n = i18n,
    titulo = i18n.t("app.titulo"),
    contenido = @`
        @template.funcionalidades.nodos.lista(i18n = i18n)
    `
)