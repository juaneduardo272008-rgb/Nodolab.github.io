/**
 * app.js — Main application logic.
 * Routes structure selector to appropriate API/visualizer.
 */
let treeViz = null;
let graphViz = null;
let currentVisualizer = null;
let currentStructure = 'bst';

const structureNames = {
    binarytree: 'Árbol Binario',
    bst: 'Árbol Binario de Búsqueda',
    avl: 'Árbol AVL',
    heap: 'Heap',
    'graph-undirected': 'Grafo No Dirigido',
    'graph-directed': 'Grafo Dirigido'
};

// ==================== INIT ====================
document.addEventListener('DOMContentLoaded', () => {
    treeViz = new TreeVisualizer('mainCanvas');
    graphViz = new GraphVisualizer('mainCanvas');

    // Start on simuladores page
    navigateTo('simuladores');
    switchStructure('bst');

    setInterval(checkConnection, 10000);
    console.log('🔬 Estructuras — Plataforma de Simulación Interactiva');
});

// ==================== STRUCTURE SWITCHING ====================
function switchStructure(type) {
    currentStructure = type;
    const isGraph = type.startsWith('graph');

    // Show/hide panels
    document.getElementById('treeActions').style.display = isGraph ? 'none' : 'block';
    document.getElementById('graphActions').style.display = isGraph ? 'block' : 'none';
    document.getElementById('treeTraversals').style.display = isGraph ? 'none' : 'block';
    document.getElementById('graphTraversals').style.display = isGraph ? 'block' : 'none';
    document.getElementById('heapExtractCard').style.display = type === 'heap' ? 'block' : 'none';

    // Switch visualizer
    if (isGraph) {
        currentVisualizer = graphViz;
        graphViz.resize();
        // Set directed/undirected
        const isDirected = type === 'graph-directed';
        Api.graph.setDirected(isDirected).then(res => {
            if (res.success) {
                graphViz.setGraph(res.graph);
                updateGraphInfo(res.graph);
            }
        });
    } else {
        currentVisualizer = treeViz;
        treeViz.setType(type);
        treeViz.resize();
        fetchCurrentTree();
    }

    updateInfoType();
    clearLog();
    checkConnection();
}

function getTreeApi() {
    switch (currentStructure) {
        case 'binarytree': return Api.binarytree;
        case 'bst': return Api.bst;
        case 'avl': return Api.avl;
        case 'heap': return Api.heap;
        default: return Api.bst;
    }
}

async function fetchCurrentTree() {
    const api = getTreeApi();
    const res = await api.getTree();
    if (res.tree) {
        treeViz.setTree(res.tree);
        updateTreeInfo(res.tree);
        togglePlaceholder(res.tree);
    }
}

// ==================== TREE OPERATIONS ====================
async function doInsert() {
    const input = document.getElementById('nodeValueInput');
    const val = input.value.trim();
    if (!val) return;
    addLog(`Insertando ${val}...`, 'info');
    const res = await getTreeApi().insert(Number(val));
    if (res.success) {
        addLog(res.message, 'success');
        treeViz.setTree(res.tree);
        updateTreeInfo(res.tree);
        togglePlaceholder(res.tree);
        setLastAction('Inserción: ' + val);
    } else {
        addLog(res.message, 'error');
    }
    input.value = '';
    input.focus();
}

async function doDelete() {
    const input = document.getElementById('deleteValueInput');
    const val = input.value.trim();
    if (!val) return;
    addLog(`Eliminando ${val}...`, 'info');
    const res = await getTreeApi().delete(Number(val));
    if (res.success) {
        addLog(res.message, 'success');
        treeViz.setTree(res.tree);
        updateTreeInfo(res.tree);
        togglePlaceholder(res.tree);
        setLastAction('Eliminación: ' + val);
    } else {
        addLog(res.message, 'error');
    }
    input.value = '';
    input.focus();
}

async function doSearch() {
    const input = document.getElementById('searchValueInput');
    const val = input.value.trim();
    if (!val) return;
    addLog(`Buscando ${val}...`, 'info');
    const res = await getTreeApi().search(Number(val));
    if (res.found !== undefined) {
        const speed = Number(document.getElementById('speedSlider').value);
        if (res.found) {
            addLog(`✔ Valor ${val} encontrado. Camino: [${res.path.join(' → ')}]`, 'success');
        } else {
            addLog(`✘ Valor ${val} no encontrado. Camino: [${res.path.join(' → ')}]`, 'warning');
        }
        await treeViz.animateSearch(res.path, res.found, speed);
        setLastAction('Búsqueda: ' + val);
    } else {
        addLog(res.message, 'error');
    }
    input.value = '';
}

