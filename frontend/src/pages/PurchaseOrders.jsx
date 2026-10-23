import React, { useEffect, useState } from 'react';
import api from '../services/api';
import { useAuth } from '../context/AuthContext';
import Modal from '../components/Modal';
import Badge from '../components/Badge';
import ConfirmDialog from '../components/ConfirmDialog';
import LoadingSpinner from '../components/LoadingSpinner';
import { Plus, ShoppingCart, CheckCircle, XCircle, Eye, Trash2 } from 'lucide-react';

const PurchaseOrders = () => {
  const { hasRole } = useAuth();
  const canManage = hasRole(['ROLE_ADMIN', 'ROLE_MANAGER']);

  const [orders, setOrders] = useState([]);
  const [suppliers, setSuppliers] = useState([]);
  const [products, setProducts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [statusFilter, setStatusFilter] = useState('');

  // Modals
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [viewPo, setViewPo] = useState(null);
  const [isViewOpen, setIsViewOpen] = useState(false);

  // Form State for New PO
  const [supplierId, setSupplierId] = useState('');
  const [expectedDeliveryDate, setExpectedDeliveryDate] = useState('');
  const [poItems, setPoItems] = useState([
    { productId: '', quantity: 1, unitCost: 0 }
  ]);
  const [error, setError] = useState('');

  const fetchOrders = async () => {
    setLoading(true);
    try {
      const params = {};
      if (statusFilter) params.status = statusFilter;

      const [poRes, supRes, prodRes] = await Promise.all([
        api.get('/purchase-orders', { params }),
        api.get('/suppliers'),
        api.get('/products'),
      ]);

      setOrders(poRes.data);
      setSuppliers(supRes.data);
      setProducts(prodRes.data);
    } catch (err) {
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchOrders();
  }, [statusFilter]);

  const handleOpenAddModal = () => {
    setSupplierId(suppliers[0]?.id || '');
    setExpectedDeliveryDate(new Date(Date.now() + 7 * 86400000).toISOString().split('T')[0]);
    setPoItems([{ productId: products[0]?.id || '', quantity: 10, unitCost: products[0]?.costPrice || 0 }]);
    setError('');
    setIsModalOpen(true);
  };

  const handleItemProductChange = (index, prodId) => {
    const selectedProd = products.find(p => p.id === parseInt(prodId, 10));
    const newItems = [...poItems];
    newItems[index].productId = prodId;
    if (selectedProd) {
      newItems[index].unitCost = selectedProd.costPrice || 0;
    }
    setPoItems(newItems);
  };

  const handleItemChange = (index, field, val) => {
    const newItems = [...poItems];
    newItems[index][field] = val;
    setPoItems(newItems);
  };

  const addLineItem = () => {
    setPoItems([...poItems, { productId: products[0]?.id || '', quantity: 1, unitCost: products[0]?.costPrice || 0 }]);
  };

  const removeLineItem = (index) => {
    if (poItems.length === 1) return;
    setPoItems(poItems.filter((_, i) => i !== index));
  };

  const calculateTotal = () => {
    return poItems.reduce((acc, item) => acc + (parseFloat(item.quantity || 0) * parseFloat(item.unitCost || 0)), 0);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    try {
      const payload = {
        supplierId: parseInt(supplierId, 10),
        expectedDeliveryDate,
        items: poItems.map(item => ({
          productId: parseInt(item.productId, 10),
          quantity: parseInt(item.quantity, 10),
          unitCost: parseFloat(item.unitCost),
        })),
      };

      await api.post('/purchase-orders', payload);
      setIsModalOpen(false);
      fetchOrders();
    } catch (err) {
      setError(err.message || 'Failed to create purchase order');
    }
  };

  const handleReceive = async (poId) => {
    if (!window.confirm('Are you sure you want to receive this stock into inventory?')) return;
    try {
      await api.put(`/purchase-orders/${poId}/receive`);
      fetchOrders();
      if (isViewOpen) setIsViewOpen(false);
    } catch (err) {
      alert(err.message || 'Failed to receive purchase order');
    }
  };

  const handleCancel = async (poId) => {
    if (!window.confirm('Are you sure you want to cancel this purchase order?')) return;
    try {
      await api.put(`/purchase-orders/${poId}/cancel`);
      fetchOrders();
      if (isViewOpen) setIsViewOpen(false);
    } catch (err) {
      alert(err.message || 'Failed to cancel purchase order');
    }
  };

  const getStatusBadge = (status) => {
    switch (status) {
      case 'RECEIVED': return <Badge variant="success">RECEIVED</Badge>;
      case 'CANCELLED': return <Badge variant="danger">CANCELLED</Badge>;
      case 'ORDERED': return <Badge variant="info">ORDERED</Badge>;
      default: return <Badge variant="warning">DRAFT</Badge>;
    }
  };

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row items-start sm:items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-white">Purchase Orders</h1>
          <p className="text-xs text-slate-400 mt-1">Issue stock reorders and manage incoming inventory shipments</p>
        </div>
        {canManage && (
          <button
            onClick={handleOpenAddModal}
            className="flex items-center space-x-2 px-4 py-2.5 bg-gradient-to-r from-brand-600 to-sky-500 hover:from-brand-500 hover:to-sky-400 text-white font-medium rounded-xl text-sm transition shadow-lg shadow-brand-600/20"
          >
            <Plus className="w-4 h-4" />
            <span>Create Purchase Order</span>
          </button>
        )}
      </div>

      <div className="glass-card p-4 rounded-2xl border border-slate-800 max-w-xs">
        <select
          value={statusFilter}
          onChange={(e) => setStatusFilter(e.target.value)}
          className="w-full bg-slate-900 border border-slate-700/80 rounded-xl px-3 py-2 text-xs text-slate-300 focus:outline-none focus:border-brand-500"
        >
          <option value="">All Statuses</option>
          <option value="DRAFT">DRAFT</option>
          <option value="ORDERED">ORDERED</option>
          <option value="RECEIVED">RECEIVED</option>
          <option value="CANCELLED">CANCELLED</option>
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
                  <th className="p-4">PO Number</th>
                  <th className="p-4">Supplier</th>
                  <th className="p-4">Order Date</th>
                  <th className="p-4">Expected Delivery</th>
                  <th className="p-4">Status</th>
                  <th className="p-4 text-right">Total Amount</th>
                  <th className="p-4 text-right">Actions</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-800/60">
                {orders.length === 0 ? (
                  <tr>
                    <td colSpan="7" className="p-8 text-center text-slate-500">No purchase orders found.</td>
                  </tr>
                ) : (
                  orders.map((po) => (
                    <tr key={po.id} className="hover:bg-slate-800/40 transition">
                      <td className="p-4 font-mono text-brand-400 font-semibold">{po.poNumber}</td>
                      <td className="p-4 font-semibold text-white">{po.supplier?.name}</td>
                      <td className="p-4 text-slate-300">{new Date(po.orderDate).toLocaleDateString()}</td>
                      <td className="p-4 text-slate-300">{po.expectedDeliveryDate || '-'}</td>
                      <td className="p-4">{getStatusBadge(po.status)}</td>
                      <td className="p-4 text-right font-bold text-emerald-400">${po.totalAmount?.toFixed(2)}</td>
                      <td className="p-4 text-right space-x-2">
                        <button
                          onClick={() => { setViewPo(po); setIsViewOpen(true); }}
                          className="p-1.5 bg-slate-800 hover:bg-slate-700 text-slate-300 hover:text-white rounded-lg transition"
                          title="View PO Details"
                        >
                          <Eye className="w-3.5 h-3.5" />
                        </button>

                        {canManage && (po.status === 'ORDERED' || po.status === 'DRAFT') && (
                          <>
                            <button
                              onClick={() => handleReceive(po.id)}
                              className="px-2.5 py-1 bg-emerald-500/10 hover:bg-emerald-500/20 border border-emerald-500/30 text-emerald-400 font-medium rounded-lg transition"
                            >
                              Receive Stock
                            </button>
                            <button
                              onClick={() => handleCancel(po.id)}
                              className="p-1.5 bg-rose-500/10 hover:bg-rose-500/20 text-rose-400 rounded-lg transition"
                              title="Cancel PO"
                            >
                              <XCircle className="w-3.5 h-3.5" />
                            </button>
                          </>
                        )}
                      </td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {/* New PO Modal */}
      <Modal
        isOpen={isModalOpen}
        onClose={() => setIsModalOpen(false)}
        title="Create Purchase Order"
        maxWidth="max-w-3xl"
      >
        <form onSubmit={handleSubmit} className="space-y-4">
          {error && <div className="p-3 bg-rose-500/10 border border-rose-500/30 text-rose-400 text-xs rounded-xl">{error}</div>}

          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="block text-xs font-medium text-slate-300 mb-1">Supplier *</label>
              <select
                value={supplierId}
                onChange={(e) => setSupplierId(e.target.value)}
                required
                className="w-full px-3 py-2 bg-slate-900 border border-slate-700 rounded-xl text-xs text-white"
              >
                <option value="">Select Supplier</option>
                {suppliers.map(s => <option key={s.id} value={s.id}>{s.name}</option>)}
              </select>
            </div>
            <div>
              <label className="block text-xs font-medium text-slate-300 mb-1">Expected Delivery Date</label>
              <input
                type="date"
                value={expectedDeliveryDate}
                onChange={(e) => setExpectedDeliveryDate(e.target.value)}
                className="w-full px-3 py-2 bg-slate-900 border border-slate-700 rounded-xl text-xs text-white"
              />
            </div>
          </div>

          <div className="pt-2">
            <label className="block text-xs font-semibold text-slate-300 uppercase tracking-wider mb-2">
              Line Items
            </label>
            <div className="space-y-3">
              {poItems.map((item, idx) => (
                <div key={idx} className="grid grid-cols-12 gap-2 items-center bg-slate-900/60 p-3 rounded-xl border border-slate-800">
                  <div className="col-span-5">
                    <select
                      value={item.productId}
                      onChange={(e) => handleItemProductChange(idx, e.target.value)}
                      required
                      className="w-full px-2.5 py-1.5 bg-slate-900 border border-slate-700 rounded-lg text-xs text-white"
                    >
                      <option value="">Select Product</option>
                      {products.map(p => <option key={p.id} value={p.id}>{p.name} ({p.sku})</option>)}
                    </select>
                  </div>
                  <div className="col-span-2">
                    <input
                      type="number"
                      min="1"
                      placeholder="Qty"
                      value={item.quantity}
                      onChange={(e) => handleItemChange(idx, 'quantity', e.target.value)}
                      required
                      className="w-full px-2.5 py-1.5 bg-slate-900 border border-slate-700 rounded-lg text-xs text-white"
                    />
                  </div>
                  <div className="col-span-3">
                    <input
                      type="number"
                      step="0.01"
                      placeholder="Unit Cost"
                      value={item.unitCost}
                      onChange={(e) => handleItemChange(idx, 'unitCost', e.target.value)}
                      required
                      className="w-full px-2.5 py-1.5 bg-slate-900 border border-slate-700 rounded-lg text-xs text-white"
                    />
                  </div>
                  <div className="col-span-2 text-right flex items-center justify-end space-x-2">
                    <span className="text-xs font-semibold text-emerald-400">
                      ${((parseFloat(item.quantity || 0) * parseFloat(item.unitCost || 0))).toFixed(2)}
                    </span>
                    {poItems.length > 1 && (
                      <button
                        type="button"
                        onClick={() => removeLineItem(idx)}
                        className="text-rose-400 hover:text-rose-300 p-1"
                      >
                        <XCircle className="w-4 h-4" />
                      </button>
                    )}
                  </div>
                </div>
              ))}
            </div>

            <button
              type="button"
              onClick={addLineItem}
              className="mt-3 text-xs font-medium text-brand-400 hover:text-brand-300 flex items-center space-x-1"
            >
              <Plus className="w-3.5 h-3.5" />
              <span>Add Another Item</span>
            </button>
          </div>

          <div className="flex items-center justify-between pt-4 border-t border-slate-800">
            <div>
              <span className="text-xs text-slate-400">Calculated PO Total: </span>
              <span className="text-lg font-bold text-emerald-400 ml-1">${calculateTotal().toFixed(2)}</span>
            </div>
            <div className="flex space-x-3">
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
                Issue Order
              </button>
            </div>
          </div>
        </form>
      </Modal>

      {/* View PO Detail Modal */}
      <Modal
        isOpen={isViewOpen}
        onClose={() => setIsViewOpen(false)}
        title={`Purchase Order ${viewPo?.poNumber}`}
        maxWidth="max-w-2xl"
      >
        {viewPo && (
          <div className="space-y-4 text-xs">
            <div className="grid grid-cols-2 gap-4 bg-slate-900 p-4 rounded-xl border border-slate-800">
              <div>
                <p className="text-slate-400">Supplier: <span className="font-semibold text-white">{viewPo.supplier?.name}</span></p>
                <p className="text-slate-400 mt-1">Order Date: <span className="text-slate-200">{new Date(viewPo.orderDate).toLocaleString()}</span></p>
              </div>
              <div>
                <p className="text-slate-400">Status: <span className="ml-1">{getStatusBadge(viewPo.status)}</span></p>
                <p className="text-slate-400 mt-1">Issued By: <span className="text-slate-200">{viewPo.createdBy?.fullName}</span></p>
              </div>
            </div>

            <table className="w-full text-left border-collapse">
              <thead>
                <tr className="border-b border-slate-800 text-slate-400 uppercase">
                  <th className="p-2.5">Product</th>
                  <th className="p-2.5 text-center">Qty</th>
                  <th className="p-2.5 text-right">Unit Cost</th>
                  <th className="p-2.5 text-right">Subtotal</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-800">
                {viewPo.items?.map(i => (
                  <tr key={i.id}>
                    <td className="p-2.5 font-medium text-white">{i.product?.name} ({i.product?.sku})</td>
                    <td className="p-2.5 text-center text-slate-200">{i.quantity}</td>
                    <td className="p-2.5 text-right text-slate-300">${i.unitCost?.toFixed(2)}</td>
                    <td className="p-2.5 text-right font-semibold text-emerald-400">${i.subtotal?.toFixed(2)}</td>
                  </tr>
                ))}
              </tbody>
            </table>

            <div className="flex justify-between items-center pt-3 border-t border-slate-800">
              <span className="text-sm font-bold text-white">Grand Total: ${viewPo.totalAmount?.toFixed(2)}</span>
              {canManage && (viewPo.status === 'ORDERED' || viewPo.status === 'DRAFT') && (
                <button
                  onClick={() => handleReceive(viewPo.id)}
                  className="px-4 py-2 bg-emerald-600 hover:bg-emerald-500 text-white font-medium rounded-xl text-xs transition"
                >
                  Receive Stock Now
                </button>
              )}
            </div>
          </div>
        )}
      </Modal>
    </div>
  );
};

export default PurchaseOrders;
