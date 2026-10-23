import React from 'react';

const LoadingSpinner = ({ fullScreen = false, size = 'md' }) => {
  const sizeClasses = {
    sm: 'w-5 h-5 border-2',
    md: 'w-8 h-8 border-3',
    lg: 'w-12 h-12 border-4',
  };

  const spinner = (
    <div className={`animate-spin rounded-full border-brand-500 border-t-transparent ${sizeClasses[size]}`} />
  );

  if (fullScreen) {
    return (
      <div className="flex flex-col items-center justify-center min-h-screen bg-slate-900 text-slate-300">
        {spinner}
        <p className="mt-4 text-sm font-medium tracking-wide text-slate-400">Loading SmartStock...</p>
      </div>
    );
  }

  return <div className="flex justify-center items-center py-6">{spinner}</div>;
};

export default LoadingSpinner;
