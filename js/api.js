/**
 * Cliente REST para comunicarse con el backend Java.
 */
const API_BASE = '/api';

const Api = {
    bst: {
        insert: (v) => postJson(`${API_BASE}/bst/insert`, { value: v }),
        delete: (v) => postJson(`${API_BASE}/bst/delete`, { value: v }),
        search: (v) => postJson(`${API_BASE}/bst/search`, { value: v }),
        traversal: (t) => getJson(`${API_BASE}/bst/traversal?type=${t}`),
        getTree: () => getJson(`${API_BASE}/bst/tree`),
        clear: () => postJson(`${API_BASE}/bst/clear`, {})
    },
    avl: {
        insert: (v) => postJson(`${API_BASE}/avl/insert`, { value: v }),
        delete: (v) => postJson(`${API_BASE}/avl/delete`, { value: v }),
        search: (v) => postJson(`${API_BASE}/avl/search`, { value: v }),
        traversal: (t) => getJson(`${API_BASE}/avl/traversal?type=${t}`),
        getTree: () => getJson(`${API_BASE}/avl/tree`),
        clear: () => postJson(`${API_BASE}/avl/clear`, {})
    },
    binarytree: {
        insert: (v) => postJson(`${API_BASE}/binarytree/insert`, { value: v }),
        delete: (v) => postJson(`${API_BASE}/binarytree/delete`, { value: v }),
        search: (v) => postJson(`${API_BASE}/binarytree/search`, { value: v }),
        traversal: (t) => getJson(`${API_BASE}/binarytree/traversal?type=${t}`),
        getTree: () => getJson(`${API_BASE}/binarytree/tree`),
        clear: () => postJson(`${API_BASE}/binarytree/clear`, {})
    },
    heap: {
        insert: (v) => postJson(`${API_BASE}/heap/insert`, { value: v }),
        extract: () => postJson(`${API_BASE}/heap/extract`, {}),
        getTree: () => getJson(`${API_BASE}/heap/tree`),
        clear: () => postJson(`${API_BASE}/heap/clear`, {}),
        setType: (isMin) => postJson(`${API_BASE}/heap/type`, { isMinHeap: String(isMin) }),
        traversal: () => getJson(`${API_BASE}/heap/traversal`)
    },
    graph: {
        addNode: (label) => postJson(`${API_BASE}/graph/node`, { label }),
        removeNode: (id) => fetchJson(`${API_BASE}/graph/node?id=${id}`, 'DELETE'),
        addEdge: (from, to, w) => postJson(`${API_BASE}/graph/edge`, { from, to, weight: String(w) }),
        removeEdge: (from, to) => fetchJson(`${API_BASE}/graph/edge?from=${from}&to=${to}`, 'DELETE'),
        bfs: (startId) => getJson(`${API_BASE}/graph/bfs?start=${startId}`),
        dfs: (startId) => getJson(`${API_BASE}/graph/dfs?start=${startId}`),
        getData: () => getJson(`${API_BASE}/graph/data`),
        clear: () => postJson(`${API_BASE}/graph/clear`, {}),
        setDirected: (d) => postJson(`${API_BASE}/graph/directed`, { directed: String(d) }),
        updatePosition: (id, x, y) => postJson(`${API_BASE}/graph/node/position`, { id, x: String(x), y: String(y) })
    }
};

async function postJson(url, data) {
    try {
        const res = await fetch(url, { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(data) });
        return await res.json();
    } catch (e) { return { success: false, message: 'Error de conexión con el servidor Java.' }; }
}
async function getJson(url) {
    try { const res = await fetch(url); return await res.json(); }
    catch (e) { return { success: false, message: 'Error de conexión con el servidor Java.' }; }
}
async function fetchJson(url, method) {
    try { const res = await fetch(url, { method }); return await res.json(); }
    catch (e) { return { success: false, message: 'Error de conexión.' }; }
}
