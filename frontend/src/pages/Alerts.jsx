import React, { useEffect, useState } from 'react';
import api from '../services/api';
import Badge from '../components/Badge';
import LoadingSpinner from '../components/LoadingSpinner';
import { AlertTriangle, XCircle, ShoppingCart, CheckCircle, RefreshCw } from 'lucide-react';
import { useNavigate } from 'react-router-dom';

const Alerts = () => {
  const [lowStock, setLowStock] = useState([]);
  const [outOfStock, setOutOfStock] = useState([]);
  const [reorders, setReorders] = useState([]);
  const [loading, setLoading] = useState(true);
  const navigate = useNavigate();

  const fetchAlerts = async () => {
    setLoading(true);
    try {
      const [lowRes, outRes, reorderRes] = await Promise.all([
        api.get('/alerts/low-stock'),
        api.get('/alerts/out-of-stock'),
        api.get('/alerts/reorder-suggestions'),
      ]);
      setLowStock(lowRes.data);
      setOutOfStock(outRes.data);
      setReorders(reorderRes.data);
    } catch (err) {
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchAlerts();
  }, []);

  return (
    <div className="space-y-8">
      <div>
        <h1 className="text-2xl font-bold text-white">Inventory Reorder & Alert Center</h1>
        <p className="text-xs text-slate-400 mt-1">Automatic threshold monitoring and intelligent purchase order recommendations</p>
      </div>

      {loading ? (
        <LoadingSpinner />
      ) : (
        <>
          {/* Reorder Recommendation Table */}
          <div className="glass-card p-6 rounded-3xl border border-slate-800">
            <div className="flex items-center justify-between mb-4">
              <div>
                <h2 className="text-base font-bold text-white flex items-center space-x-2">
                  <RefreshCw className="w-4 h-4 text-brand-400" />
                  <span>Intelligent Reorder Recommendations</span>
                </h2>
                <p className="text-xs text-slate-400">Calculated based on min stock levels, reorder points, and supplier lead times</p>
              </div>
              <button
                onClick={() => navigate('/purchase-orders')}
                className="px-3.5 py-2 bg-brand-600 hover:bg-brand-500 text-white rounded-xl text-xs font-medium transition flex items-center space-x-1.5"
              >
                <ShoppingCart className="w-3.5 h-3.5" />
                <span>Issue Purchase Order</span>
              </button>
            </div>

            <div className="overflow-x-auto">
              <table className="w-full text-left text-xs border-collapse">
                <thead>
                  <tr className="bg-slate-900/80 border-b border-slate-800 text-slate-400 uppercase font-semibold">
                    <th className="p-3">Product</th>
                    <th className="p-3">Category</th>
                    <th className="p-3 text-center">Current Stock</th>
                    <th className="p-3 text-center">Reorder Threshold</th>
                    <th className="p-3 text-center">Recommended Reorder Qty</th>
                    <th className="p-3 text-right">Est Cost</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-800/60">
                  {reorders.length === 0 ? (
                    <tr>
                      <td colSpan="6" className="p-6 text-center text-slate-500">
                        <CheckCircle className="w-8 h-8 text-emerald-400 mx-auto mb-2 opacity-80" />
                        All inventory levels are healthy! No reorder required.
                      </td>
                    </tr>
                  ) : (
                    reorders.map((r, i) => (
                      <tr key={i} className="hover:bg-slate-800/40 transition">
                        <td className="p-3 font-semibold text-white">{r.product?.name} ({r.product?.sku})</td>
                        <td className="p-3 text-slate-300">{r.product?.category?.name}</td>
                        <td className="p-3 text-center font-bold">
                          <span className={r.currentStock === 0 ? 'text-rose-400' : 'text-amber-400'}>
                            {r.currentStock}
                          </span>
                        </td>
                        <td className="p-3 text-center text-slate-400">{r.reorderLevel}</td>
                        <td className="p-3 text-center font-bold text-brand-400">+{r.suggestedReorderQty} units</td>
                        <td className="p-3 text-right font-bold text-emerald-400">${r.estimatedCost?.toFixed(2)}</td>
                      </tr>
                    ))
                  )}
                </tbody>
              </table>
            </div>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            {/* Low Stock List */}
            <div className="glass-card p-6 rounded-3xl border border-slate-800">
              <h2 className="text-base font-bold text-amber-400 flex items-center space-x-2 mb-4">
                <AlertTriangle className="w-4 h-4" />
                <span>Low Stock Products ({lowStock.length})</span>
              </h2>
              <div className="space-y-3">
                {lowStock.map(p => (
                  <div key={p.id} className="p-3.5 bg-slate-900/80 rounded-xl border border-amber-500/20 flex items-center justify-between">
                    <div>
                      <p className="text-xs font-semibold text-white">{p.name}</p>
                      <p className="text-[11px] text-slate-400">SKU: {p.sku}</p>
                    </div>
                    <div className="text-right">
                      <p className="text-xs font-bold text-amber-400">{p.stockQuantity} Remaining</p>
                      <p className="text-[10px] text-slate-500">Threshold: {p.reorderLevel}</p>
                    </div>
                  </div>
                ))}
              </div>
            </div>

            {/* Out of Stock List */}
            <div className="glass-card p-6 rounded-3xl border border-slate-800">
              <h2 className="text-base font-bold text-rose-400 flex items-center space-x-2 mb-4">
                <XCircle className="w-4 h-4" />
                <span>Out of Stock Products ({outOfStock.length})</span>
              </h2>
              <div className="space-y-3">
                {outOfStock.map(p => (
                  <div key={p.id} className="p-3.5 bg-slate-900/80 rounded-xl border border-rose-500/20 flex items-center justify-between">
                    <div>
                      <p className="text-xs font-semibold text-white">{p.name}</p>
                      <p className="text-[11px] text-slate-400">SKU: {p.sku}</p>
                    </div>
                    <div className="text-right">
                      <span className="px-2 py-0.5 bg-rose-500/10 text-rose-400 rounded-full text-[10px] font-bold">
                        0 Stock
                      </span>
                    </div>
                  </div>
                ))}
              </div>
            </div>
          </div>
        </>
      )}
    </div>
  );
};

export default Alerts;
