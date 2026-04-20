import React, { useState, useEffect } from 'react';
import axiosClient from '../api/axiosClient';
import toast from 'react-hot-toast';
import { motion, AnimatePresence } from 'framer-motion';
import { Plus, RotateCcw, Brain, BookOpen, MessageSquare, ChevronRight, ChevronLeft, Check, Sparkles } from 'lucide-react';
import Button from '../components/ui/Button';
import Card, { CardBody } from '../components/ui/Card';
import Input from '../components/ui/Input';

const StudyTools = () => {
  const [activeTab, setActiveTab] = useState('flashcards'); // flashcards, feynman
  const [flashcards, setFlashcards] = useState([]);
  const [currentCardIndex, setCurrentCardIndex] = useState(0);
  const [isFlipped, setIsFlipped] = useState(false);
  const [loading, setLoading] = useState(true);
  
  const USER_ID = 1;

  useEffect(() => {
    if (activeTab === 'flashcards') {
      fetchFlashcards();
    }
  }, [activeTab]);

  const fetchFlashcards = async () => {
    try {
      setLoading(true);
      const res = await axiosClient.get(`/flashcards/user/${USER_ID}`);
      setFlashcards(res.data);
    } catch (error) {
      toast.error('Không thể lấy danh sách flashcards');
    } finally {
      setLoading(false);
    }
  };

  const handleReview = async (quality) => {
    const card = flashcards[currentCardIndex];
    try {
      await axiosClient.patch(`/flashcards/${card.id}/review?quality=${quality}`);
      toast.success('Ghi nhận ôn tập thành công');
      nextCard();
    } catch (error) {
      toast.error('Có lỗi xảy ra');
    }
  };

  const nextCard = () => {
    setIsFlipped(false);
    setTimeout(() => {
      setCurrentCardIndex((prev) => (prev + 1) % flashcards.length);
    }, 200);
  };

  return (
    <div className="max-w-5xl mx-auto animate-in fade-in duration-700">
      <div className="flex flex-col md:flex-row justify-between items-start md:items-center gap-6 mb-10">
        <div>
          <h1 className="text-3xl font-black text-slate-800 tracking-tight flex items-center gap-2">
            <Brain className="text-primary-600" /> Study Tools
          </h1>
          <p className="text-slate-500 mt-1">Master any concept with advanced techniques</p>
        </div>

        <div className="flex gap-2 p-1 bg-slate-100 rounded-xl">
           <button 
             onClick={() => setActiveTab('flashcards')}
             className={`px-6 py-2.5 rounded-lg text-sm font-bold transition-all ${
               activeTab === 'flashcards' ? 'bg-white text-primary-600 shadow-sm' : 'text-slate-500 hover:text-slate-700'
             }`}
           >
             Flashcards
           </button>
           <button 
             onClick={() => setActiveTab('feynman')}
             className={`px-6 py-2.5 rounded-lg text-sm font-bold transition-all ${
               activeTab === 'feynman' ? 'bg-white text-primary-600 shadow-sm' : 'text-slate-500 hover:text-slate-700'
             }`}
           >
             Feynman Notes
           </button>
        </div>
      </div>

      {activeTab === 'flashcards' ? (
        <div className="space-y-8">
           {loading ? (
             <div className="h-96 flex items-center justify-center">
                <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-primary-600"></div>
             </div>
           ) : flashcards.length > 0 ? (
             <div className="flex flex-col items-center">
                {/* 3D Flip Card Container */}
                <div 
                  className="relative w-full max-w-xl h-80 perspective-1000 cursor-pointer group"
                  onClick={() => setIsFlipped(!isFlipped)}
                >
                  <motion.div 
                    className="relative w-full h-full preserve-3d transition-all duration-700"
                    animate={{ rotateY: isFlipped ? 180 : 0 }}
                    transition={{ type: 'spring', stiffness: 260, damping: 20 }}
                  >
                    {/* Front Side */}
                    <div className="absolute inset-0 backface-hidden bg-white border-2 border-slate-100 rounded-3xl shadow-xl p-10 flex flex-col items-center justify-center text-center">
                       <span className="text-[10px] font-black text-primary-500 uppercase tracking-[0.2em] mb-6">Question</span>
                       <h2 className="text-2xl font-bold text-slate-800 leading-tight">
                          {flashcards[currentCardIndex].question}
                       </h2>
                       <div className="mt-auto text-slate-300 text-xs font-medium flex items-center gap-2">
                          <RotateCcw size={14} /> Click to reveal answer
                       </div>
                    </div>

                    {/* Back Side */}
                    <div className="absolute inset-0 backface-hidden bg-primary-600 border-2 border-primary-500 rounded-3xl shadow-xl shadow-primary-500/30 p-10 flex flex-col items-center justify-center text-center rotate-y-180">
                       <span className="text-[10px] font-black text-white/60 uppercase tracking-[0.2em] mb-6">Answer</span>
                       <p className="text-xl font-medium text-white leading-relaxed">
                          {flashcards[currentCardIndex].answer}
                       </p>
                    </div>
                  </motion.div>
                </div>

                {/* Controls */}
                <AnimatePresence>
                  {isFlipped && (
                    <motion.div 
                      initial={{ opacity: 0, y: 20 }}
                      animate={{ opacity: 1, y: 0 }}
                      exit={{ opacity: 0, y: 10 }}
                      className="mt-12 flex gap-4 w-full max-w-xl"
                    >
                       <div className="grid grid-cols-3 gap-3 w-full">
                          <Button variant="danger" className="py-4" onClick={(e) => { e.stopPropagation(); handleReview(1); }}>
                             Again
                          </Button>
                          <Button variant="outline" className="py-4 hover:border-orange-200 hover:bg-orange-50" onClick={(e) => { e.stopPropagation(); handleReview(3); }}>
                             Good
                          </Button>
                          <Button variant="primary" className="py-4" onClick={(e) => { e.stopPropagation(); handleReview(5); }}>
                             Easy
                          </Button>
                       </div>
                    </motion.div>
                  )}
                </AnimatePresence>

                <div className="mt-8 text-slate-400 font-bold text-sm">
                   Card {currentCardIndex + 1} of {flashcards.length}
                </div>
             </div>
           ) : (
             <Card className="p-20 text-center bg-slate-50 border-dashed border-2">
                <BookOpen size={48} className="mx-auto text-slate-300 mb-4" />
                <h3 className="text-xl font-bold text-slate-800">No Flashcards Yet</h3>
                <p className="text-slate-500 mt-2 max-w-xs mx-auto">Start by adding your first card to memorize concepts faster.</p>
                <Button variant="primary" className="mt-6">Create Flashcard</Button>
             </Card>
           )}
        </div>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 gap-8">
           <div className="space-y-6">
              <Card>
                 <CardBody className="p-6">
                    <div className="flex items-center gap-3 mb-6">
                       <div className="bg-primary-100 p-2 rounded-lg text-primary-600">
                          <MessageSquare size={20} />
                       </div>
                       <h3 className="font-bold text-slate-800">New Feynman Note</h3>
                    </div>
                    <div className="space-y-4">
                       <Input label="Concept Name" placeholder="e.g. Quantum Entanglement" />
                       <div className="space-y-1.5 leading-none">
                          <label className="text-sm font-semibold text-slate-700 ml-1">Simple Explanation</label>
                          <textarea 
                            rows={8}
                            className="w-full rounded-xl border border-slate-200 p-4 text-sm focus:ring-2 focus:ring-primary-500/20 focus:border-primary-500 focus:outline-none hover:border-slate-300 transition-all"
                            placeholder="Explain it like I'm 5..."
                          ></textarea>
                       </div>
                       <Button variant="primary" fullWidth size="lg">Save Explanation</Button>
                    </div>
                 </CardBody>
              </Card>
           </div>
           
           <div className="space-y-6">
              <div className="bg-primary-600 rounded-3xl p-8 text-white relative overflow-hidden shadow-xl shadow-primary-500/20">
                 <div className="relative z-10">
                    <h3 className="text-2xl font-black mb-2">The Feynman Technique</h3>
                    <p className="text-primary-100 text-sm leading-relaxed mb-6">
                       A Four-Step Process for Learning Anything. If you can't explain it simply, you don't understand it well enough.
                    </p>
                    <div className="space-y-3">
                       {['Choose a Concept', 'Teach it to a Child', 'Review and Refine', 'Simplify & Analogies'].map((step, i) => (
                         <div key={i} className="flex items-center gap-3 bg-white/10 p-3 rounded-xl border border-white/10">
                            <span className="w-6 h-6 rounded-lg bg-white text-primary-600 flex items-center justify-center text-xs font-black">{i+1}</span>
                            <span className="text-sm font-bold">{step}</span>
                         </div>
                       ))}
                    </div>
                 </div>
                 <Sparkles className="absolute -right-4 -top-4 w-32 h-32 text-white/5 rotate-12" />
              </div>
           </div>
        </div>
      )}
    </div>
  );
};

export default StudyTools;
