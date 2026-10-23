import React, { useEffect, useState } from 'react';
import api from '../services/api';
import { useAuth } from '../context/AuthContext';
import Modal from '../components/Modal';
import Badge from '../components/Badge';
import ConfirmDialog from '../components/ConfirmDialog';
import LoadingSpinner from '../components/LoadingSpinner';
import { Plus, Search, Edit2, Trash2, Truck, Mail, Phone, MapPin, History } from 'lucide-react';

const Suppliers = () => {
  const { hasRole } = useAuth();
  const canManage = hasRole(['ROLE_ADMIN', 'ROLE_MANAGER']);

  const [suppliers, setSuppliers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [search, setSearch] = useState('');
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [currentSupplier, setCurrentSupplier] = useState(null);
  const [poHistory, setPoHistory] = useState([]);
  const [isPoModalOpen, setIsPoModalOpen] = useState(false);

  const [formData, setFormData] = useState({
    name: '',
    contactPerson: '',
    email: '',
    phone: '',
    address: '',
    status: 'ACTIVE',
  });
  const [error, setError] = useState('');
  const [isDeleteOpen, setIsDeleteOpen] = useState(false);
  const [supToDelete, setSupToDelete] = useState(null);

  const fetchSuppliers = async () => {
    setLoading(true);
    try {
      const res = await api.get('/suppliers', { params: { search } });
      setSuppliers(res.data);
    } catch (err) {
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchSuppliers();
  }, [search]);

  const handleOpenAddModal = () => {
    setCurrentSupplier(null);
    setFormData({ name: '', contactPerson: '', email: '', phone: '', address: '', status: 'ACTIVE' });
    setError('');
    setIsModalOpen(true);
  };

  const handleOpenEditModal = (sup) => {
    setCurrentSupplier(sup);
    setFormData({
      name: sup.name,
      contactPerson: sup.contactPerson || '',
      email: sup.email || '',
      phone: sup.phone || '',
      address: sup.address || '',
      status: sup.status || 'ACTIVE',
    });
    setError('');
    setIsModalOpen(true);
  };

  const handleViewPoHistory = async (sup) => {
    try {
      const res = await api.get(`/suppliers/${sup.id}/purchase-orders`);
      setPoHistory(res.data);
      setCurrentSupplier(sup);
      setIsPoModalOpen(true);
    } catch (err) {
      alert(err.message || 'Failed to fetch purchase order history');
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    try {
      if (currentSupplier) {
        await api.put(`/suppliers/${currentSupplier.id}`, formData);
      } else {
        await api.post('/suppliers', formData);
      }
      setIsModalOpen(false);
      fetchSuppliers();
    } catch (err) {
      setError(err.message || 'Failed to save supplier');
    }
  };

  const handleDelete = async () => {
    if (!supToDelete) return;
    try {
      await api.delete(`/suppliers/${supToDelete.id}`);
      fetchSuppliers();
    } catch (err) {
      alert(err.message || 'Failed to delete supplier');
    }
  };

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row items-start sm:items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-white">Supplier Directory</h1>
          <p className="text-xs text-slate-400 mt-1">Manage vendor contact details and purchase histories</p>
        </div>
        {canManage && (
          <button
            onClick={handleOpenAddModal}
            className="flex items-center space-x-2 px-4 py-2.5 bg-gradient-to-r from-brand-600 to-sky-500 hover:from-brand-500 hover:to-sky-400 text-white font-medium rounded-xl text-sm transition shadow-lg shadow-brand-600/20"
          >
            <Plus className="w-4 h-4" />
            <span>Add Supplier</span>
          </button>
        )}
      </div>

      <div className="glass-card p-4 rounded-2xl border border-slate-800 max-w-md">
        <div className="relative">
          <Search className="w-4 h-4 text-slate-500 absolute left-3.5 top-3" />
          <input
            type="text"
            placeholder="Search by vendor name or contact..."
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            className="w-full pl-10 pr-4 py-2 bg-slate-900 border border-slate-700/80 rounded-xl text-xs text-white placeholder-slate-500 focus:outline-none focus:border-brand-500"
          />
        </div>
      </div>

      {loading ? (
        <LoadingSpinner />
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-5">
          {suppliers.map((s) => (
            <div key={s.id} className="glass-card p-5 rounded-2xl border border-slate-800 flex flex-col justify-between hover:border-slate-700 transition space-y-4">
              <div>
                <div className="flex items-center justify-between mb-2">
                  <div className="p-2 bg-sky-500/10 text-sky-400 rounded-xl border border-sky-500/20">
                    <Truck className="w-5 h-5" />
                  </div>
                  <Badge variant={s.status === 'ACTIVE' ? 'success' : 'neutral'}>
                    {s.status}
                  </Badge>
                </div>

                <h3 className="text-base font-bold text-white">{s.name}</h3>
                <p className="text-xs font-medium text-brand-400 mt-0.5">{s.contactPerson || 'No contact person'}</p>

                <div className="mt-4 space-y-2 text-xs text-slate-300">
                  {s.email && (
                    <div className="flex items-center space-x-2">
                      <Mail className="w-3.5 h-3.5 text-slate-500 shrink-0" />
                      <span className="truncate">{s.email}</span>
                    </div>
                  )}
                  {s.phone && (
                    <div className="flex items-center space-x-2">
                      <Phone className="w-3.5 h-3.5 text-slate-500 shrink-0" />
                      <span>{s.phone}</span>
                    </div>
                  )}
                  {s.address && (
                    <div className="flex items-center space-x-2">
                      <MapPin className="w-3.5 h-3.5 text-slate-500 shrink-0" />
                      <span className="truncate">{s.address}</span>
                    </div>
                  )}
                </div>
              </div>

              <div className="flex items-center justify-between pt-4 border-t border-slate-800/80">
                <button
                  onClick={() => handleViewPoHistory(s)}
                  className="flex items-center space-x-1.5 text-xs text-brand-400 hover:text-brand-300 font-medium transition"
                >
                  <History className="w-3.5 h-3.5" />
                  <span>PO History</span>
                </button>

                {canManage && (
                  <div className="flex items-center space-x-2">
                    <button
                      onClick={() => handleOpenEditModal(s)}
                      className="p-1.5 bg-slate-800 hover:bg-slate-700 text-slate-300 hover:text-white rounded-lg transition"
                      title="Edit"
                    >
                      <Edit2 className="w-3.5 h-3.5" />
                    </button>
                    <button
                      onClick={() => {
                        setSupToDelete(s);
                        setIsDeleteOpen(true);
                      }}
                      className="p-1.5 bg-rose-500/10 hover:bg-rose-500/20 text-rose-400 rounded-lg transition"
                      title="Delete"
                    >
                      <Trash2 className="w-3.5 h-3.5" />
                    </button>
                  </div>
                )}
              </div>
            </div>
          ))}
        </div>
      )}

      {/* Add/Edit Modal */}
      <Modal
        isOpen={isModalOpen}
        onClose={() => setIsModalOpen(false)}
        title={currentSupplier ? 'Edit Supplier' : 'Add New Supplier'}
      >
        <form onSubmit={handleSubmit} className="space-y-4">
          {error && <div className="p-3 bg-rose-500/10 border border-rose-500/30 text-rose-400 text-xs rounded-xl">{error}</div>}
          <div>
            <label className="block text-xs font-medium text-slate-300 mb-1">Company Name *</label>
            <input
              type="text"
              value={formData.name}
              onChange={(e) => setFormData({ ...formData, name: e.target.value })}
              required
              className="w-full px-3 py-2 bg-slate-900 border border-slate-700 rounded-xl text-xs text-white"
            />
          </div>
          <div>
            <label className="block text-xs font-medium text-slate-300 mb-1">Contact Person</label>
            <input
              type="text"
              value={formData.contactPerson}
              onChange={(e) => setFormData({ ...formData, contactPerson: e.target.value })}
              className="w-full px-3 py-2 bg-slate-900 border border-slate-700 rounded-xl text-xs text-white"
            />
          </div>
          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="block text-xs font-medium text-slate-300 mb-1">Email</label>
              <input
                type="email"
                value={formData.email}
                onChange={(e) => setFormData({ ...formData, email: e.target.value })}
                className="w-full px-3 py-2 bg-slate-900 border border-slate-700 rounded-xl text-xs text-white"
              />
            </div>
            <div>
              <label className="block text-xs font-medium text-slate-300 mb-1">Phone</label>
              <input
                type="text"
                value={formData.phone}
                onChange={(e) => setFormData({ ...formData, phone: e.target.value })}
                className="w-full px-3 py-2 bg-slate-900 border border-slate-700 rounded-xl text-xs text-white"
              />
            </div>
          </div>
          <div>
            <label className="block text-xs font-medium text-slate-300 mb-1">Address</label>
            <input
              type="text"
              value={formData.address}
              onChange={(e) => setFormData({ ...formData, address: e.target.value })}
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
              {currentSupplier ? 'Save' : 'Create'}
            </button>
          </div>
        </form>
      </Modal>

      {/* PO History Modal */}
      <Modal
        isOpen={isPoModalOpen}
        onClose={() => setIsPoModalOpen(false)}
        title={`Purchase Orders - ${currentSupplier?.name}`}
        maxWidth="max-w-3xl"
      >
        <div className="space-y-4">
          {poHistory.length === 0 ? (
            <p className="text-center text-slate-400 py-6 text-xs">No purchase order history found for this supplier.</p>
          ) : (
            <table className="w-full text-left text-xs border-collapse">
              <thead>
                <tr className="border-b border-slate-800 text-slate-400 uppercase">
                  <th className="p-3">PO Number</th>
                  <th className="p-3">Order Date</th>
                  <th className="p-3">Status</th>
                  <th className="p-3 text-right">Total Amount</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-800">
                {poHistory.map((po) => (
                  <tr key={po.id}>
                    <td className="p-3 font-mono text-brand-400 font-semibold">{po.poNumber}</td>
                    <td className="p-3 text-slate-300">{new Date(po.orderDate).toLocaleDateString()}</td>
                    <td className="p-3">
                      <Badge variant={po.status === 'RECEIVED' ? 'success' : po.status === 'CANCELLED' ? 'danger' : 'warning'}>
                        {po.status}
                      </Badge>
                    </td>
                    <td className="p-3 text-right font-bold text-emerald-400">${po.totalAmount?.toFixed(2)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </div>
      </Modal>

      <ConfirmDialog
        isOpen={isDeleteOpen}
        onClose={() => setIsDeleteOpen(false)}
        onConfirm={handleDelete}
        title="Delete Supplier"
        message={`Are you sure you want to delete supplier "${supToDelete?.name}"?`}
      />
    </div>
  );
};

export default Suppliers;
