import { useState, useEffect } from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import './App.css';
import HomePage from './components/HomePage';
import AnalysisHistory from './components/AnalysisHistory';
import AnalysisDetail from './components/AnalysisDetail';
import Header from './components/Header';
import LoginRegister from './components/LoginRegister';
import { CssBaseline } from '@mui/material';

function App() {
  const [currentUser, setCurrentUser] = useState(null);

  useEffect(() => {
    // Check if user is logged in
    const storedUser = localStorage.getItem('currentUser');
    if (storedUser) {
      setCurrentUser(JSON.parse(storedUser));
    }
  }, []);

  return (
    <Router>
      <CssBaseline />
      <div className="app">
        <Header currentUser={currentUser} setCurrentUser={setCurrentUser} />
        <main className="main-content">
          <Routes>
            <Route path="/" element={<HomePage currentUser={currentUser} />} />
            <Route path="/login" element={<LoginRegister onAuthSuccess={(user) => setCurrentUser(user)} />} />
            <Route path="/history" element={<AnalysisHistory userId={currentUser?.id} />} />
            <Route path="/analysis/:id" element={<AnalysisDetail />} />
            <Route path="*" element={<Navigate to="/" />} />
          </Routes>
        </main>
      </div>
    </Router>
  );
}

export default App;
