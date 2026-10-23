import React from 'react';
import { useAuth } from '../context/AuthContext';
import Badge from '../components/Badge';
import { UserCheck, Shield, Mail, Key, Calendar } from 'lucide-react';

const Profile = () => {
  const { user } = useAuth();

  return (
    <div className="max-w-2xl mx-auto space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-white">My Profile</h1>
        <p className="text-xs text-slate-400 mt-1">Authenticated Account Overview and Permissions</p>
      </div>

      <div className="glass-card p-6 rounded-3xl border border-slate-800 space-y-6">
        <div className="flex items-center space-x-4 pb-6 border-b border-slate-800">
          <div className="w-16 h-16 rounded-2xl bg-gradient-to-tr from-brand-600 to-sky-400 flex items-center justify-center text-white font-extrabold text-2xl shadow-xl glow-brand">
            {user?.fullName?.charAt(0) || 'U'}
          </div>
          <div>
            <h2 className="text-xl font-bold text-white">{user?.fullName}</h2>
            <p className="text-xs text-slate-400">@{user?.username}</p>
            <div className="mt-2">
              <Badge variant="purple" size="lg">
                {user?.role?.replace('ROLE_', '')} ROLE
              </Badge>
            </div>
          </div>
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-2 gap-4 text-xs">
          <div className="p-4 bg-slate-900/80 rounded-2xl border border-slate-800">
            <span className="text-slate-400 flex items-center mb-1"><Mail className="w-4 h-4 mr-1.5 text-brand-400" /> Email Address</span>
            <span className="text-white font-semibold text-sm">{user?.email}</span>
          </div>

          <div className="p-4 bg-slate-900/80 rounded-2xl border border-slate-800">
            <span className="text-slate-400 flex items-center mb-1"><Shield className="w-4 h-4 mr-1.5 text-emerald-400" /> Account Status</span>
            <span className="text-emerald-400 font-semibold text-sm">Active & Verified</span>
          </div>
        </div>

        <div className="p-5 bg-slate-900/60 rounded-2xl border border-slate-800/80 space-y-3">
          <h3 className="text-xs font-semibold uppercase tracking-wider text-slate-400">Granted Role Permissions</h3>
          <ul className="text-xs text-slate-300 space-y-2">
            {user?.role === 'ROLE_ADMIN' && (
              <>
                <li className="flex items-center text-emerald-400">✓ Full System Administration & User Management</li>
                <li className="flex items-center text-emerald-400">✓ Product, Category, and Supplier CRUD Operations</li>
                <li className="flex items-center text-emerald-400">✓ Purchase Order Creation, Status Modification & Stock Receiving</li>
                <li className="flex items-center text-emerald-400">✓ Sales Terminal, Stock Audit Log & Reorder Analytics</li>
              </>
            )}
            {user?.role === 'ROLE_MANAGER' && (
              <>
                <li className="flex items-center text-emerald-400">✓ Product, Category, and Supplier Management</li>
                <li className="flex items-center text-emerald-400">✓ Purchase Order Creation & Stock Receiving</li>
                <li className="flex items-center text-emerald-400">✓ POS Sales Creation, Stock Audit Log & Dashboard Analytics</li>
              </>
            )}
            {user?.role === 'ROLE_STAFF' && (
              <>
                <li className="flex items-center text-emerald-400">✓ View Product Catalog & Stock Levels</li>
                <li className="flex items-center text-emerald-400">✓ Process Sales & Generate Customer Invoices</li>
                <li className="flex items-center text-emerald-400">✓ View Personal Sales History & Audit Logs</li>
              </>
            )}
          </ul>
        </div>
      </div>
    </div>
  );
};

export default Profile;
