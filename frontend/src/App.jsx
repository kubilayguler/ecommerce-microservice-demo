import React, { useCallback, useEffect, useMemo, useState } from "react";

/** App.jsx — Product→Stock→Price test arayüzü
 *  - Product POST /v2/products → { id, name, ... }
 *  - Stock   POST|PUT /v2/stocks/{productId} body: { product_id, quantity }
 *  - Price   POST|PUT /v2/prices/{productId} body: { product_id, price }
 *  - Index   GET /v2/index/products/{productId}, POST /v2/index/search (opsiyonel)
 */

// localStorage helpers
const ls = {
  get(key, def) { try { return localStorage.getItem(key) ?? def; } catch { return def; } },
  set(key, val) { try { localStorage.setItem(key, val); } catch { } }
};

const envDefaults = {
  product: import.meta.env.VITE_PRODUCT_SERVICE_URL ?? "http://localhost:8081",
  stock: import.meta.env.VITE_STOCK_SERVICE_URL ?? "http://localhost:8082",
  price: import.meta.env.VITE_PRICE_SERVICE_URL ?? "http://localhost:8083",
  index: import.meta.env.VITE_INDEX_SERVICE_URL ?? "http://localhost:8084",
};

// generic HTTP helper (JSON)
async function http(url, opts = {}) {
  const res = await fetch(url, {
    ...opts,
    headers: { "Content-Type": "application/json", ...(opts.headers || {}) }
  });
  const text = await res.text();
  const data = text ? JSON.parse(text) : null;
  if (!res.ok) {
    const msg = (data && (data.message || data.detail)) || res.statusText;
    throw new Error(`${res.status} ${res.statusText} - ${msg}`);
  }
  return data;
}
const sleep = (ms) => new Promise(r => setTimeout(r, ms));

