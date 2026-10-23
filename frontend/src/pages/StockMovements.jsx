import React, { useEffect, useState } from 'react';
import api from '../services/api';
import Badge from '../components/Badge';
import LoadingSpinner from '../components/LoadingSpinner';
import Modal from '../components/Modal';
import { History, Filter, ArrowUpRight, ArrowDownLeft, Sliders, Plus } from 'lucide-react';
import { useAuth } from '../context/AuthContext';

const StockMovements = () => {
  const { hasRole } = useAuth();
  const canAdjust = hasRole(['ROLE_ADMIN', 'ROLE_MANAGER']);

  const [movements, setMovements] = useState([]);
  const [products, setProducts] = useState([]);
  const [loading, setLoading] = useState(true);

  // Filters
  const [selectedProduct, setSelectedProduct] = useState('');
  const [selectedType, setSelectedType] = useState('');

  // Manual Adjustment Modal
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [adjProductId, setAdjProductId] = useState('');
  const [adjType, setAdjType] = useState('ADJUSTMENT');
  const [adjQuantity, setAdjQuantity] = useState(0);
  const [adjNotes, setAdjNotes] = useState('');
  const [error, setError] = useState('');

  const fetchMovements = async () => {
    setLoading(true);
    try {
      const params = {};
      if (selectedProduct) params.productId = selectedProduct;
      if (selectedType) params.type = selectedType;

      const [smRes, prodRes] = await Promise.all([
        api.get('/stock-movements', { params }),
        api.get('/products'),
      ]);

      setMovements(smRes.data);
      setProducts(prodRes.data);
    } catch (err) {
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchMovements();
  }, [selectedProduct, selectedType]);

  const handleOpenAdjustModal = () => {
    setAdjProductId(products[0]?.id || '');
    setAdjType('ADJUSTMENT');
    setAdjQuantity(5);
    setAdjNotes('Manual inventory cycle count adjustment');
    setError('');
    setIsModalOpen(true);
  };

  const handleAdjustmentSubmit = async (e) => {
    e.preventDefault();
    setError('');
    try {
      const payload = {
        productId: parseInt(adjProductId, 10),
        type: adjType,
        quantity: parseInt(adjQuantity, 10),
        notes: adjNotes,
      };

      await api.post('/stock-movements/adjust', payload);
      setIsModalOpen(false);
      fetchMovements();
    } catch (err) {
      setError(err.message || 'Failed to record stock adjustment');
    }
  };

  const getMovementBadge = (type) => {
    switch (type) {
      case 'PURCHASE':
        return <Badge variant="success"><ArrowUpRight className="w-3 h-3 mr-1" />PURCHASE</Badge>;
      case 'SALE':
        return <Badge variant="info"><ArrowDownLeft className="w-3 h-3 mr-1" />SALE</Badge>;
      case 'ADJUSTMENT':
        return <Badge variant="warning">ADJUSTMENT</Badge>;
      case 'RETURN':
        return <Badge variant="purple">RETURN</Badge>;
      default:
        return <Badge variant="neutral">{type}</Badge>;
    }
  };

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row items-start sm:items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-white">Stock Movement Audit Log</h1>
          <p className="text-xs text-slate-400 mt-1">Immutable audit trail of all stock additions, deductions, and adjustments</p>
        </div>

        {canAdjust && (
          <button
            onClick={handleOpenAdjustModal}
            className="flex items-center space-x-2 px-4 py-2.5 bg-gradient-to-r from-brand-600 to-sky-500 hover:from-brand-500 hover:to-sky-400 text-white font-medium rounded-xl text-sm transition shadow-lg shadow-brand-600/20"
          >
            <Plus className="w-4 h-4" />
            <span>Manual Stock Adjustment</span>
          </button>
        )}
      </div>

      {/* Filter Bar */}
      <div className="glass-card p-4 rounded-2xl border border-slate-800 grid grid-cols-1 sm:grid-cols-2 gap-4 max-w-xl">
        <select
          value={selectedProduct}
          onChange={(e) => setSelectedProduct(e.target.value)}
          className="w-full bg-slate-900 border border-slate-700/80 rounded-xl px-3 py-2 text-xs text-slate-300 focus:outline-none focus:border-brand-500"
        >
          <option value="">Filter by Product (All)</option>
          {products.map(p => <option key={p.id} value={p.id}>{p.name} ({p.sku})</option>)}
        </select>

        <select
          value={selectedType}
          onChange={(e) => setSelectedType(e.target.value)}
          className="w-full bg-slate-900 border border-slate-700/80 rounded-xl px-3 py-2 text-xs text-slate-300 focus:outline-none focus:border-brand-500"
        >
          <option value="">Filter by Type (All)</option>
          <option value="PURCHASE">PURCHASE</option>
          <option value="SALE">SALE</option>
          <option value="ADJUSTMENT">ADJUSTMENT</option>
          <option value="RETURN">RETURN</option>
        </select>
      </div>

      {loading ? (
        <LoadingSpinner />
      ) : (
        <div className="glass-card rounded-2xl border border-slate-800 overflow-hidden">
          <div className="overflow-x-auto">
            <table className="w-full text-left text-xs border-collapse">
              <thead>
                <tr className="bg-slate-900/80 border-b border-slate-800 text-slate-400 uppercase font-semibold">
                  <th className="p-4">Timestamp</th>
                  <th className="p-4">Product</th>
                  <th className="p-4">Movement Type</th>
                  <th className="p-4 text-center">Change Qty</th>
                  <th className="p-4 text-center">Stock Transition</th>
                  <th className="p-4">Ref Number</th>
                  <th className="p-4">Performed By</th>
                  <th className="p-4">Notes</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-800/60">
                {movements.length === 0 ? (
                  <tr>
                    <td colSpan="8" className="p-8 text-center text-slate-500">No stock movement history found.</td>
                  </tr>
                ) : (
                  movements.map((sm) => (
                    <tr key={sm.id} className="hover:bg-slate-800/40 transition">
                      <td className="p-4 text-slate-400">{new Date(sm.timestamp).toLocaleString()}</td>
                      <td className="p-4 font-semibold text-white">{sm.product?.name} ({sm.product?.sku})</td>
                      <td className="p-4">{getMovementBadge(sm.type)}</td>
                      <td className="p-4 text-center font-bold">
                        <span className={sm.type === 'PURCHASE' || sm.type === 'RETURN' || (sm.type === 'ADJUSTMENT' && sm.newStock > sm.previousStock) ? 'text-emerald-400' : 'text-rose-400'}>
                          {sm.type === 'SALE' || (sm.type === 'ADJUSTMENT' && sm.newStock < sm.previousStock) ? '-' : '+'}{sm.quantity}
                        </span>
                      </td>
                      <td className="p-4 text-center font-mono">
                        <span className="text-slate-400">{sm.previousStock}</span>
                        <span className="mx-1.5 text-slate-600">➔</span>
                        <span className="text-white font-bold">{sm.newStock}</span>
                      </td>
                      <td className="p-4 font-mono text-brand-400">{sm.referenceNumber || '-'}</td>
                      <td className="p-4 text-slate-300">{sm.createdBy?.fullName || 'System'}</td>
                      <td className="p-4 text-slate-400 truncate max-w-xs">{sm.notes || '-'}</td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {/* Manual Stock Adjustment Modal */}
      <Modal
        isOpen={isModalOpen}
        onClose={() => setIsModalOpen(false)}
        title="Record Stock Adjustment"
      >
        <form onSubmit={handleAdjustmentSubmit} className="space-y-4">
          {error && <div className="p-3 bg-rose-500/10 border border-rose-500/30 text-rose-400 text-xs rounded-xl">{error}</div>}

          <div>
            <label className="block text-xs font-medium text-slate-300 mb-1">Target Product *</label>
            <select
              value={adjProductId}
              onChange={(e) => setAdjProductId(e.target.value)}
              required
              className="w-full px-3 py-2 bg-slate-900 border border-slate-700 rounded-xl text-xs text-white"
            >
              <option value="">Select Product</option>
              {products.map(p => <option key={p.id} value={p.id}>{p.name} (Current Stock: {p.stockQuantity})</option>)}
            </select>
          </div>

          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="block text-xs font-medium text-slate-300 mb-1">Adjustment Type *</label>
              <select
                value={adjType}
                onChange={(e) => setAdjType(e.target.value)}
                required
                className="w-full px-3 py-2 bg-slate-900 border border-slate-700 rounded-xl text-xs text-white"
              >
                <option value="ADJUSTMENT">ADJUSTMENT</option>
                <option value="RETURN">RETURN</option>
              </select>
            </div>
            <div>
              <label className="block text-xs font-medium text-slate-300 mb-1">Quantity Delta (+/-) *</label>
              <input
                type="number"
                placeholder="e.g. 5 or -2"
                value={adjQuantity}
                onChange={(e) => setAdjQuantity(e.target.value)}
                required
                className="w-full px-3 py-2 bg-slate-900 border border-slate-700 rounded-xl text-xs text-white"
              />
            </div>
          </div>

          <div>
            <label className="block text-xs font-medium text-slate-300 mb-1">Audit Reason / Notes</label>
            <input
              type="text"
              value={adjNotes}
              onChange={(e) => setAdjNotes(e.target.value)}
              placeholder="e.g. Damaged inventory write-off, count correction..."
              className="w-full px-3 py-2 bg-slate-900 border border-slate-700 rounded-xl text-xs text-white"
            />
          </div>

          <div className="flex justify-end space-x-3 pt-4 border-t border-slate-800">
            <button
              type="button"
              onClick={() => setIsModalOpen(false)}
              className="px-4 py-2 bg-slate-800 text-slate-300 hover:text-white text-xs font-medium rounded-xl"
            >
              Cancel
            </button>
            <button
              type="submit"
              className="px-4 py-2 bg-brand-600 hover:bg-brand-500 text-white text-xs font-medium rounded-xl"
            >
              Commit Adjustment
            </button>
          </div>
        </form>
      </Modal>
    </div>
  );
};

export default StockMovements;
