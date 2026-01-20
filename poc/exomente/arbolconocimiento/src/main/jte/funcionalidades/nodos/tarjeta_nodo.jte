@import com.arbolconocimiento.funcionalidades.nodos.Nodo
@import com.arbolconocimiento.nucleo.i18n.Localizador

@param Nodo nodo
@param Localizador i18n

<!-- Fíjate en los .toString() añadidos explícitamente -->
<div class="nodo-tarjeta" id="nodo-${nodo.getId().toString()}" style="border: 1px solid #333; padding: 12px; border-radius: 8px; margin-bottom: 10px; background: #16213e;">
    <div style="display:flex; justify-content:space-between; align-items:center; gap: 12px;">
        <div style="display:flex; align-items:center; gap: 8px;">
            <span style="font-family: monospace; color: #aaa;">#${nodo.getIdCorto()}</span>
            <span style="font-weight:600;">Nodo</span>
        </div>

        <div style="display:flex; gap: 8px;">
            <!-- .toString() aquí también -->
            <button data-on-click="@get('/sse/nodos/modal/crear?padreId=' + nodo.getId().toString())">➕</button>
            <button data-on-click="@delete('/api/nodos/' + nodo.getId().toString())">🗑️</button>
        </div>
    </div>

    <div style="margin-top: 10px; white-space: pre-wrap; line-height: 1.4;">
        ${nodo.getContenido()}
    </div>
</div>