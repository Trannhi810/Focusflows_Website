import React, { useState, useEffect } from 'react';
import axiosClient from '../api/axiosClient';
import toast from 'react-hot-toast';
import { 
  Plus, Clock, MoreVertical, Trash2, 
  GripVertical, CheckCircle2, Circle, Clock3 
} from 'lucide-react';
import {
  DndContext,
  closestCorners,
  KeyboardSensor,
  PointerSensor,
  useSensor,
  useSensors,
  DragOverlay,
  defaultDropAnimationSideEffects,
} from '@dnd-kit/core';
import {
  arrayMove,
  SortableContext,
  sortableKeyboardCoordinates,
  verticalListSortingStrategy,
  useSortable,
} from '@dnd-kit/sortable';
import { CSS } from '@dnd-kit/utilities';

import Button from '../components/ui/Button';
import Input from '../components/ui/Input';
import Card, { CardBody } from '../components/ui/Card';

const Tasks = () => {
  const [tasks, setTasks] = useState({ TODO: [], DOING: [], DONE: [] });
  const [loading, setLoading] = useState(true);
  const [activeId, setActiveId] = useState(null);
  const [newTaskTitle, setNewTaskTitle] = useState('');
  
  const USER_ID = 1;

  const sensors = useSensors(
    useSensor(PointerSensor, {
      activationConstraint: { distance: 5 },
    }),
    useSensor(KeyboardSensor, {
      coordinateGetter: sortableKeyboardCoordinates,
    })
  );

  useEffect(() => {
    fetchTasks();
  }, []);

  const fetchTasks = async () => {
    try {
      setLoading(true);
      const res = await axiosClient.get(`/tasks/user/${USER_ID}`);
      const rawTasks = res.data;
      
      const grouped = { TODO: [], DOING: [], DONE: [] };
      rawTasks.forEach(task => {
        if (grouped[task.status]) {
          grouped[task.status].push(task);
        }
      });
      setTasks(grouped);
    } catch (error) {
      toast.error('Không thể tải danh sách công việc');
    } finally {
      setLoading(false);
    }
  };

  const handleDragStart = (event) => {
    setActiveId(event.active.id);
  };

  const handleDragEnd = async (event) => {
    const { active, over } = event;
    setActiveId(null);

    if (!over) return;

    const activeId = active.id;
    const overId = over.id;

    // Tìm xem task đang ở cột nào và rơi vào cột nào
    let activeContainer = findContainer(activeId);
    let overContainer = findContainer(overId) || overId;

    if (!activeContainer || !overContainer || activeContainer === overContainer && activeId === overId) {
      return;
    }

    // Logic đổi container/status
    if (activeContainer !== overContainer) {
      const taskToMove = tasks[activeContainer].find(t => t.id === activeId);
      
      // Update UI local trước
      setTasks(prev => ({
        ...prev,
        [activeContainer]: prev[activeContainer].filter(t => t.id !== activeId),
        [overContainer]: [...prev[overContainer], { ...taskToMove, status: overContainer }]
      }));

      // Update Database
      try {
        await axiosClient.patch(`/tasks/${activeId}/move?status=${overContainer}&position=0`);
        toast.success(`Moved to ${overContainer}`);
      } catch (error) {
        toast.error('Failed to update status');
        fetchTasks(); // Rollback
      }
    }
  };

  const findContainer = (id) => {
    if (id in tasks) return id;
    return Object.keys(tasks).find(key => tasks[key].find(item => item.id === id));
  };

  const handleCreateTask = async (e) => {
    e.preventDefault();
    if (!newTaskTitle.trim()) return;

    try {
      const res = await axiosClient.post(`/tasks/user/${USER_ID}`, {
        title: newTaskTitle,
        status: 'TODO',
        priority: 'Medium'
      });
      
      setTasks(prev => ({
        ...prev,
        TODO: [...prev.TODO, res.data]
      }));
      setNewTaskTitle('');
      toast.success('Task created!');
    } catch (error) {
      toast.error('Error creating task');
    }
  };

  const handleDelete = async (taskId, status) => {
    try {
      await axiosClient.delete(`/tasks/${taskId}`);
      setTasks(prev => ({
        ...prev,
        [status]: prev[status].filter(t => t.id !== taskId)
      }));
      toast.success('Task deleted');
    } catch (error) {
      toast.error('Could not delete task');
    }
  };

  const priorityColors = {
    High: 'bg-red-50 text-red-600 border-red-100',
    Medium: 'bg-orange-50 text-orange-600 border-orange-100',
    Low: 'bg-blue-50 text-blue-600 border-blue-100'
  };

  const findTaskById = (id) => {
    return [...tasks.TODO, ...tasks.DOING, ...tasks.DONE].find(t => t.id === id);
  };

  return (
    <div className="h-full flex flex-col space-y-6">
      <div className="flex flex-col md:flex-row md:items-center justify-between gap-4">
        <div>
          <h1 className="text-3xl font-black text-slate-800 tracking-tight">Task Board</h1>
          <p className="text-slate-500 text-sm">Organize and track your progress</p>
        </div>
        
        <form onSubmit={handleCreateTask} className="flex gap-2 w-full md:w-96">
          <Input 
            placeholder="Add new task..." 
            value={newTaskTitle}
            onChange={(e) => setNewTaskTitle(e.target.value)}
            className="flex-1"
          />
          <Button type="submit">
            <Plus size={18} />
          </Button>
        </form>
      </div>

      <DndContext
        sensors={sensors}
        collisionDetection={closestCorners}
        onDragStart={handleDragStart}
        onDragEnd={handleDragEnd}
      >
        <div className="flex flex-1 gap-6 overflow-x-auto pb-10 custom-scrollbar">
          <Column 
            id="TODO" 
            title="To Do" 
            icon={<Circle size={14} className="text-slate-400" />}
            tasks={tasks.TODO} 
            onDelete={handleDelete}
            colors={priorityColors}
          />
          <Column 
            id="DOING" 
            title="In Progress" 
            icon={<Clock3 size={14} className="text-primary-500" />}
            tasks={tasks.DOING} 
            onDelete={handleDelete}
            colors={priorityColors}
          />
          <Column 
            id="DONE" 
            title="Done" 
            icon={<CheckCircle2 size={14} className="text-green-500" />}
            tasks={tasks.DONE} 
            onDelete={handleDelete}
            colors={priorityColors}
          />
        </div>

        <DragOverlay>
          {activeId ? (
            <TaskCard 
              task={findTaskById(activeId)} 
              isOverlay 
              colors={priorityColors}
            />
          ) : null}
        </DragOverlay>
      </DndContext>
    </div>
  );
};

