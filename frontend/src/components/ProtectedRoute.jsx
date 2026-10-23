import React from 'react';
import { Navigate, Outlet } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import LoadingSpinner from './LoadingSpinner';

const ProtectedRoute = ({ allowedRoles }) => {
  const { user, loading } = useAuth();

  if (loading) {
    return <LoadingSpinner fullScreen />;
  }

  if (!user) {
    return <Navigate to="/login" replace />;
  }

  if (allowedRoles && !allowedRoles.includes(user.role)) {
    return (
      <div className="flex flex-col items-center justify-center min-h-screen p-6 text-center">
        <h1 className="text-4xl font-bold text-red-500 mb-2">403 - Access Denied</h1>
        <p className="text-slate-400 mb-6">You do not have permission to view this page.</p>
        <a href="/dashboard" className="px-5 py-2.5 bg-brand-600 hover:bg-brand-500 text-white rounded-lg transition font-medium">
          Return to Dashboard
        </a>
      </div>
    );
  }

  return <Outlet />;
};

export default ProtectedRoute;