export default function ProductIndexTestApp() {
  // base urls
  const [productBase, setProductBase] = useState(() => ls.get("prod.base", envDefaults.product));
  const [stockBase, setStockBase] = useState(() => ls.get("stock.base", envDefaults.stock));
  const [priceBase, setPriceBase] = useState(() => ls.get("price.base", envDefaults.price));
  const [indexBase, setIndexBase] = useState(() => ls.get("index.base", envDefaults.index));

  useEffect(() => { ls.set("prod.base", productBase); }, [productBase]);
  useEffect(() => { ls.set("stock.base", stockBase); }, [stockBase]);
  useEffect(() => { ls.set("price.base", priceBase); }, [priceBase]);
  useEffect(() => { ls.set("index.base", indexBase); }, [indexBase]);

  // form state
  const [productName, setProductName] = useState("");
  const [productId, setProductId] = useState(null); // Product create sonrası otomatik set edilir
  const [quantity, setQuantity] = useState(0);
  const [price, setPrice] = useState("0.00");
  const [chainDelayMs, setChainDelayMs] = useState(800);

  // logs
  const [log, setLog] = useState("");
  const appendLog = useCallback((line) => setLog(prev => `${prev}${prev ? "\n" : ""}${new Date().toLocaleTimeString()}  ${line}`), []);
  const clearLog = () => setLog("");

  const hasProduct = useMemo(() => productId != null, [productId]);

  // Product create
  const createProduct = useCallback(async () => {
    if (!productName.trim()) { appendLog("❗ Lütfen ürün adı girin"); return; }
    try {
      const url = `${productBase}/v2/products`;
      const body = JSON.stringify({ name: productName.trim() });
      appendLog(`➡️ POST ${url}  ${body}`);
      const res = await http(url, { method: "POST", body });
      setProductId(res.id);
      appendLog(`✅ Product created: id=${res.id}, name=${res.name}`);
      return res.id;
    } catch (e) {
      appendLog(`🛑 Product create failed: ${e.message}`);
    }
  }, [productBase, productName, appendLog]);

  // STOCK — Create (POST) & Update (PUT)
  const createStock = useCallback(async () => {
    if (!hasProduct) { appendLog("❗ Önce ürün oluştur/ seç"); return; }
    const qty = Number(quantity);
    if (Number.isNaN(qty)) { appendLog("❗ Geçerli quantity girin"); return; }
    try {
      const url = `${stockBase}/v2/stocks/${productId}`;
      const body = JSON.stringify({ product_id: productId, quantity: qty });
      appendLog(`➡️ POST ${url}  ${body}`);
      await http(url, { method: "POST", body });
      appendLog(`✅ Stock created product_id=${productId}, quantity=${qty}`);
      return true;
    } catch (e) {
      appendLog(`🛑 Stock create failed: ${e.message}`);
    }
  }, [stockBase, hasProduct, productId, quantity, appendLog]);

  const updateStock = useCallback(async () => {
    if (!hasProduct) { appendLog("❗ Önce ürün oluştur/ seç"); return; }
    const qty = Number(quantity);
    if (Number.isNaN(qty)) { appendLog("❗ Geçerli quantity girin"); return; }
    try {
      const url = `${stockBase}/v2/stocks/${productId}`;
      const body = JSON.stringify({ product_id: productId, quantity: qty });
      appendLog(`➡️ PUT ${url}  ${body}`);
      await http(url, { method: "PUT", body });
      appendLog(`✅ Stock updated product_id=${productId}, quantity=${qty}`);
      return true;
    } catch (e) {
      appendLog(`🛑 Stock update failed: ${e.message}`);
    }
  }, [stockBase, hasProduct, productId, quantity, appendLog]);

  // PRICE — Create (POST) & Update (PUT)
  const createPrice = useCallback(async () => {
    if (!hasProduct) { appendLog("❗ Önce ürün oluştur/ seç"); return; }
    const p = Number(price);
    if (Number.isNaN(p)) { appendLog("❗ Geçerli price girin"); return; }
    try {
      const url = `${priceBase}/v2/prices/${productId}`;
      const body = JSON.stringify({ product_id: productId, price: p });
      appendLog(`➡️ POST ${url}  ${body}`);
      await http(url, { method: "POST", body });
      appendLog(`✅ Price created product_id=${productId}, price=${p}`);
      return true;
    } catch (e) {
      appendLog(`🛑 Price create failed: ${e.message}`);
    }
  }, [priceBase, hasProduct, productId, price, appendLog]);

  const updatePrice = useCallback(async () => {
    if (!hasProduct) { appendLog("❗ Önce ürün oluştur/ seç"); return; }
    const p = Number(price);
    if (Number.isNaN(p)) { appendLog("❗ Geçerli price girin"); return; }
    try {
      const url = `${priceBase}/v2/prices/${productId}`;
      const body = JSON.stringify({ product_id: productId, price: p });
      appendLog(`➡️ PUT ${url}  ${body}`);
      await http(url, { method: "PUT", body });
      appendLog(`✅ Price updated product_id=${productId}, price=${p}`);
      return true;
    } catch (e) {
      appendLog(`🛑 Price update failed: ${e.message}`);
    }
  }, [priceBase, hasProduct, productId, price, appendLog]);

  // Chain: Product → Stock(POST) → Price(POST)
  const runChain = useCallback(async () => {
    clearLog();
    appendLog("🚀 Running chain: Product → Stock (POST) → Price (POST)");
    const id = await createProduct();
    if (!id) return;
    if (chainDelayMs > 0) { appendLog(`⏱️ waiting ${chainDelayMs}ms before STOCK...`); await sleep(chainDelayMs); }
    await createStock();
    if (chainDelayMs > 0) { appendLog(`⏱️ waiting ${chainDelayMs}ms before PRICE...`); await sleep(chainDelayMs); }
    await createPrice();
  }, [createProduct, createStock, createPrice, chainDelayMs, appendLog]);

  // Index kontrol
  const checkIndexedDoc = useCallback(async () => {
    if (!hasProduct) { appendLog("❗ productId yok"); return; }
    try {
      const url = `${indexBase}/v2/index/products/${productId}`;
      appendLog(`➡️ GET ${url}`);
      const data = await http(url, { method: "GET" });
      appendLog(`📦 Indexed doc: ${JSON.stringify(data, null, 2)}`);
    } catch (e) {
      appendLog(`🛑 Index check failed: ${e.message}`);
    }
  }, [indexBase, productId, hasProduct, appendLog]);

  const doSearchAfter = useCallback(async () => {
    try {
      const url = `${indexBase}/v2/index/search`;
      appendLog(`➡️ POST ${url}  {match_all}`);
      const data = await http(url, { method: "POST" });
      appendLog(`🔎 Search results: ${JSON.stringify(data, null, 2)}`);
    } catch (e) {
      appendLog(`🛑 Search failed: ${e.message}`);
    }
  }, [indexBase, appendLog]);

  return (
    <div className="min-h-screen bg-slate-950 text-slate-100 p-6">
      <div className="max-w-5xl mx-auto space-y-6">
        <header className="flex items-center justify-between">
          <h1 className="text-2xl font-bold">🧪 Product Index Test App</h1>
          <div className="grid grid-cols-2 md:grid-cols-4 gap-2 w-full md:w-auto md:min-w-[720px] ml-4">
            product<input className="px-3 py-2 bg-slate-800 rounded-xl outline-none" value={productBase} onChange={e => setProductBase(e.target.value)} />
            stock<input className="px-3 py-2 bg-slate-800 rounded-xl outline-none" value={stockBase} onChange={e => setStockBase(e.target.value)} />
            price<input className="px-3 py-2 bg-slate-800 rounded-xl outline-none" value={priceBase} onChange={e => setPriceBase(e.target.value)} />
            index<input className="px-3 py-2 bg-slate-800 rounded-xl outline-none" value={indexBase} onChange={e => setIndexBase(e.target.value)} />
          </div>
        </header>

        <section className="grid md:grid-cols-3 gap-4">
          {/* Step 1: Product */}
          <div className="bg-slate-900 rounded-2xl p-4 shadow">
            <h2 className="font-semibold mb-3">1) Create Product</h2>
            <div className="space-y-3">
              <div>
                <label className="text-sm opacity-80">Name</label>
                <input value={productName} onChange={e => setProductName(e.target.value)} className="w-full px-3 py-2 bg-slate-800 rounded-xl outline-none" placeholder="e.g. MacBook Pro" />
              </div>
              <button onClick={createProduct} className="w-full py-2 rounded-xl bg-indigo-600 hover:bg-indigo-500 active:bg-indigo-700 transition">Create Product</button>
              <div>
                <label className="text-sm opacity-80">Current productId (auto)</label>
                <input value={productId ?? ""} readOnly disabled className="w-full px-3 py-2 bg-slate-800 rounded-xl outline-none opacity-60 cursor-not-allowed" placeholder="Auto-filled after create" title="Locked to the created product" />
              </div>
            </div>
          </div>

          {/* Step 2: Stock */}
          <div className="bg-slate-900 rounded-2xl p-4 shadow">
            <h2 className="font-semibold mb-3">2) Stock</h2>
            <div className="space-y-3">
              <div>
                <label className="text-sm opacity-80">Quantity</label>
                <input type="number" value={quantity} onChange={e => setQuantity(Number(e.target.value))} className="w-full px-3 py-2 bg-slate-800 rounded-xl outline-none" placeholder="e.g. 25" />
              </div>
              <div className="grid grid-cols-2 gap-2">
                <button disabled={!hasProduct} onClick={createStock} className={`py-2 rounded-xl transition ${hasProduct ? "bg-emerald-600 hover:bg-emerald-500 active:bg-emerald-700" : "bg-slate-700 cursor-not-allowed"}`}>Create (POST)</button>
                <button disabled={!hasProduct} onClick={updateStock} className={`py-2 rounded-xl transition ${hasProduct ? "bg-teal-600 hover:bg-teal-500 active:bg-teal-700" : "bg-slate-700 cursor-not-allowed"}`}>Update (PUT)</button>
              </div>
              <p className="text-xs opacity-60">Path: /v2/stocks/{`{productId}`}</p>
            </div>
          </div>

          {/* Step 3: Price */}
          <div className="bg-slate-900 rounded-2xl p-4 shadow">
            <h2 className="font-semibold mb-3">3) Price</h2>
            <div className="space-y-3">
              <div>
                <label className="text-sm opacity-80">Price</label>
                <input type="number" step="0.01" value={price} onChange={e => setPrice(e.target.value)} className="w-full px-3 py-2 bg-slate-800 rounded-xl outline-none" placeholder="e.g. 1999.90" />
              </div>
              <div className="grid grid-cols-2 gap-2">
                <button disabled={!hasProduct} onClick={createPrice} className={`py-2 rounded-xl transition ${hasProduct ? "bg-amber-600 hover:bg-amber-500 active:bg-amber-700" : "bg-slate-700 cursor-not-allowed"}`}>Create (POST)</button>
                <button disabled={!hasProduct} onClick={updatePrice} className={`py-2 rounded-xl transition ${hasProduct ? "bg-yellow-600 hover:bg-yellow-500 active:bg-yellow-700" : "bg-slate-700 cursor-not-allowed"}`}>Update (PUT)</button>
              </div>
              <p className="text-xs opacity-60">Path: /v2/prices/{`{productId}`}</p>
            </div>
          </div>
        </section>

        {/* Chain runner */}
        <section className="bg-slate-900 rounded-2xl p-4 shadow">
          <div className="flex items-end gap-3 flex-wrap">
            <div className="grow">
              <label className="text-sm opacity-80">Inter-step delay (ms)</label>
              <input type="number" value={chainDelayMs} onChange={e => setChainDelayMs(Number(e.target.value))} className="w-full px-3 py-2 bg-slate-800 rounded-xl outline-none" />
              <p className="text-xs opacity-60 mt-1">Kafka/Indexer’ın Product’tan sonra Stock/Price’ı işlemesi için bekleme.</p>
            </div>
            <button onClick={runChain} className="px-4 py-2 rounded-xl bg-purple-600 hover:bg-purple-500 active:bg-purple-700 transition">Run 1→2→3</button>
            <button onClick={checkIndexedDoc} className="px-4 py-2 rounded-xl bg-sky-600 hover:bg-sky-500 active:bg-sky-700 transition">Check Indexed Doc</button>
            <button onClick={doSearchAfter} className="px-4 py-2 rounded-xl bg-teal-600 hover:bg-teal-500 active:bg-teal-700 transition">Search (match_all)</button>
            <button onClick={clearLog} className="px-4 py-2 rounded-xl bg-slate-700 hover:bg-slate-600 transition">Clear Log</button>
          </div>
        </section>

        {/* Logs */}
        <section className="bg-slate-900 rounded-2xl p-4 shadow">
          <h2 className="font-semibold mb-3">Logs</h2>
          <pre className="whitespace-pre-wrap text-sm bg-slate-950/60 rounded-xl p-3 max-h-[360px] overflow-auto border border-slate-800">{log || "(no logs yet)"}</pre>
        </section>
      </div>
    </div>
  );
}
