import React, { useEffect, useState } from 'react';
import api from '../services/api';
import { useAuth } from '../context/AuthContext';
import Modal from '../components/Modal';
import Badge from '../components/Badge';
import LoadingSpinner from '../components/LoadingSpinner';
import { Plus, ShoppingBag, Search, Eye, AlertCircle, Printer, XCircle } from 'lucide-react';

const Sales = () => {
  const [sales, setSales] = useState([]);
  const [products, setProducts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [search, setSearch] = useState('');

  // Modals
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [selectedInvoice, setSelectedInvoice] = useState(null);
  const [isInvoiceOpen, setIsInvoiceOpen] = useState(false);

  // Form State
  const [customerName, setCustomerName] = useState('');
  const [customerContact, setCustomerContact] = useState('');
  const [saleItems, setSaleItems] = useState([
    { productId: '', quantity: 1, unitPrice: 0, availableStock: 0 }
  ]);
  const [stockError, setStockError] = useState('');

  const fetchSales = async () => {
    setLoading(true);
    try {
      const [salesRes, prodRes] = await Promise.all([
        api.get('/sales', { params: { search } }),
        api.get('/products'),
      ]);
      setSales(salesRes.data);
      setProducts(prodRes.data);
    } catch (err) {
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchSales();
  }, [search]);

  const handleOpenAddModal = () => {
    setCustomerName('Walk-in Customer');
    setCustomerContact('');
    const firstProd = products.find(p => p.stockQuantity > 0) || products[0];
    setSaleItems([
      {
        productId: firstProd?.id || '',
        quantity: 1,
        unitPrice: firstProd?.price || 0,
        availableStock: firstProd?.stockQuantity || 0
      }
    ]);
    setStockError('');
    setIsModalOpen(true);
  };

  const handleItemProductChange = (index, prodId) => {
    const selectedProd = products.find(p => p.id === parseInt(prodId, 10));
    const newItems = [...saleItems];
    newItems[index].productId = prodId;
    if (selectedProd) {
      newItems[index].unitPrice = selectedProd.price || 0;
      newItems[index].availableStock = selectedProd.stockQuantity || 0;
    }
    setSaleItems(newItems);
  };

  const handleItemChange = (index, field, val) => {
    const newItems = [...saleItems];
    newItems[index][field] = val;
    setSaleItems(newItems);
  };

  const addLineItem = () => {
    const firstProd = products.find(p => p.stockQuantity > 0) || products[0];
    setSaleItems([
      ...saleItems,
      {
        productId: firstProd?.id || '',
        quantity: 1,
        unitPrice: firstProd?.price || 0,
        availableStock: firstProd?.stockQuantity || 0
      }
    ]);
  };

  const removeLineItem = (index) => {
    if (saleItems.length === 1) return;
    setSaleItems(saleItems.filter((_, i) => i !== index));
  };

  const calculateTotal = () => {
    return saleItems.reduce((acc, item) => acc + (parseFloat(item.quantity || 0) * parseFloat(item.unitPrice || 0)), 0);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setStockError('');

    // Pre-validate frontend stock limit
    for (let item of saleItems) {
      if (parseInt(item.quantity, 10) > item.availableStock) {
        setStockError(`Insufficient Stock! Requested ${item.quantity} units, but only ${item.availableStock} available.`);
        return;
      }
    }

    try {
      const payload = {
        customerName,
        customerContact,
        items: saleItems.map(item => ({
          productId: parseInt(item.productId, 10),
          quantity: parseInt(item.quantity, 10),
          unitPrice: parseFloat(item.unitPrice),
        })),
      };

      const res = await api.post('/sales', payload);
      setIsModalOpen(false);
      setSelectedInvoice(res.data);
      setIsInvoiceOpen(true);
      fetchSales();
    } catch (err) {
      setStockError(err.message || 'Failed to complete sale transaction');
    }
  };

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row items-start sm:items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-white">Sales & POS Terminal</h1>
          <p className="text-xs text-slate-400 mt-1">Execute sales transactions with automatic transactional stock deductions</p>
        </div>
        <button
          onClick={handleOpenAddModal}
          className="flex items-center space-x-2 px-4 py-2.5 bg-gradient-to-r from-emerald-600 to-teal-500 hover:from-emerald-500 hover:to-teal-400 text-white font-medium rounded-xl text-sm transition shadow-lg shadow-emerald-600/20"
        >
          <Plus className="w-4 h-4" />
          <span>New Sale Transaction</span>
        </button>
      </div>

      <div className="glass-card p-4 rounded-2xl border border-slate-800 max-w-md">
        <div className="relative">
          <Search className="w-4 h-4 text-slate-500 absolute left-3.5 top-3" />
          <input
            type="text"
            placeholder="Search invoice # or customer name..."
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            className="w-full pl-10 pr-4 py-2 bg-slate-900 border border-slate-700/80 rounded-xl text-xs text-white placeholder-slate-500 focus:outline-none focus:border-brand-500"
          />
        </div>
      </div>

      {loading ? (
        <LoadingSpinner />
      ) : (
        <div className="glass-card rounded-2xl border border-slate-800 overflow-hidden">
          <div className="overflow-x-auto">
            <table className="w-full text-left text-xs border-collapse">
              <thead>
                <tr className="bg-slate-900/80 border-b border-slate-800 text-slate-400 uppercase font-semibold">
                  <th className="p-4">Invoice #</th>
                  <th className="p-4">Date & Time</th>
                  <th className="p-4">Customer</th>
                  <th className="p-4">Cashier</th>
                  <th className="p-4 text-center">Item Count</th>
                  <th className="p-4 text-right">Total Revenue</th>
                  <th className="p-4 text-right">Actions</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-800/60">
                {sales.length === 0 ? (
                  <tr>
                    <td colSpan="7" className="p-8 text-center text-slate-500">No sales transactions recorded.</td>
                  </tr>
                ) : (
                  sales.map((sale) => (
                    <tr key={sale.id} className="hover:bg-slate-800/40 transition">
                      <td className="p-4 font-mono text-emerald-400 font-semibold">{sale.invoiceNumber}</td>
                      <td className="p-4 text-slate-300">{new Date(sale.saleDate).toLocaleString()}</td>
                      <td className="p-4 font-medium text-white">{sale.customerName}</td>
                      <td className="p-4 text-slate-300">{sale.user?.fullName}</td>
                      <td className="p-4 text-center font-bold text-slate-200">{sale.items?.length || 0}</td>
                      <td className="p-4 text-right font-bold text-emerald-400">${sale.totalAmount?.toFixed(2)}</td>
                      <td className="p-4 text-right">
                        <button
                          onClick={() => { setSelectedInvoice(sale); setIsInvoiceOpen(true); }}
                          className="p-1.5 bg-slate-800 hover:bg-slate-700 text-slate-300 hover:text-white rounded-lg transition"
                          title="View Invoice"
                        >
                          <Eye className="w-3.5 h-3.5" />
                        </button>
                      </td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {/* New Sale Modal */}
      <Modal
        isOpen={isModalOpen}
        onClose={() => setIsModalOpen(false)}
        title="Create New Sale Transaction"
        maxWidth="max-w-3xl"
      >
        <form onSubmit={handleSubmit} className="space-y-4">
          {stockError && (
            <div className="p-4 bg-rose-500/10 border border-rose-500/30 text-rose-400 text-xs rounded-xl flex items-start space-x-3">
              <AlertCircle className="w-5 h-5 shrink-0 mt-0.5" />
              <span>{stockError}</span>
            </div>
          )}

          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="block text-xs font-medium text-slate-300 mb-1">Customer Name</label>
              <input
                type="text"
                value={customerName}
                onChange={(e) => setCustomerName(e.target.value)}
                placeholder="Walk-in Customer"
                className="w-full px-3 py-2 bg-slate-900 border border-slate-700 rounded-xl text-xs text-white"
              />
            </div>
            <div>
              <label className="block text-xs font-medium text-slate-300 mb-1">Customer Phone / Email</label>
              <input
                type="text"
                value={customerContact}
                onChange={(e) => setCustomerContact(e.target.value)}
                placeholder="Optional contact info"
                className="w-full px-3 py-2 bg-slate-900 border border-slate-700 rounded-xl text-xs text-white"
              />
            </div>
          </div>

          <div className="pt-2">
            <label className="block text-xs font-semibold text-slate-300 uppercase tracking-wider mb-2">
              Cart Items
            </label>
            <div className="space-y-3">
              {saleItems.map((item, idx) => (
                <div key={idx} className="grid grid-cols-12 gap-2 items-center bg-slate-900/60 p-3 rounded-xl border border-slate-800">
                  <div className="col-span-5">
                    <select
                      value={item.productId}
                      onChange={(e) => handleItemProductChange(idx, e.target.value)}
                      required
                      className="w-full px-2.5 py-1.5 bg-slate-900 border border-slate-700 rounded-lg text-xs text-white"
                    >
                      <option value="">Select Product</option>
                      {products.map(p => (
                        <option key={p.id} value={p.id} disabled={p.stockQuantity <= 0}>
                          {p.name} (Stock: {p.stockQuantity}) - ${p.price?.toFixed(2)}
                        </option>
                      ))}
                    </select>
                  </div>
                  <div className="col-span-2">
                    <input
                      type="number"
                      min="1"
                      max={item.availableStock}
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
                      value={item.unitPrice}
                      onChange={(e) => handleItemChange(idx, 'unitPrice', e.target.value)}
                      required
                      className="w-full px-2.5 py-1.5 bg-slate-900 border border-slate-700 rounded-lg text-xs text-white"
                    />
                  </div>
                  <div className="col-span-2 text-right flex items-center justify-end space-x-2">
                    <span className="text-xs font-semibold text-emerald-400">
                      ${((parseFloat(item.quantity || 0) * parseFloat(item.unitPrice || 0))).toFixed(2)}
                    </span>
                    {saleItems.length > 1 && (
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
              <span>Add Another Item to Sale</span>
            </button>
          </div>

          <div className="flex items-center justify-between pt-4 border-t border-slate-800">
            <div>
              <span className="text-xs text-slate-400">Total Invoice Amount: </span>
              <span className="text-xl font-bold text-emerald-400 ml-1">${calculateTotal().toFixed(2)}</span>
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
                className="px-5 py-2 bg-emerald-600 hover:bg-emerald-500 text-white text-xs font-semibold rounded-xl transition shadow-lg shadow-emerald-600/20"
              >
                Complete Sale & Deduct Stock
              </button>
            </div>
          </div>
        </form>
      </Modal>

      {/* Invoice Modal */}
      <Modal
        isOpen={isInvoiceOpen}
        onClose={() => setIsInvoiceOpen(false)}
        title="Official Invoice Receipt"
        maxWidth="max-w-xl"
      >
        {selectedInvoice && (
          <div className="space-y-6 text-xs bg-slate-900 p-6 rounded-2xl border border-slate-800">
            <div className="flex justify-between items-start border-b border-slate-800 pb-4">
              <div>
                <h2 className="text-lg font-bold text-white tracking-wide">SmartStock Store</h2>
                <p className="text-slate-400 text-[11px]">Invoice #{selectedInvoice.invoiceNumber}</p>
                <p className="text-slate-400 text-[11px]">Date: {new Date(selectedInvoice.saleDate).toLocaleString()}</p>
              </div>
              <div className="text-right">
                <p className="font-semibold text-white">Customer: {selectedInvoice.customerName}</p>
                {selectedInvoice.customerContact && <p className="text-slate-400">{selectedInvoice.customerContact}</p>}
                <p className="text-slate-400 mt-1">Processed By: {selectedInvoice.user?.fullName}</p>
              </div>
            </div>

            <table className="w-full text-left border-collapse">
              <thead>
                <tr className="border-b border-slate-800 text-slate-400 uppercase">
                  <th className="py-2">Item</th>
                  <th className="py-2 text-center">Qty</th>
                  <th className="py-2 text-right">Price</th>
                  <th className="py-2 text-right">Subtotal</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-800">
                {selectedInvoice.items?.map(item => (
                  <tr key={item.id}>
                    <td className="py-2 font-medium text-white">{item.product?.name}</td>
                    <td className="py-2 text-center text-slate-300">{item.quantity}</td>
                    <td className="py-2 text-right text-slate-300">${item.unitPrice?.toFixed(2)}</td>
                    <td className="py-2 text-right font-semibold text-emerald-400">${item.subtotal?.toFixed(2)}</td>
                  </tr>
                ))}
              </tbody>
            </table>

            <div className="flex justify-between items-center pt-4 border-t border-slate-800">
              <span className="text-base font-bold text-white">Total Amount Paid:</span>
              <span className="text-xl font-extrabold text-emerald-400">${selectedInvoice.totalAmount?.toFixed(2)}</span>
            </div>

            <div className="flex justify-end space-x-3 pt-2">
              <button
                onClick={() => window.print()}
                className="px-4 py-2 bg-slate-800 hover:bg-slate-700 text-slate-200 text-xs font-medium rounded-xl flex items-center space-x-2"
              >
                <Printer className="w-4 h-4" />
                <span>Print Receipt</span>
              </button>
            </div>
          </div>
        )}
      </Modal>
    </div>
  );
};

export default Sales;
