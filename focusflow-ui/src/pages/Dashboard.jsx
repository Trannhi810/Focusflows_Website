import React, { useEffect, useState } from 'react';
import axiosClient from '../api/axiosClient';
import Card, { CardBody, CardHeader } from '../components/ui/Card';
import Button from '../components/ui/Button';
import { LayoutDashboard, CheckCircle2, Clock, Zap, ArrowRight, TrendingUp, Target, Plus } from 'lucide-react';
import { Link } from 'react-router-dom';

const Dashboard = () => {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [todayTasks, setTodayTasks] = useState([]);

  const USER_ID = 1; 

  useEffect(() => {
    const fetchData = async () => {
      try {
        const [statsRes, tasksRes] = await Promise.all([
          axiosClient.get(`/stats/dashboard/${USER_ID}`),
          axiosClient.get(`/tasks/user/${USER_ID}`)
        ]);
        setData(statsRes.data);
        // Lấy 3 task TODO gần nhất để hiển thị
        setTodayTasks(tasksRes.data.filter(t => t.status === 'TODO').slice(0, 3));
      } catch (error) {
        console.error("Lỗi lấy dữ liệu:", error);
      } finally {
        setLoading(false);
      }
    };
    fetchData();
  }, []);

  if (loading || !data) return (
    <div className="flex flex-col items-center justify-center h-96 gap-4">
      <div className="animate-spin rounded-full h-10 w-10 border-b-2 border-primary-600"></div>
      <p className="text-slate-400 font-medium animate-pulse">Preparing your workspace...</p>
    </div>
  );

  return (
    <div className="max-w-7xl mx-auto space-y-10 pb-16 animate-in fade-in duration-700">
      {/* Welcome Section */}
      <div className="flex flex-col md:flex-row md:items-center justify-between gap-6">
        <div>
          <h1 className="text-4xl font-black text-slate-800 tracking-tight">Welcome back, User! 🚀</h1>
          <p className="text-slate-500 mt-2 text-lg">You have <span className="text-primary-600 font-bold">{data.totalTasksTodo} tasks</span> to complete today.</p>
        </div>
        <div className="flex gap-3">
          <Link to="/tasks">
            <Button variant="outline" size="lg">View All Tasks</Button>
          </Link>
          <Link to="/timer">
            <Button variant="primary" size="lg" className="shadow-lg shadow-primary-500/30">
              <Clock size={18} className="mr-2" /> Start Focus
            </Button>
          </Link>
        </div>
      </div>

      {/* Quick Stats Grid */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
        <StatCard 
          icon={<Target className="text-primary-600" />} 
          label="Today's Focus" 
          value={`${data.totalFocusMinutesToday}m`} 
          subValue="Goal: 60m"
          color="bg-primary-50" 
        />
        <StatCard 
          icon={<Zap className="text-orange-600" />} 
          label="Current Streak" 
          value={`${data.currentStreak}d`} 
          subValue={`Best: ${data.longestStreak}d`}
          color="bg-orange-50" 
        />
        <StatCard 
          icon={<CheckCircle2 className="text-green-600" />} 
          label="Completed" 
          value={data.totalTasksDone} 
          subValue={`${data.accuracy}% accuracy`}
          color="bg-green-50" 
        />
        <StatCard 
          icon={<TrendingUp className="text-purple-600" />} 
          label="Total Points" 
          value={data.points} 
          subValue={`Lvl ${data.level}`}
          color="bg-purple-50" 
        />
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
        {/* Progress Overview */}
        <div className="lg:col-span-2 space-y-6">
          <Card>
            <CardHeader className="flex justify-between items-center">
              <h3 className="font-bold text-slate-800">Learning Progress</h3>
              <span className="text-xs font-bold text-primary-600 bg-primary-50 px-2 py-1 rounded-lg">Real-time</span>
            </CardHeader>
            <CardBody>
              <div className="h-64 flex flex-col justify-end">
                <div className="relative flex-1 flex items-end justify-between px-4 pb-8 border-b border-slate-100">
                  {/* Fake Grid lines */}
                  <div className="absolute inset-0 flex flex-col justify-between pointer-events-none opacity-50">
                    <div className="border-t border-slate-50 w-full h-px"></div>
                    <div className="border-t border-slate-50 w-full h-px"></div>
                    <div className="border-t border-slate-50 w-full h-px"></div>
                  </div>
                  
                  {data.weeklyHours.map((mins, i) => (
                    <div key={i} className="relative flex flex-col items-center group w-1/8">
                      <div className="absolute -top-10 bg-slate-800 text-white text-[10px] py-1 px-2 rounded opacity-0 group-hover:opacity-100 transition-opacity pointer-events-none whitespace-nowrap">
                        {mins} mins
                      </div>
                      <div 
                        className="w-12 bg-primary-500 rounded-t-xl group-hover:bg-primary-600 transition-all duration-300 shadow-sm" 
                        style={{ height: `${Math.max(mins * 2, 8)}px`, maxHeight: '180px' }}
                      ></div>
                      <span className="mt-3 text-[10px] font-bold text-slate-400 uppercase tracking-tighter">Day {i + 1}</span>
                    </div>
                  ))}
                </div>
                <div className="mt-4 flex items-center justify-between text-sm text-slate-500">
                   <p>Daily focus time has grown by <span className="text-green-500 font-bold">12%</span> this week</p>
                   <Button variant="ghost" size="sm">Details <ArrowRight size={14} className="ml-1" /></Button>
                </div>
              </div>
            </CardBody>
          </Card>

          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
             <Card className="bg-gradient-to-br from-primary-600 to-primary-700 text-white border-none shadow-primary-500/20">
                <CardBody className="flex flex-col justify-between h-48">
                   <div className="bg-white/20 w-10 h-10 rounded-xl flex items-center justify-center mb-4">
                      <Zap size={20} />
                   </div>
                   <div>
                      <h4 className="text-xl font-bold">Quick Feynman</h4>
                      <p className="text-primary-100 text-sm mt-1 opacity-90">Explain a concept to master it today.</p>
                   </div>
                   <Link to="/study" className="mt-4">
                      <Button variant="secondary" className="bg-white text-primary-600 border-none hover:bg-primary-50">Create Note</Button>
                   </Link>
                </CardBody>
             </Card>

             <Card className="border-dashed border-2 flex flex-col items-center justify-center h-48 bg-slate-50/50">
                <div className="text-slate-400 text-center p-6">
                   <div className="bg-slate-200 w-12 h-12 rounded-full flex items-center justify-center mx-auto mb-3">
                      <Plus size={24} />
                   </div>
                   <p className="font-bold text-sm">Add New Widget</p>
                   <p className="text-xs mt-1">Customize your home view</p>
                </div>
             </Card>
          </div>
        </div>

        {/* Today's Tasks */}
        <div className="space-y-6">
          <Card>
            <CardHeader className="flex items-center justify-between">
              <h3 className="font-bold text-slate-800">Tasks to Focus</h3>
              <Link to="/tasks" className="text-xs font-bold text-primary-600 hover:underline">View All</Link>
            </CardHeader>
            <CardBody className="space-y-4">
              {todayTasks.length > 0 ? todayTasks.map(task => (
                <div key={task.id} className="flex items-center gap-4 p-3 rounded-xl hover:bg-slate-50 transition-colors border border-transparent hover:border-slate-100 group">
                  <div className="bg-slate-100 p-2 rounded-lg text-slate-400 group-hover:bg-primary-100 group-hover:text-primary-600 transition-colors">
                    <CheckCircle2 size={18} />
                  </div>
                  <div className="flex-1 overflow-hidden">
                    <h4 className="font-bold text-sm text-slate-800 truncate">{task.title}</h4>
                    <p className="text-[10px] font-bold text-slate-400 uppercase tracking-widest mt-0.5">{task.priority} Priority</p>
                  </div>
                  <Button variant="ghost" size="sm" className="opacity-0 group-hover:opacity-100">
                    <ArrowRight size={14} />
                  </Button>
                </div>
              )) : (
                <div className="py-10 text-center">
                   <p className="text-slate-400 text-sm">No pending tasks for today!</p>
                </div>
              )}
            </CardBody>
          </Card>

          <Card className="overflow-hidden">
             <div className="p-6 bg-slate-900 text-white relative overflow-hidden">
                <div className="relative z-10">
                   <h3 className="font-bold text-lg">Level Up</h3>
                   <p className="text-slate-400 text-xs mt-1">You are <span className="text-primary-400 font-bold">{data.pointsToNextLevel} pts</span> away from level {data.level + 1}</p>
                   <div className="mt-6 w-full h-2 bg-white/10 rounded-full overflow-hidden">
                      <div className="h-full bg-primary-500 shadow-[0_0_10px_rgba(59,130,246,0.8)]" style={{ width: `${Math.min((500 - data.pointsToNextLevel) / 5, 100)}%` }}></div>
                   </div>
                </div>
                {/* Decorative background circle */}
                <div className="absolute -right-6 -bottom-6 w-32 h-32 bg-primary-500/20 rounded-full blur-2xl"></div>
             </div>
             <CardBody className="bg-slate-800 text-white border-t border-white/5 flex items-center justify-between p-4">
                <div className="flex items-center gap-2">
                   <div className="text-xl font-black">{data.level}</div>
                   <div className="text-[8px] font-black uppercase text-slate-400 leading-none">Current<br/>Level</div>
                </div>
                <div className="flex items-center gap-2">
                   <div className="text-xl font-black text-primary-400">{data.points}</div>
                   <div className="text-[8px] font-black uppercase text-slate-400 leading-none">Total<br/>Experience</div>
                </div>
             </CardBody>
          </Card>
        </div>
      </div>
    </div>
  );
};

const StatCard = ({ icon, label, value, subValue, color }) => (
  <Card className="group overflow-hidden">
    <CardBody className="p-6 flex flex-col">
      <div className={`${color} w-10 h-10 rounded-xl flex items-center justify-center mb-4 transition-transform group-hover:scale-110 duration-300`}>
        {React.cloneElement(icon, { size: 20 })}
      </div>
      <div>
        <p className="text-slate-400 text-xs font-bold uppercase tracking-widest leading-none mb-1">{label}</p>
        <h4 className="text-2xl font-black text-slate-800 leading-none">{value}</h4>
        <p className="text-slate-400 text-[10px] font-medium mt-2">{subValue}</p>
      </div>
      <div className={`mt-4 h-1 w-0 group-hover:w-full transition-all duration-500 ${color.replace('bg-', 'bg-').replace('50', '500')}`}></div>
    </CardBody>
  </Card>
);

export default Dashboard;
