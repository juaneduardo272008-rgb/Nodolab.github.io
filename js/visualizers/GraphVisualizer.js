/**
 * GraphVisualizer — Renderiza grafos en Canvas HTML5.
 * Soporta drag & drop, BFS/DFS animations, directed/undirected.
 */
class GraphVisualizer {
    constructor(canvasId) {
        this.canvas = document.getElementById(canvasId);
        this.ctx = this.canvas.getContext('2d');
        this.graphData = null;
        this.highlightedNodes = new Set();
        this.highlightedEdges = new Set();
        this.nodeRadius = 24;
        this.dragging = null;
        this.animating = false;
        this.zoom = 1;
        this.panX = 0;
        this.panY = 0;
        this.isPanning = false;
        this.lastMouse = { x: 0, y: 0 };

        this.canvas.addEventListener('mousedown', (e) => this.onMouseDown(e));
        this.canvas.addEventListener('mousemove', (e) => this.onMouseMove(e));
        this.canvas.addEventListener('mouseup', () => this.onMouseUp());
        this.canvas.addEventListener('mouseleave', () => this.onMouseUp());
        this.canvas.addEventListener('wheel', (e) => {
            e.preventDefault();
            const d = e.deltaY > 0 ? -0.05 : 0.05;
            this.zoom = Math.max(0.3, Math.min(3, this.zoom + d));
            this.render();
            if (typeof updateZoomLabel === 'function') updateZoomLabel(this.zoom);
        }, { passive: false });

        this.resizeObserver = new ResizeObserver(() => this.resize());
        this.resizeObserver.observe(this.canvas.parentElement);
        this.resize();
    }

    resize() {
        const p = this.canvas.parentElement;
        this.canvas.width = p.clientWidth;
        this.canvas.height = p.clientHeight;
        this.render();
    }

    setGraph(data) { this.graphData = data; this.render(); }

    render() {
        const ctx = this.ctx;
        const w = this.canvas.width, h = this.canvas.height;
        const isDark = document.documentElement.getAttribute('data-theme') === 'dark';
        ctx.clearRect(0, 0, w, h);

        // Grid
        ctx.strokeStyle = isDark ? 'rgba(255,255,255,0.03)' : 'rgba(0,0,0,0.04)';
        ctx.lineWidth = 1;
        for (let x = 0; x < w; x += 30) { ctx.beginPath(); ctx.moveTo(x, 0); ctx.lineTo(x, h); ctx.stroke(); }
        for (let y = 0; y < h; y += 30) { ctx.beginPath(); ctx.moveTo(0, y); ctx.lineTo(w, y); ctx.stroke(); }

        if (!this.graphData || !this.graphData.nodes) return;

        ctx.save();
        ctx.translate(this.panX, this.panY);
        ctx.scale(this.zoom, this.zoom);
        this._drawEdges();
        this._drawNodes();
        ctx.restore();
    }

    _drawEdges() {
        const ctx = this.ctx;
        const nodes = this.graphData.nodes;
        const edges = this.graphData.edges || [];
        const directed = this.graphData.directed;
        const isDark = document.documentElement.getAttribute('data-theme') === 'dark';
        const nodeMap = {};
        nodes.forEach(n => nodeMap[n.id] = n);

        edges.forEach(edge => {
            const from = nodeMap[edge.from], to = nodeMap[edge.to];
            if (!from || !to) return;
            const eKey = edge.from + '-' + edge.to;
            const isHL = this.highlightedEdges.has(eKey) || this.highlightedEdges.has(edge.to + '-' + edge.from);

            ctx.beginPath();
            ctx.strokeStyle = isHL ? '#7C3AED' : (isDark ? 'rgba(139,92,246,0.3)' : 'rgba(124,58,237,0.25)');
            ctx.lineWidth = isHL ? 3 : 2;
            ctx.moveTo(from.x, from.y);
            ctx.lineTo(to.x, to.y);
            ctx.stroke();

            if (directed) {
                const angle = Math.atan2(to.y - from.y, to.x - from.x);
                const dist = this.nodeRadius + 5;
                const ax = to.x - dist * Math.cos(angle), ay = to.y - dist * Math.sin(angle);
                ctx.beginPath();
                ctx.moveTo(ax, ay);
                ctx.lineTo(ax - 12 * Math.cos(angle - 0.4), ay - 12 * Math.sin(angle - 0.4));
                ctx.lineTo(ax - 12 * Math.cos(angle + 0.4), ay - 12 * Math.sin(angle + 0.4));
                ctx.closePath();
                ctx.fillStyle = isHL ? '#7C3AED' : (isDark ? 'rgba(139,92,246,0.5)' : 'rgba(124,58,237,0.4)');
                ctx.fill();
            }

            if (edge.weight && edge.weight !== 1) {
                const mx = (from.x + to.x) / 2, my = (from.y + to.y) / 2;
                ctx.fillStyle = isDark ? '#F59E0B' : '#D97706';
                ctx.font = 'bold 11px Inter';
                ctx.textAlign = 'center';
                ctx.textBaseline = 'middle';
                ctx.fillText(edge.weight, mx, my - 10);
            }
        });
    }

