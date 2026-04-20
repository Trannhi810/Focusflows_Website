import React from 'react';
import { Outlet, Link, useLocation } from 'react-router-dom';
import { LayoutDashboard, CheckSquare, Timer, Brain, BarChart3, User, Shield, LogOut } from 'lucide-react';

const Sidebar = () => {
  const location = useLocation();
  
  const navItems = [
    { name: 'Dashboard', path: '/', icon: <LayoutDashboard size={20} /> },
    { name: 'Tasks', path: '/tasks', icon: <CheckSquare size={20} /> },
    { name: 'Timer', path: '/timer', icon: <Timer size={20} /> },
    { name: 'Study Tools', path: '/study', icon: <Brain size={20} /> },
    { name: 'Stats', path: '/stats', icon: <BarChart3 size={20} /> },
    { name: 'Profile', path: '/profile', icon: <User size={20} /> },
    { name: 'Admin', path: '/admin', icon: <Shield size={20} /> },
  ];

  return (
    <div className="w-64 h-screen bg-white border-r border-slate-200 flex flex-col pt-8 pb-4 shadow-sm relative z-10">
      <div className="px-6 mb-10">
        <h1 className="text-2xl font-black tracking-tight text-slate-800 flex items-center gap-2">
          <div className="bg-primary-600 w-8 h-8 rounded-xl flex items-center justify-center shadow-lg shadow-primary-500/30">
            <span className="text-white text-lg leading-none">F</span>
          </div>
          FocusFlow
        </h1>
      </div>
      
      <div className="px-4 mb-2 text-xs font-bold text-slate-400 uppercase tracking-widest">Main Menu</div>
      <nav className="flex-1 px-4 space-y-1.5 overflow-y-auto">
        {navItems.map((item) => {
          const isActive = location.pathname === item.path || (item.path !== '/' && location.pathname.startsWith(item.path));
          return (
            <Link
              key={item.path}
              to={item.path}
              className={`flex items-center gap-3 px-4 py-3 rounded-xl transition-all duration-200 font-medium ${
                isActive 
                  ? 'bg-primary-50 text-primary-600 shadow-sm' 
                  : 'text-slate-500 hover:text-primary-600 hover:bg-slate-50'
              }`}
            >
              <span className={isActive ? 'text-primary-600' : 'text-slate-400 transition-colors duration-200'}>{item.icon}</span>
              {item.name}
            </Link>
          );
        })}
      </nav>

      <div className="px-4 mt-auto pt-4 border-t border-slate-100">
        <button className="w-full flex items-center gap-3 px-4 py-3 text-slate-500 hover:text-red-600 hover:bg-red-50 rounded-xl transition-all duration-200 font-medium group">
          <LogOut size={20} className="text-slate-400 group-hover:text-red-500 transition-colors" />
          Logout
        </button>
      </div>
    </div>
  );
};

export default Sidebar;
