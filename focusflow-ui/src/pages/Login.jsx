import React from 'react';
import { useNavigate } from 'react-router-dom';

const Login = () => {
  const navigate = useNavigate();

  const handleLogin = (e) => {
    e.preventDefault();
    // TODO: Gọi API đăng nhập, lưu Token và User
    navigate('/');
  };

  return (
    <div className="flex h-screen w-full items-center justify-center bg-[#0f172a]">
      {/* Background Glow */}
      <div className="absolute top-[20%] left-[20%] w-[30%] h-[30%] rounded-full bg-primary-600/30 blur-[120px] pointer-events-none" />
      <div className="absolute bottom-[20%] right-[20%] w-[20%] h-[30%] rounded-full bg-focus-DEFAULT/30 blur-[100px] pointer-events-none" />

      <div className="glass-card w-full max-w-md p-8 rounded-2xl relative z-10">
        <h2 className="text-3xl font-bold text-center mb-8 bg-clip-text text-transparent bg-gradient-to-r from-primary-400 to-focus-DEFAULT">
          Welcome to FocusFlow
        </h2>
        
        <form onSubmit={handleLogin} className="space-y-6">
          <div>
            <label className="block text-sm font-medium text-gray-400 mb-2">Username</label>
            <input 
              type="text" 
              className="w-full bg-white/5 border border-white/10 rounded-xl px-4 py-3 text-white focus:outline-none focus:border-primary-500 focus:ring-1 focus:ring-primary-500 transition-all"
              placeholder="Enter your username"
            />
          </div>
          
          <div>
            <label className="block text-sm font-medium text-gray-400 mb-2">Password</label>
            <input 
              type="password" 
              className="w-full bg-white/5 border border-white/10 rounded-xl px-4 py-3 text-white focus:outline-none focus:border-primary-500 focus:ring-1 focus:ring-primary-500 transition-all"
              placeholder="••••••••"
            />
          </div>

          <button 
            type="submit" 
            className="w-full bg-gradient-to-r from-primary-600 to-focus-DEFAULT hover:from-primary-500 hover:to-focus-light text-white font-medium py-3 rounded-xl transition-all shadow-lg hover:shadow-primary-500/25"
          >
            Sign In
          </button>
        </form>
      </div>
    </div>
  );
};

export default Login;