const Column = ({ id, title, icon, tasks, onDelete, colors }) => {
  return (
    <div className="flex-1 min-w-[320px] max-w-[400px] flex flex-col bg-slate-50/50 border border-slate-100 rounded-3xl p-4">
      <div className="flex items-center justify-between mb-5 px-2">
        <div className="flex items-center gap-2">
          {icon}
          <h3 className="font-black text-slate-700 text-sm">{title}</h3>
          <span className="ml-2 px-2 py-0.5 bg-white border border-slate-100 rounded-lg text-[10px] font-black text-slate-400">{tasks.length}</span>
        </div>
        <Button variant="ghost" size="sm" className="h-8 w-8 p-0">
          <Plus size={16} />
        </Button>
      </div>

      <SortableContext id={id} items={tasks.map(t => t.id)} strategy={verticalListSortingStrategy}>
        <div className="flex-1 space-y-4 overflow-y-auto pr-1 min-h-[150px]">
          {tasks.map(task => (
            <SortableItem 
              key={task.id} 
              id={task.id} 
              task={task} 
              onDelete={() => onDelete(task.id, id)} 
              colors={colors}
            />
          ))}
          {tasks.length === 0 && (
            <div className="h-full flex items-center justify-center border-2 border-dashed border-slate-100 rounded-2xl py-10 mt-2">
               <p className="text-slate-300 text-xs font-bold uppercase tracking-widest">Drop here</p>
            </div>
          )}
        </div>
      </SortableContext>
    </div>
  );
};

