@import com.arbolconocimiento.nucleo.i18n.Localizador

@param Localizador i18n

<div>
    <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom: 12px;">
        <h2 style="margin:0;">${i18n.t("app.titulo")}</h2>
        <button data-on-click="@get('/sse/nodos/modal/crear')">+ ${i18n.t("header.nuevo_nodo")}</button>
    </div>

    <div id="contenedor-nodos"
         data-star
         style="margin-top: 16px;">
        <!-- Los nodos se insertan aquí -->
    </div>

    <div style="margin-top: 12px;">
        <button data-on-click="@get('/sse/nodos/raiz')">Cargar nodos raíz</button>
    </div>
</div>
<script>
    // Este script se ejecuta después de que Datastar se ha inicializado
    setTimeout(() => {
        console.log('Datastar debería estar inicializado ahora.');
    }, 1500); // Esperar 1.5 segundos
</script>