import React, { useEffect, useState } from 'react';
import api from '../services/api';
import DashboardCard from '../components/DashboardCard';
import LoadingSpinner from '../components/LoadingSpinner';
import { 
  Package, 
  DollarSign, 
  AlertTriangle, 
  XCircle, 
  ShoppingCart, 
  ShoppingBag, 
  TrendingUp, 
  Layers, 
  Truck 
} from 'lucide-react';
import { 
  ResponsiveContainer, 
  AreaChart, 
  Area, 
  XAxis, 
  YAxis, 
  Tooltip, 
  PieChart, 
  Pie, 
  Cell, 
  BarChart, 
  Bar 
} from 'recharts';

const COLORS = ['#0284c7', '#10b981', '#f59e0b', '#ef4444', '#8b5cf6'];

const Dashboard = () => {
  const [summary, setSummary] = useState(null);
  const [charts, setCharts] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    const fetchData = async () => {
      try {
        const [sumRes, chartRes] = await Promise.all([
          api.get('/dashboard/summary'),
          api.get('/dashboard/charts'),
        ]);
        setSummary(sumRes.data);
        setCharts(chartRes.data);
      } catch (err) {
        setError(err.message || 'Failed to load dashboard data');
      } finally {
        setLoading(false);
      }
    };
    fetchData();
  }, []);

  if (loading) return <LoadingSpinner fullScreen />;
  if (error) return <div className="p-6 text-rose-400 bg-rose-500/10 rounded-2xl border border-rose-500/30">{error}</div>;

  return (
    <div className="space-y-8">
      {/* Header Banner */}
      <div className="flex flex-col md:flex-row md:items-center justify-between gap-4 glass-card p-6 rounded-3xl border border-slate-800">
        <div>
          <h1 className="text-2xl font-bold text-white">Executive Inventory Dashboard</h1>
          <p className="text-xs text-slate-400 mt-1">Real-time Stock Management & Business Analytics</p>
        </div>
        <div className="flex items-center space-x-2 text-xs text-emerald-400 bg-emerald-500/10 px-3 py-1.5 rounded-full border border-emerald-500/20 w-fit">
          <span className="w-2 h-2 rounded-full bg-emerald-400 animate-pulse" />
          <span>Backend Connected & Active</span>
        </div>
      </div>

      {/* KPI Cards Grid */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-5">
        <DashboardCard
          title="Total Products"
          value={summary?.totalProducts ?? 0}
          subtitle={`${summary?.totalCategories} Categories, ${summary?.totalSuppliers} Suppliers`}
          icon={Package}
          color="brand"
        />
        <DashboardCard
          title="Inventory Stock Value"
          value={`$${Number(summary?.totalStockValue || 0).toLocaleString(undefined, { minimumFractionDigits: 2 })}`}
          subtitle="Total Cost Value in Warehouse"
          icon={DollarSign}
          color="emerald"
        />
        <DashboardCard
          title="Low Stock Alerts"
          value={summary?.lowStockProductsCount ?? 0}
          subtitle="At or below reorder threshold"
          icon={AlertTriangle}
          color="amber"
        />
        <DashboardCard
          title="Out of Stock"
          value={summary?.outOfStockProductsCount ?? 0}
          subtitle="Requires immediate purchase"
          icon={XCircle}
          color="rose"
        />
      </div>

      {/* Secondary Stats */}
      <div className="grid grid-cols-1 sm:grid-cols-3 gap-5">
        <DashboardCard
          title="Today's Sales Revenue"
          value={`$${Number(summary?.todaySalesRevenue || 0).toLocaleString(undefined, { minimumFractionDigits: 2 })}`}
          subtitle={`${summary?.todaySalesCount} Completed Invoices`}
          icon={ShoppingBag}
          color="purple"
        />
        <DashboardCard
          title="Total Lifetime Revenue"
          value={`$${Number(summary?.totalLifetimeSales || 0).toLocaleString(undefined, { minimumFractionDigits: 2 })}`}
          subtitle="Cumulative Sales Volume"
          icon={TrendingUp}
          color="emerald"
        />
        <DashboardCard
          title="Pending Purchase Orders"
          value={summary?.pendingPurchaseOrdersCount ?? 0}
          subtitle={`Out of ${summary?.totalPurchaseOrdersCount} Total POs`}
          icon={ShoppingCart}
          color="brand"
        />
      </div>

      {/* Charts Section */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Sales Trend (Area Chart) */}
        <div className="lg:col-span-2 glass-card p-6 rounded-3xl border border-slate-800">
          <h2 className="text-base font-bold text-white mb-1">7-Day Sales & Revenue Trend</h2>
          <p className="text-xs text-slate-400 mb-6">Daily Revenue generated from verified sales transactions</p>
          <div className="h-72 w-full">
            <ResponsiveContainer width="100%" height="100%">
              <AreaChart data={charts?.salesTrend || []}>
                <defs>
                  <linearGradient id="salesGrad" x1="0" y1="0" x2="0" y2="1">
                    <stop offset="5%" stopColor="#0284c7" stopOpacity={0.8}/>
                    <stop offset="95%" stopColor="#0284c7" stopOpacity={0}/>
                  </linearGradient>
                </defs>
                <XAxis dataKey="date" stroke="#64748b" fontSize={12} tickLine={false} />
                <YAxis stroke="#64748b" fontSize={12} tickLine={false} tickFormatter={(v) => `$${v}`} />
                <Tooltip
                  contentStyle={{ backgroundColor: '#0f172a', borderColor: '#334155', borderRadius: '12px', color: '#fff' }}
                  formatter={(value) => [`$${Number(value).toFixed(2)}`, 'Revenue']}
                />
                <Area type="monotone" dataKey="sales" stroke="#0284c7" strokeWidth={3} fillOpacity={1} fill="url(#salesGrad)" />
              </AreaChart>
            </ResponsiveContainer>
          </div>
        </div>

        {/* Stock Status Distribution (Pie Chart) */}
        <div className="glass-card p-6 rounded-3xl border border-slate-800">
          <h2 className="text-base font-bold text-white mb-1">Stock Level Distribution</h2>
          <p className="text-xs text-slate-400 mb-6">Inventory status breakdown across active products</p>
          <div className="h-64 w-full flex items-center justify-center">
            <ResponsiveContainer width="100%" height="100%">
              <PieChart>
                <Pie
                  data={charts?.stockStatusDistribution || []}
                  cx="50%"
                  cy="50%"
                  innerRadius={60}
                  outerRadius={80}
                  paddingAngle={5}
                  dataKey="count"
                  nameKey="status"
                >
                  {(charts?.stockStatusDistribution || []).map((entry, index) => (
                    <Cell 
                      key={`cell-${index}`} 
                      fill={entry.status === 'IN_STOCK' ? '#10b981' : entry.status === 'LOW_STOCK' ? '#f59e0b' : '#ef4444'} 
                    />
                  ))}
                </Pie>
                <Tooltip
                  contentStyle={{ backgroundColor: '#0f172a', borderColor: '#334155', borderRadius: '12px', color: '#fff' }}
                />
              </PieChart>
            </ResponsiveContainer>
          </div>
          <div className="flex justify-center space-x-4 text-xs font-medium mt-2">
            <span className="flex items-center"><span className="w-2.5 h-2.5 rounded-full bg-emerald-500 mr-1.5" />In Stock</span>
            <span className="flex items-center"><span className="w-2.5 h-2.5 rounded-full bg-amber-500 mr-1.5" />Low Stock</span>
            <span className="flex items-center"><span className="w-2.5 h-2.5 rounded-full bg-rose-500 mr-1.5" />Out of Stock</span>
          </div>
        </div>
      </div>

      {/* Top Products Bar Chart */}
      <div className="glass-card p-6 rounded-3xl border border-slate-800">
        <h2 className="text-base font-bold text-white mb-1">Top Selling Products</h2>
        <p className="text-xs text-slate-400 mb-6">Highest quantity sold across all historical sales</p>
        <div className="h-64 w-full">
          <ResponsiveContainer width="100%" height="100%">
            <BarChart data={charts?.topProducts || []}>
              <XAxis dataKey="productName" stroke="#64748b" fontSize={11} tickLine={false} />
              <YAxis stroke="#64748b" fontSize={12} tickLine={false} />
              <Tooltip
                contentStyle={{ backgroundColor: '#0f172a', borderColor: '#334155', borderRadius: '12px', color: '#fff' }}
              />
              <Bar dataKey="quantitySold" fill="#8b5cf6" radius={[8, 8, 0, 0]} name="Units Sold" />
            </BarChart>
          </ResponsiveContainer>
        </div>
      </div>
    </div>
  );
};

export default Dashboard;
