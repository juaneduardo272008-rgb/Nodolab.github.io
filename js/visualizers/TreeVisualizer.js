/**
 * TreeVisualizer — Renderiza árboles en Canvas HTML5.
 * Soporta Binary Tree, BST, AVL y Heap con diferentes estilos.
 */
class TreeVisualizer {
    constructor(canvasId) {
        this.canvas = document.getElementById(canvasId);
        this.ctx = this.canvas.getContext('2d');
        this.treeData = null;
        this.highlightedNodes = new Set();
        this.searchPath = [];
        this.currentSearchIndex = -1;
        this.foundNode = null;
        this.nodeRadius = 22;
        this.levelHeight = 65;
        this.animating = false;
        this.nodePositions = new Map();
        this.structureType = 'bst';
        this.zoom = 1;
        this.panX = 0;
        this.panY = 0;
        this.isDragging = false;
        this.lastMouse = { x: 0, y: 0 };

        this.resizeObserver = new ResizeObserver(() => this.resize());
        this.resizeObserver.observe(this.canvas.parentElement);

        // Pan & Zoom
        this.canvas.addEventListener('mousedown', (e) => { this.isDragging = true; this.lastMouse = { x: e.clientX, y: e.clientY }; this.canvas.style.cursor = 'grabbing'; });
        this.canvas.addEventListener('mousemove', (e) => { if (!this.isDragging) return; this.panX += e.clientX - this.lastMouse.x; this.panY += e.clientY - this.lastMouse.y; this.lastMouse = { x: e.clientX, y: e.clientY }; this.render(); });
        this.canvas.addEventListener('mouseup', () => { this.isDragging = false; this.canvas.style.cursor = 'default'; });
        this.canvas.addEventListener('mouseleave', () => { this.isDragging = false; this.canvas.style.cursor = 'default'; });
        this.canvas.addEventListener('wheel', (e) => { e.preventDefault(); const delta = e.deltaY > 0 ? -0.05 : 0.05; this.zoom = Math.max(0.3, Math.min(3, this.zoom + delta)); this.render(); if (typeof updateZoomLabel === 'function') updateZoomLabel(this.zoom); }, { passive: false });

        this.resize();
    }

    resize() {
        const p = this.canvas.parentElement;
        this.canvas.width = p.clientWidth;
        this.canvas.height = p.clientHeight;
        this.render();
    }

    setTree(treeData) {
        this.treeData = treeData;
        this.calculatePositions();
        this.render();
    }

    setType(type) { this.structureType = type; }

    calculatePositions() {
        this.nodePositions.clear();
        if (!this.treeData || !this.treeData.root) return;
        const w = this.canvas.width / this.zoom;
        this._calcPos(this.treeData.root, w / 2, 50, w / 4, 0);
    }

    _calcPos(node, x, y, offsetX, depth) {
        if (!node) return;
        this.nodePositions.set(node.value + '_' + depth, { x, y, depth, value: node.value, bf: node.balanceFactor, isLeaf: !node.left && !node.right, isRoot: depth === 0 });
        if (node.left) this._calcPos(node.left, x - offsetX, y + this.levelHeight, offsetX / 2, depth + 1);
        if (node.right) this._calcPos(node.right, x + offsetX, y + this.levelHeight, offsetX / 2, depth + 1);
    }

    render() {
        const ctx = this.ctx;
        const w = this.canvas.width;
        const h = this.canvas.height;
        const isDark = document.documentElement.getAttribute('data-theme') === 'dark';
        ctx.clearRect(0, 0, w, h);

        // Background grid
        ctx.strokeStyle = isDark ? 'rgba(255,255,255,0.03)' : 'rgba(0,0,0,0.04)';
        ctx.lineWidth = 1;
        const gridSize = 30;
        for (let x = 0; x < w; x += gridSize) { ctx.beginPath(); ctx.moveTo(x, 0); ctx.lineTo(x, h); ctx.stroke(); }
        for (let y = 0; y < h; y += gridSize) { ctx.beginPath(); ctx.moveTo(0, y); ctx.lineTo(w, y); ctx.stroke(); }

        if (!this.treeData || !this.treeData.root) return;

        ctx.save();
        ctx.translate(this.panX, this.panY);
        ctx.scale(this.zoom, this.zoom);
        this._drawEdges(this.treeData.root, 0);
        this._drawNodes(this.treeData.root, 0);
        ctx.restore();
    }

    _getPos(node, depth) {
        return this.nodePositions.get(node.value + '_' + depth);
    }