async function doTraversal(type) {
    addLog(`Ejecutando recorrido ${type}...`, 'info');
    const res = await getTreeApi().traversal(type);
    if (res.success) {
        const speed = Number(document.getElementById('speedSlider').value);
        const resultEl = document.getElementById('traversalResult');
        resultEl.textContent = `${res.type}: [${res.traversal.join(', ')}]`;
        resultEl.classList.add('visible');
        addLog(`${res.type}: [${res.traversal.join(', ')}]`, 'success');
        treeViz.clearHighlights();
        await treeViz.animateTraversal(res.traversal, speed);
        setLastAction(res.type);
    } else {
        addLog(res.message, 'error');
    }
}

async function doHeapExtract() {
    addLog('Extrayendo raíz...', 'info');
    const res = await Api.heap.extract();
    if (res.success) {
        addLog(res.message, 'success');
        treeViz.setTree(res.tree);
        updateTreeInfo(res.tree);
        togglePlaceholder(res.tree);
        setLastAction('Extracción: ' + res.extracted);
    } else {
        addLog(res.message, 'error');
    }
}

async function switchHeapType(isMin) {
    addLog(`Cambiando a ${isMin === 'true' ? 'Min' : 'Max'}-Heap...`, 'info');
    const res = await Api.heap.setType(isMin === 'true');
    if (res.success) {
        addLog(res.message, 'success');
        treeViz.setTree(res.tree);
        updateTreeInfo(res.tree);
        togglePlaceholder(res.tree);
    }
}

// ==================== GRAPH OPERATIONS ====================
async function doGraphAddNode() {
    const input = document.getElementById('graphNodeInput');
    const label = input.value.trim();
    if (!label) return;
    addLog(`Agregando nodo "${label}"...`, 'info');
    const res = await Api.graph.addNode(label);
    if (res.success) {
        addLog(res.message, 'success');
        graphViz.setGraph(res.graph);
        updateGraphInfo(res.graph);
        updateGraphSelectors(res.graph);
        togglePlaceholder(null, res.graph);
        setLastAction('Nodo: ' + label);
    } else {
        addLog(res.message, 'error');
    }
    input.value = '';
    input.focus();
}

async function doGraphRemoveNode(id) {
    addLog('Eliminando nodo...', 'info');
    const res = await Api.graph.removeNode(id);
    if (res.success) {
        addLog(res.message, 'success');
        graphViz.clearHighlights();
        graphViz.setGraph(res.graph);
        updateGraphInfo(res.graph);
        updateGraphSelectors(res.graph);
        togglePlaceholder(null, res.graph);
    } else {
        addLog(res.message, 'error');
    }
}

async function doGraphAddEdge() {
    const from = document.getElementById('edgeFrom').value;
    const to = document.getElementById('edgeTo').value;
    const w = document.getElementById('edgeWeight').value || '1';
    if (!from || !to) { addLog('Selecciona nodos.', 'error'); return; }
    if (from === to) { addLog('No se puede crear arista al mismo nodo.', 'error'); return; }
    addLog('Agregando arista...', 'info');
    const res = await Api.graph.addEdge(from, to, Number(w));
    if (res.success) {
        addLog(res.message, 'success');
        graphViz.setGraph(res.graph);
        setLastAction('Arista agregada');
    } else {
        addLog(res.message, 'error');
    }
}

async function doGraphAlgorithm(algo) {
    const startId = document.getElementById('graphStartNode').value;
    if (!startId) { addLog('Selecciona nodo de inicio.', 'error'); return; }
    const name = algo.toUpperCase();
    addLog(`Ejecutando ${name}...`, 'info');
    const res = algo === 'bfs' ? await Api.graph.bfs(startId) : await Api.graph.dfs(startId);
    if (res.success) {
        const speed = Number(document.getElementById('speedSlider').value);
        const resultEl = document.getElementById('traversalResult');
        resultEl.textContent = `${res.algorithm}: [${res.visitedLabels.join(' → ')}]`;
        resultEl.classList.add('visible');
        addLog(`${res.algorithm} desde ${res.startNode}: [${res.visitedLabels.join(' → ')}]`, 'success');
        graphViz.clearHighlights();
        await graphViz.animateTraversal(res.visitedIds, speed);
        setLastAction(res.algorithm);
    } else {
        addLog(res.message, 'error');
    }
}

// ==================== SHARED ====================
async function doClear() {
    addLog('Limpiando...', 'info');
    const isGraph = currentStructure.startsWith('graph');
    let res;
    if (isGraph) {
        res = await Api.graph.clear();
        if (res.success) {
            graphViz.clearHighlights();
            graphViz.setGraph(res.graph);
            updateGraphInfo(res.graph);
            updateGraphSelectors(res.graph);
            togglePlaceholder(null, res.graph);
        }
    } else {
        res = await getTreeApi().clear();
        if (res.success) {
            treeViz.clearHighlights();
            treeViz.setTree(res.tree);
            updateTreeInfo(res.tree);
            togglePlaceholder(res.tree);
        }
    }
    if (res && res.success) addLog('Estructura limpiada.', 'success');
    document.getElementById('traversalResult').classList.remove('visible');
    setLastAction('Limpiar');
}

