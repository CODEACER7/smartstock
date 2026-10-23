import React from 'react';
import { NavLink } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { 
  LayoutDashboard, 
  Package, 
  Tags, 
  Truck, 
  ShoppingCart, 
  ShoppingBag, 
  History, 
  AlertTriangle, 
  Users, 
  UserCheck,
  Boxes
} from 'lucide-react';

const Sidebar = () => {
  const { user } = useAuth();
  const role = user?.role;

  const navItems = [
    { label: 'Dashboard', path: '/dashboard', icon: LayoutDashboard, roles: ['ROLE_ADMIN', 'ROLE_MANAGER'] },
    { label: 'Products', path: '/products', icon: Package, roles: ['ROLE_ADMIN', 'ROLE_MANAGER', 'ROLE_STAFF'] },
    { label: 'Categories', path: '/categories', icon: Tags, roles: ['ROLE_ADMIN', 'ROLE_MANAGER', 'ROLE_STAFF'] },
    { label: 'Suppliers', path: '/suppliers', icon: Truck, roles: ['ROLE_ADMIN', 'ROLE_MANAGER', 'ROLE_STAFF'] },
    { label: 'Purchase Orders', path: '/purchase-orders', icon: ShoppingCart, roles: ['ROLE_ADMIN', 'ROLE_MANAGER'] },
    { label: 'Sales & POS', path: '/sales', icon: ShoppingBag, roles: ['ROLE_ADMIN', 'ROLE_MANAGER', 'ROLE_STAFF'] },
    { label: 'Stock Audit Log', path: '/stock-movements', icon: History, roles: ['ROLE_ADMIN', 'ROLE_MANAGER', 'ROLE_STAFF'] },
    { label: 'Alert Center', path: '/alerts', icon: AlertTriangle, roles: ['ROLE_ADMIN', 'ROLE_MANAGER'] },
    { label: 'User Management', path: '/users', icon: Users, roles: ['ROLE_ADMIN'] },
    { label: 'My Profile', path: '/profile', icon: UserCheck, roles: ['ROLE_ADMIN', 'ROLE_MANAGER', 'ROLE_STAFF'] },
  ];

  const filteredNavItems = navItems.filter(item => item.roles.includes(role));

  return (
    <aside className="w-64 glass-panel border-r border-slate-800 flex flex-col h-screen sticky top-0 z-30">
      {/* Brand Header */}
      <div className="flex items-center space-x-3 px-6 py-5 border-b border-slate-800/80">
        <div className="p-2 bg-gradient-to-tr from-brand-600 to-sky-400 rounded-xl shadow-lg glow-brand">
          <Boxes className="w-6 h-6 text-white" />
        </div>
        <div>
          <h1 className="text-lg font-bold text-white tracking-wider">SmartStock</h1>
          <p className="text-[10px] font-semibold text-brand-400 uppercase tracking-widest">Enterprise Inventory</p>
        </div>
      </div>

      {/* Navigation Links */}
      <nav className="flex-1 px-3 py-4 space-y-1 overflow-y-auto">
        {filteredNavItems.map((item) => {
          const Icon = item.icon;
          return (
            <NavLink
              key={item.path}
              to={item.path}
              className={({ isActive }) =>
                `flex items-center space-x-3 px-3.5 py-2.5 rounded-xl text-sm font-medium transition-all duration-200 ${
                  isActive
                    ? 'bg-brand-600 text-white shadow-lg shadow-brand-600/25'
                    : 'text-slate-400 hover:text-slate-100 hover:bg-slate-800/60'
                }`
              }
            >
              <Icon className="w-4 h-4" />
              <span>{item.label}</span>
            </NavLink>
          );
        })}
      </nav>

      {/* User Info Footer */}
      <div className="p-4 border-t border-slate-800/80 bg-slate-950/40">
        <div className="flex items-center space-x-3">
          <div className="w-9 h-9 rounded-full bg-brand-600/20 border border-brand-500/40 flex items-center justify-center text-brand-400 font-bold text-sm">
            {user?.fullName?.charAt(0) || 'U'}
          </div>
          <div className="flex-1 min-w-0">
            <p className="text-xs font-semibold text-white truncate">{user?.fullName}</p>
            <p className="text-[10px] text-brand-400 font-medium truncate">{user?.role?.replace('ROLE_', '')}</p>
          </div>
        </div>
      </div>
    </aside>
  );
};

export default Sidebar;