    _drawEdges(node, depth) {
        if (!node) return;
        const pos = this._getPos(node, depth);
        if (!pos) return;
        const ctx = this.ctx;
        const isDark = document.documentElement.getAttribute('data-theme') === 'dark';

        const drawLine = (childNode, childDepth) => {
            const childPos = this._getPos(childNode, childDepth);
            if (!childPos) return;
            ctx.beginPath();
            ctx.strokeStyle = isDark ? 'rgba(139,92,246,0.35)' : 'rgba(124,58,237,0.25)';
            ctx.lineWidth = 2;
            // Curved line
            const midY = (pos.y + childPos.y) / 2;
            ctx.moveTo(pos.x, pos.y + this.nodeRadius);
            ctx.quadraticCurveTo(pos.x, midY, childPos.x, childPos.y - this.nodeRadius);
            ctx.stroke();
        };

        if (node.left) { drawLine(node.left, depth + 1); this._drawEdges(node.left, depth + 1); }
        if (node.right) { drawLine(node.right, depth + 1); this._drawEdges(node.right, depth + 1); }
    }

    _drawNodes(node, depth) {
        if (!node) return;
        const pos = this._getPos(node, depth);
        if (!pos) return;
        const ctx = this.ctx;
        const r = this.nodeRadius;
        const isDark = document.documentElement.getAttribute('data-theme') === 'dark';

        const isHighlighted = this.highlightedNodes.has(node.value);
        const isFound = this.foundNode === node.value;
        const isInPath = this.searchPath.includes(node.value) && this.currentSearchIndex >= this.searchPath.indexOf(node.value);
        const isRoot = depth === 0;
        const isLeaf = !node.left && !node.right;

        // Glow
        if (isHighlighted || isFound) {
            ctx.beginPath();
            ctx.arc(pos.x, pos.y, r + 8, 0, Math.PI * 2);
            ctx.fillStyle = isFound ? 'rgba(16,185,129,0.3)' : 'rgba(124,58,237,0.2)';
            ctx.fill();
        }

        // Node circle
        ctx.beginPath();
        ctx.arc(pos.x, pos.y, r, 0, Math.PI * 2);

        let fillColor, strokeColor;
        if (isFound) {
            fillColor = '#10B981'; strokeColor = '#059669';
        } else if (isHighlighted) {
            fillColor = '#7C3AED'; strokeColor = '#6D28D9';
        } else if (isInPath) {
            fillColor = '#F59E0B'; strokeColor = '#D97706';
        } else if (isRoot) {
            fillColor = isDark ? '#7C3AED' : '#7C3AED'; strokeColor = isDark ? '#6D28D9' : '#6D28D9';
        } else if (isLeaf) {
            fillColor = isDark ? '#4B5563' : '#E5E7EB'; strokeColor = isDark ? '#6B7280' : '#D1D5DB';
        } else {
            fillColor = isDark ? '#3B82F6' : '#3B82F6'; strokeColor = isDark ? '#2563EB' : '#2563EB';
        }

        ctx.fillStyle = fillColor;
        ctx.fill();
        ctx.strokeStyle = strokeColor;
        ctx.lineWidth = 2.5;
        ctx.stroke();

        // Value text
        ctx.fillStyle = (isLeaf && !isDark && !isHighlighted && !isFound && !isInPath) ? '#374151' : '#FFFFFF';
        ctx.font = `bold ${Math.round(13 / Math.max(this.zoom * 0.7, 0.5))}px Inter, sans-serif`;
        ctx.textAlign = 'center';
        ctx.textBaseline = 'middle';
        ctx.fillText(node.value, pos.x, pos.y);

        // AVL balance factor
        if (this.structureType === 'avl' && node.balanceFactor !== undefined) {
            ctx.font = '10px Inter';
            ctx.fillStyle = isDark ? '#A78BFA' : '#7C3AED';
            ctx.fillText('bf:' + node.balanceFactor, pos.x, pos.y - r - 8);
        }

        if (node.left) this._drawNodes(node.left, depth + 1);
        if (node.right) this._drawNodes(node.right, depth + 1);
    }

    async animateTraversal(order, speed = 500) {
        if (this.animating) return;
        this.animating = true;
        this.highlightedNodes.clear();
        this.searchPath = [];
        this.foundNode = null;
        for (let i = 0; i < order.length; i++) {
            this.highlightedNodes.add(order[i]);
            this.render();
            await this._delay(speed);
        }
        this.animating = false;
    }

    async animateSearch(path, found, speed = 500) {
        if (this.animating) return;
        this.animating = true;
        this.highlightedNodes.clear();
        this.searchPath = path;
        this.currentSearchIndex = -1;
        this.foundNode = null;
        for (let i = 0; i < path.length; i++) {
            this.currentSearchIndex = i;
            this.render();
            await this._delay(speed);
        }
        if (found) { this.foundNode = path[path.length - 1]; this.render(); }
        this.animating = false;
    }

    clearHighlights() {
        this.highlightedNodes.clear();
        this.searchPath = [];
        this.currentSearchIndex = -1;
        this.foundNode = null;
        this.render();
    }

    resetView() { this.zoom = 1; this.panX = 0; this.panY = 0; this.calculatePositions(); this.render(); }
    setZoom(z) { this.zoom = z; this.render(); }
    getZoom() { return this.zoom; }

    _delay(ms) { return new Promise(r => setTimeout(r, ms)); }
}