function resetStructure() {
    doClear();
    if (currentVisualizer) currentVisualizer.resetView();
    updateZoomLabel(1);
}

// ==================== INFO ====================
function updateTreeInfo(tree) {
    if (!tree) return;
    document.getElementById('infoNodes').textContent = tree.size || 0;
    document.getElementById('infoHeight').textContent = tree.height !== undefined ? tree.height : -1;
}

function updateGraphInfo(graph) {
    if (!graph) return;
    document.getElementById('infoNodes').textContent = graph.nodeCount || 0;
    document.getElementById('infoHeight').textContent = '—';
}

function updateInfoType() {
    document.getElementById('infoType').textContent = structureNames[currentStructure] || '—';
}

function setLastAction(action) {
    document.getElementById('infoLastAction').textContent = action;
}

function togglePlaceholder(tree, graph) {
    const ph = document.getElementById('canvasPlaceholder');
    if (graph) {
        ph.style.display = (graph.nodes && graph.nodes.length > 0) ? 'none' : 'block';
    } else if (tree) {
        ph.style.display = tree.root ? 'none' : 'block';
    }
}

function updateGraphSelectors(graph) {
    const selectors = ['edgeFrom', 'edgeTo', 'graphStartNode'];
    selectors.forEach(id => {
        const sel = document.getElementById(id);
        const firstText = sel.options[0].text;
        sel.innerHTML = `<option value="">${firstText}</option>`;
        if (graph && graph.nodes) {
            graph.nodes.forEach(n => { sel.innerHTML += `<option value="${n.id}">${n.label}</option>`; });
        }
    });

    const chips = document.getElementById('nodeChips');
    chips.innerHTML = '';
    if (graph && graph.nodes) {
        graph.nodes.forEach(n => {
            chips.innerHTML += `<span class="node-chip" onclick="doGraphRemoveNode('${n.id}')" title="Click para eliminar">${n.label} ✕</span>`;
        });
    }
}

// ==================== CONNECTION ====================
async function checkConnection() {
    const statusBar = document.getElementById('statusBar');
    const statusText = document.getElementById('statusText');
    const isGraph = currentStructure.startsWith('graph');

    let res;
    if (isGraph) {
        res = await Api.graph.getData();
        if (res.success !== undefined && res.graph) {
            statusBar.classList.remove('disconnected');
            statusText.textContent = 'Conectado';
            graphViz.setGraph(res.graph);
            updateGraphInfo(res.graph);
            updateGraphSelectors(res.graph);
            togglePlaceholder(null, res.graph);
        } else {
            statusBar.classList.add('disconnected');
            statusText.textContent = 'Desconectado — Inicia el servidor Java';
        }
    } else {
        res = await getTreeApi().getTree();
        if (res.tree) {
            statusBar.classList.remove('disconnected');
            statusText.textContent = 'Conectado';
            treeViz.setTree(res.tree);
            updateTreeInfo(res.tree);
            togglePlaceholder(res.tree);
        } else {
            statusBar.classList.add('disconnected');
            statusText.textContent = 'Desconectado — Inicia el servidor Java';
        }
    }
}

// ==================== ZOOM ====================
function updateZoomLabel(z) {
    document.getElementById('zoomLabel').textContent = Math.round(z * 100) + '%';
}
function zoomIn() {
    if (!currentVisualizer) return;
    const z = Math.min(3, currentVisualizer.getZoom() + 0.1);
    currentVisualizer.setZoom(z);
    updateZoomLabel(z);
}
function zoomOut() {
    if (!currentVisualizer) return;
    const z = Math.max(0.3, currentVisualizer.getZoom() - 0.1);
    currentVisualizer.setZoom(z);
    updateZoomLabel(z);
}
function zoomReset() {
    if (!currentVisualizer) return;
    currentVisualizer.resetView();
    updateZoomLabel(1);
}

// ==================== LOG ====================
function addLog(msg, type = '') {
    const log = document.getElementById('logPanel');
    const time = new Date().toLocaleTimeString();
    log.innerHTML += `<div class="log-entry"><span class="log-time">${time}</span><span class="log-msg ${type}">${msg}</span></div>`;
    log.scrollTop = log.scrollHeight;
}
function clearLog() {
    document.getElementById('logPanel').innerHTML = '';
    document.getElementById('traversalResult').classList.remove('visible');
}
