import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import { Toaster } from 'react-hot-toast';
import MainLayout from './components/layout/MainLayout';
import Dashboard from './pages/Dashboard';
import Tasks from './pages/Tasks';
import CalendarView from './pages/CalendarView';
import Login from './pages/Login';
import Timer from './pages/Timer';
import StudyTools from './pages/StudyTools';

function App() {
  // TODO: Tích hợp Context API hoặc Redux để quản lý User Auth thay vì hardcode
  const isAuthenticated = true; // Hardcode để tạm thời vào được màn hình chính

  return (
    <Router>
      <Toaster 
        position="top-right" 
        toastOptions={{
          style: {
            borderRadius: '12px',
            background: '#333',
            color: '#fff',
            fontSize: '14px',
            fontWeight: '500',
          },
          success: {
            style: { background: '#22c55e' }
          },
          error: {
            style: { background: '#ef4444' }
          }
        }} 
      />
      <Routes>
        <Route path="/login" element={<Login />} />
        
        {/* Protected Routes nằm trong MainLayout chung */}
        <Route 
          path="/" 
          element={isAuthenticated ? <MainLayout /> : <Navigate to="/login" />}
        >
          <Route index element={<Dashboard />} />
          <Route path="tasks" element={<Tasks />} />
          <Route path="timer" element={<Timer />} />
          <Route path="study" element={<StudyTools />} />
          <Route path="calendar" element={<CalendarView />} />
          {/* Sẽ thêm các màn hình học tập (Pomodoro, Flashcard...) sau */}
        </Route>
      </Routes>
    </Router>
  );
}

export default App;
