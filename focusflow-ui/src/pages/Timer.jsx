import React, { useState, useEffect, useRef } from 'react';
import { Play, Pause, RotateCcw, Coffee, Zap } from 'lucide-react';
import Button from '../components/ui/Button';
import Card, { CardBody } from '../components/ui/Card';
import toast from 'react-hot-toast';

const Timer = () => {
  const [minutes, setMinutes] = useState(25);
  const [seconds, setSeconds] = useState(0);
  const [isActive, setIsActive] = useState(false);
  const [mode, setMode] = useState('focus'); // focus, shortBreak, longBreak
  
  const timerRef = useRef(null);

  const totalSeconds = {
    focus: 25 * 60,
    shortBreak: 5 * 60,
    longBreak: 15 * 60
  };

  const currentTotal = totalSeconds[mode];
  const remainingSeconds = minutes * 60 + seconds;
  const progress = ((currentTotal - remainingSeconds) / currentTotal) * 100;

  useEffect(() => {
    if (isActive) {
      timerRef.current = setInterval(() => {
        if (seconds > 0) {
          setSeconds(seconds - 1);
        } else if (minutes > 0) {
          setMinutes(minutes - 1);
          setSeconds(59);
        } else {
          clearInterval(timerRef.current);
          setIsActive(false);
          handleTimerComplete();
        }
      }, 1000);
    } else {
      clearInterval(timerRef.current);
    }
    return () => clearInterval(timerRef.current);
  }, [isActive, minutes, seconds]);

  const handleTimerComplete = () => {
    const audio = new Audio('https://assets.mixkit.co/active_storage/sfx/2869/2869-preview.mp3');
    audio.play();
    toast.success(mode === 'focus' ? 'Focus session complete! Time for a break.' : 'Break over! Back to work.');
    
    if (mode === 'focus') {
      switchMode('shortBreak');
    } else {
      switchMode('focus');
    }
  };

  const toggleTimer = () => setIsActive(!isActive);

  const resetTimer = () => {
    setIsActive(false);
    setMinutes(mode === 'focus' ? 25 : mode === 'shortBreak' ? 5 : 15);
    setSeconds(0);
  };

  const switchMode = (newMode) => {
    setIsActive(false);
    setMode(newMode);
    setMinutes(newMode === 'focus' ? 25 : newMode === 'shortBreak' ? 5 : 15);
    setSeconds(0);
  };

  const formatTime = (m, s) => `${m.toString().padStart(2, '0')}:${s.toString().padStart(2, '0')}`;

  return (
    <div className="max-w-4xl mx-auto py-10 animate-in fade-in slide-in-from-bottom-4 duration-700">
      <div className="text-center mb-10">
        <h1 className="text-4xl font-black text-slate-800 mb-2">Focus Timer</h1>
        <p className="text-slate-500">Stay concentrated on your tasks</p>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 gap-8 items-center">
        {/* Timer Circle */}
        <div className="flex justify-center">
          <div className="relative w-80 h-80 flex items-center justify-center">
            {/* Background Circle */}
            <svg className="w-full h-full transform -rotate-90">
              <circle
                cx="160"
                cy="160"
                r="150"
                stroke="currentColor"
                strokeWidth="12"
                fill="transparent"
                className="text-slate-100"
              />
              <circle
                cx="160"
                cy="160"
                r="150"
                stroke="currentColor"
                strokeWidth="12"
                fill="transparent"
                strokeDasharray={942}
                strokeDashoffset={942 - (942 * progress) / 100}
                strokeLinecap="round"
                className={`transition-all duration-1000 ${
                  mode === 'focus' ? 'text-primary-600' : 'text-green-500'
                }`}
              />
            </svg>
            
            <div className="absolute flex flex-col items-center">
              <span className="text-6xl font-black text-slate-800 tracking-tighter">
                {formatTime(minutes, seconds)}
              </span>
              <span className="text-sm font-bold uppercase tracking-widest text-slate-400 mt-2">
                {mode === 'focus' ? 'Deep Focus' : 'Recovery'}
              </span>
            </div>
          </div>
        </div>

        {/* Controls and Modes */}
        <div className="space-y-6">
          <Card className="p-6">
            <div className="flex gap-2 p-1 bg-slate-100 rounded-xl mb-8">
              {[
                { id: 'focus', label: 'Focus', icon: <Zap size={16} /> },
                { id: 'shortBreak', label: 'Short Break', icon: <Coffee size={16} /> },
                { id: 'longBreak', label: 'Long Break', icon: <Coffee size={16} /> }
              ].map((m) => (
                <button
                  key={m.id}
                  onClick={() => switchMode(m.id)}
                  className={`flex-1 flex items-center justify-center gap-2 py-2.5 rounded-lg text-sm font-bold transition-all ${
                    mode === m.id 
                      ? 'bg-white text-primary-600 shadow-sm' 
                      : 'text-slate-500 hover:text-slate-700'
                  }`}
                >
                  {m.icon}
                  {m.label}
                </button>
              ))}
            </div>

            <div className="flex flex-col gap-4">
              <Button 
                onClick={toggleTimer} 
                variant={isActive ? 'secondary' : 'primary'} 
                size="lg"
                className="h-16 text-xl rounded-2xl shadow-xl shadow-primary-500/20"
                fullWidth
              >
                {isActive ? (
                  <><Pause className="mr-2 fill-current" /> Pause</>
                ) : (
                  <><Play className="mr-2 fill-current" /> Start Focus</>
                )}
              </Button>
              
              <Button 
                onClick={resetTimer} 
                variant="outline" 
                size="lg"
                className="h-14 rounded-2xl"
                fullWidth
              >
                <RotateCcw className="mr-2" /> Reset Timer
              </Button>
            </div>
          </Card>

          <Card className="p-4 bg-primary-50/50 border-primary-100">
            <div className="flex items-start gap-3">
              <div className="bg-primary-600 p-2 rounded-lg text-white">
                <Zap size={16} />
              </div>
              <div>
                <h4 className="font-bold text-primary-900 text-sm">Focus Tip</h4>
                <p className="text-primary-700 text-xs mt-0.5 leading-relaxed">
                  Turn off notifications and focus on a single task for 25 minutes for maximum productivity.
                </p>
              </div>
            </div>
          </Card>
        </div>
      </div>
    </div>
  );
};

export default Timer;
