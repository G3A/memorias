@import com.arbolconocimiento.nucleo.i18n.Localizador

@param Localizador i18n
@param Object padreId

<div id="modal-crear-nodo" style="
    position: fixed; inset: 0; background: rgba(0,0,0,0.65);
    display:flex; align-items:center; justify-content:center; padding: 20px;
    z-index: 9999;">

    <div style="width: 100%; max-width: 600px; background: #16213e; border: 1px solid #333; border-radius: 10px; padding: 16px;">
        <div style="display:flex; justify-content:space-between; align-items:center;">
            <h3 style="margin:0;">${i18n.t("header.nuevo_nodo")}</h3>
            <button data-on-click="@remove('#modal-crear-nodo')">✕</button>
        </div>

        <div style="margin-top: 12px;">
            <label style="display:block; margin-bottom: 6px; color:#aaa;">Contenido</label>
            <textarea id="nuevo-nodo-contenido" style="width:100%; min-height:120px; padding:10px; border-radius:8px; border:1px solid #333; background:#1a1a2e; color:#eaeaea;"></textarea>
        </div>

        <div style="margin-top: 12px; display:flex; justify-content:flex-end; gap: 10px;">
            <button data-on-click="@remove('#modal-crear-nodo')">Cancelar</button>
            <button
                data-on-click="@post('/api/nodos', {contenido: @value('#nuevo-nodo-contenido'), padreId: '${padreId != null ? padreId.toString() : ""}'}) @remove('#modal-crear-nodo') @get('/sse/nodos/raiz')">
                Crear
            </button>
        </div>
    </div>
</div>