const SortableItem = (props) => {
  const {
    attributes,
    listeners,
    setNodeRef,
    transform,
    transition,
    isDragging
  } = useSortable({ id: props.id });

  const style = {
    transform: CSS.Translate.toString(transform),
    transition,
    opacity: isDragging ? 0.3 : 1,
  };

  return (
    <div ref={setNodeRef} style={style}>
      <TaskCard {...props} dragHandleProps={{ ...attributes, ...listeners }} />
    </div>
  );
};

const TaskCard = ({ task, onDelete, colors, dragHandleProps, isOverlay }) => (
  <Card 
    className={`hover:border-primary-200 transition-all duration-300 group overflow-hidden ${isOverlay ? 'shadow-2xl shadow-primary-500/20 rotate-3 border-primary-500 bg-white ring-2 ring-primary-500' : ''}`}
  >
    <CardBody className="p-0">
      <div className="p-4 flex flex-col gap-3">
        <div className="flex justify-between items-start">
          <div className={`px-2 py-0.5 rounded text-[10px] font-black uppercase tracking-wider border ${colors[task.priority || 'Medium']}`}>
            {task.priority || 'Medium'}
          </div>
          <div className="flex items-center gap-1 opacity-0 group-hover:opacity-100 transition-opacity">
            <button onClick={onDelete} className="p-1 hover:bg-red-50 text-slate-300 hover:text-red-500 rounded transition-colors">
                <Trash2 size={14} />
            </button>
            <div {...dragHandleProps} className="p-1 hover:bg-slate-100 text-slate-300 hover:text-slate-600 rounded cursor-grab active:cursor-grabbing">
                <GripVertical size={14} />
            </div>
          </div>
        </div>

        <h4 className="font-bold text-slate-800 leading-snug">{task.title}</h4>
        
        {task.description && (
          <p className="text-xs text-slate-500 line-clamp-2 leading-relaxed">
            {task.description}
          </p>
        )}

        <div className="flex items-center justify-between pt-4 border-t border-slate-50 mt-1">
          <div className="flex items-center -space-x-1.5">
             <div className="w-6 h-6 rounded-full bg-primary-100 border-2 border-white flex items-center justify-center text-[9px] font-black text-primary-600">JD</div>
             <div className="w-6 h-6 rounded-full bg-slate-100 border-2 border-white flex items-center justify-center text-[9px] font-black text-slate-500">ML</div>
          </div>
          
          <div className="flex items-center gap-3">
             {task.pomodoroCount > 0 && (
               <div className="flex items-center gap-1 text-[10px] font-bold text-red-500 bg-red-50 px-1.5 py-0.5 rounded">
                 🍅 {task.pomodoroCount}
               </div>
             )}
             {task.dueDate && (
               <div className="flex items-center gap-1 text-[10px] font-bold text-slate-400">
                 <Clock size={12} className="text-slate-300" />
                 {new Date(task.dueDate).toLocaleDateString('vi-VN', { day: '2-digit', month: '2-digit' })}
               </div>
             )}
          </div>
        </div>
      </div>
      {/* Progress bar mock */}
      <div className="h-1 w-full bg-slate-50 overflow-hidden">
         <div 
           className={`h-full transition-all duration-500 ${task.status === 'DONE' ? 'w-full bg-green-500' : task.status === 'DOING' ? 'w-1/2 bg-primary-500' : 'w-0'}`}
         ></div>
      </div>
    </CardBody>
  </Card>
);


export default Tasks;