    _drawNodes() {
        const ctx = this.ctx;
        const r = this.nodeRadius;
        const isDark = document.documentElement.getAttribute('data-theme') === 'dark';

        this.graphData.nodes.forEach(node => {
            const isHL = this.highlightedNodes.has(node.id);

            if (isHL) {
                ctx.beginPath();
                ctx.arc(node.x, node.y, r + 8, 0, Math.PI * 2);
                ctx.fillStyle = 'rgba(124,58,237,0.2)';
                ctx.fill();
            }

            ctx.beginPath();
            ctx.arc(node.x, node.y, r, 0, Math.PI * 2);
            ctx.fillStyle = isHL ? '#7C3AED' : (isDark ? '#3B82F6' : '#3B82F6');
            ctx.fill();
            ctx.strokeStyle = isHL ? '#6D28D9' : (isDark ? '#2563EB' : '#2563EB');
            ctx.lineWidth = 2.5;
            ctx.stroke();

            ctx.fillStyle = '#FFFFFF';
            ctx.font = 'bold 13px Inter';
            ctx.textAlign = 'center';
            ctx.textBaseline = 'middle';
            ctx.fillText(node.label, node.x, node.y);
        });
    }

    async animateTraversal(visitedIds, speed = 500) {
        if (this.animating) return;
        this.animating = true;
        this.highlightedNodes.clear();
        this.highlightedEdges.clear();
        for (let i = 0; i < visitedIds.length; i++) {
            this.highlightedNodes.add(visitedIds[i]);
            if (i > 0) this.highlightedEdges.add(visitedIds[i - 1] + '-' + visitedIds[i]);
            this.render();
            await this._delay(speed);
        }
        this.animating = false;
    }

    clearHighlights() { this.highlightedNodes.clear(); this.highlightedEdges.clear(); this.render(); }
    resetView() { this.zoom = 1; this.panX = 0; this.panY = 0; this.render(); }
    setZoom(z) { this.zoom = z; this.render(); }
    getZoom() { return this.zoom; }

    onMouseDown(e) {
        const rect = this.canvas.getBoundingClientRect();
        const mx = (e.clientX - rect.left - this.panX) / this.zoom;
        const my = (e.clientY - rect.top - this.panY) / this.zoom;

        if (this.graphData && this.graphData.nodes) {
            for (const node of this.graphData.nodes) {
                if (Math.sqrt((mx - node.x) ** 2 + (my - node.y) ** 2) <= this.nodeRadius) {
                    this.dragging = node;
                    this.canvas.style.cursor = 'grabbing';
                    return;
                }
            }
        }
        this.isPanning = true;
        this.lastMouse = { x: e.clientX, y: e.clientY };
    }

    onMouseMove(e) {
        if (this.dragging) {
            const rect = this.canvas.getBoundingClientRect();
            this.dragging.x = (e.clientX - rect.left - this.panX) / this.zoom;
            this.dragging.y = (e.clientY - rect.top - this.panY) / this.zoom;
            this.render();
        } else if (this.isPanning) {
            this.panX += e.clientX - this.lastMouse.x;
            this.panY += e.clientY - this.lastMouse.y;
            this.lastMouse = { x: e.clientX, y: e.clientY };
            this.render();
        }
    }

    onMouseUp() {
        if (this.dragging) {
            Api.graph.updatePosition(this.dragging.id, this.dragging.x, this.dragging.y);
            this.dragging = null;
        }
        this.isPanning = false;
        this.canvas.style.cursor = 'default';
    }

    _delay(ms) { return new Promise(r => setTimeout(r, ms)); }
}
