import React from 'react';
import { useAuth } from '../context/AuthContext';
import { LogOut, Bell, ShieldCheck } from 'lucide-react';
import Badge from './Badge';

const Navbar = () => {
  const { user, logout } = useAuth();

  const getRoleBadgeVariant = (role) => {
    switch (role) {
      case 'ROLE_ADMIN': return 'purple';
      case 'ROLE_MANAGER': return 'info';
      default: return 'success';
    }
  };

  return (
    <header className="h-16 glass-panel border-b border-slate-800 px-6 flex items-center justify-between sticky top-0 z-20">
      <div className="flex items-center space-x-3">
        <span className="text-xs font-semibold text-slate-400 uppercase tracking-widest">Single Source of Truth System</span>
      </div>

      <div className="flex items-center space-x-4">
        {user && (
          <Badge variant={getRoleBadgeVariant(user.role)} size="md">
            <ShieldCheck className="w-3.5 h-3.5 mr-1" />
            {user.role.replace('ROLE_', '')}
          </Badge>
        )}

        <div className="h-4 w-px bg-slate-800" />

        <button
          onClick={logout}
          className="flex items-center space-x-2 px-3 py-1.5 rounded-lg text-xs font-medium text-slate-400 hover:text-rose-400 hover:bg-rose-500/10 transition"
          title="Sign out"
        >
          <LogOut className="w-4 h-4" />
          <span>Logout</span>
        </button>
      </div>
    </header>
  );
};

export default Navbar;
