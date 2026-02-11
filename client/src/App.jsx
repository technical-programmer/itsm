import React from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import Login from './components/Login';
import Register from './components/Register';
import Dashboard from './components/Dashboard';
import DailyTaskSheet from './components/DailyTaskSheet';
import CreateTaskSheet from './components/CreateTaskSheet';
import EditTaskSheet from './components/EditTaskSheet';
import TaskApprovals from './components/TaskApprovals';

function App() {
  
  console.log("🚀 [App.js] Component is mounting...");

  const getUser = () => {
    try {
      const userStr = localStorage.getItem('user');
      const token = localStorage.getItem('token');
      
      console.log("🔍 [App.js] Checking Storage -> Token:", token ? "Exists" : "Missing");
      console.log("🔍 [App.js] Checking Storage -> User String:", userStr);

      if (!userStr || !token) {
        console.log("⚠️ [App.js] No credentials found. returning null.");
        return null;
      }
      
      const parsedUser = JSON.parse(userStr);
      console.log("✅ [App.js] User parsed successfully:", parsedUser);
      return parsedUser;

    } catch (error) {
      console.error("🔥 [App.js] CRITICAL ERROR parsing user from LocalStorage:", error);
      localStorage.clear();
      return null;
    }
  };

  const user = getUser();
  
  console.log("👤 [App.js] Current User State:", user ? user.role : "Guest (Not Logged In)");

  return (
    <Router>
      <div className="app-debug-wrapper">
        <Routes>
          <Route path="/" element={
            (() => {
                console.log("📍 [App.js] Routing: Redirecting Root to /login");
                return <Navigate to="/login" />;
            })()
          } />
          
          <Route path="/login" element={
             (() => {
                console.log("📍 [App.js] Routing: Rendering Login");
                return <Login />;
            })()
          } />

          <Route 
            path="/dashboard" 
            element={ 
              (() => {
                console.log("📍 [App.js] Routing: Attempting Dashboard access...");
                return user ? <Dashboard /> : <Navigate to="/login" />;
              })()
            } 
          />

          <Route 
            path="/register" 
            element={
              (() => {
                console.log("📍 [App.js] Routing: Attempting Register access...");
                if (user && (user.role === 'MANAGER' || user.role === 'DIRECTOR')) {
                    console.log("✅ [App.js] Access Granted to Register");
                    return <Register />;
                } else {
                    console.log("⛔ [App.js] Access Denied to Register");
                    return user ? <Navigate to="/dashboard" /> : <Navigate to="/login" />;
                }
              })()
            } 
          />

          {/* NEW: Task Sheet Routes */}
          <Route 
            path="/task-sheets" 
            element={user ? <DailyTaskSheet /> : <Navigate to="/login" />} 
          />
          
          <Route 
            path="/create-task-sheet" 
            element={user ? <CreateTaskSheet /> : <Navigate to="/login" />} 
          />
          
          <Route 
            path="/edit-task-sheet/:id" 
            element={user ? <EditTaskSheet /> : <Navigate to="/login" />} 
          />
          
          <Route 
            path="/task-approvals" 
            element={
              user && (user.role === 'MANAGER' || user.role === 'DIRECTOR') 
                ? <TaskApprovals /> 
                : <Navigate to="/dashboard" />
            } 
          />
        </Routes>
      </div>
    </Router>
  );
}

export default App;