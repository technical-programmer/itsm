import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { userService } from '../services/api';

function Dashboard() {
  const [currentUser, setCurrentUser] = useState(null);
  const [users, setUsers] = useState([]);
  const [loading, setLoading] = useState(true);
  
  const [editingUser, setEditingUser] = useState(null); 
  const [editFormData, setEditFormData] = useState({ 
    firstName: '', lastName: '', email: '', department: '' 
  });

  const navigate = useNavigate();

  useEffect(() => {
    fetchCurrentUser();
    fetchUsers();
  }, []);

  const fetchCurrentUser = async () => {
    const userStr = localStorage.getItem('user');
    if (userStr) setCurrentUser(JSON.parse(userStr));
    else navigate('/login');
  };

  const fetchUsers = async () => {
    try {
      const response = await userService.getAllUsers();
      setUsers(response.data);
    } catch (error) { console.error(error); } 
    finally { setLoading(false); }
  };

  const handleLogout = () => { localStorage.clear(); navigate('/login'); };

  const handleEditClick = (user) => {
    setEditingUser(user); 
    setEditFormData({
        firstName: user.firstName,
        lastName: user.lastName,
        email: user.email,
        department: user.department
    });
  };

  const handleEditClose = () => {
    setEditingUser(null); 
  };

  const handleEditChange = (e) => {
    setEditFormData({ ...editFormData, [e.target.name]: e.target.value });
  };

  const handleEditSubmit = async (e) => {
    e.preventDefault();
    try {
        await userService.updateUser(editingUser.id, editFormData);
        alert("User Updated Successfully!");
        setEditingUser(null); 
        fetchUsers(); 
    } catch (error) {
        alert("Failed to update: " + (error.response?.data?.message || "Error"));
    }
  };

  const handleDeactivate = async (id) => {
    if (window.confirm("Deactivate this user?")) {
      try { 
        await userService.deactivateUser(id); 
        fetchUsers(); 
        alert("User Deactivated Successfully!");
      } 
      catch (error) { 
        alert(error.response?.data?.message || "Failed to deactivate"); 
      }
    }
  };

  const handleReactivate = async (id) => {
    if (window.confirm("Activate this user?")) {
      try { 
        await userService.reactivateUser(id); 
        fetchUsers(); 
        alert("User Activated Successfully!");
      } 
      catch (error) { 
        alert(error.response?.data?.message || "Failed to activate"); 
      }
    }
  };

  const handleDeletePermanent = async (user) => {
    if (window.confirm(`Permanently delete ${user.firstName}?`)) {
        try { 
            await userService.deleteUser(user.id); 
            fetchUsers(); 
            alert("User Deleted Successfully!");
        } 
        catch (error) { 
            alert(error.response?.data?.message || "Failed to delete"); 
        }
    }
  };

  const handlePromote = async (user) => {
    if (window.confirm("Promote user?")) {
        try { 
            await userService.promoteUser(user.id, currentUser.id); 
            fetchUsers(); 
            alert("User Promoted Successfully!");
        } 
        catch (error) { 
            alert(error.response?.data?.message || "Failed to promote"); 
        }
    }
  };

  const handleDemote = async (user) => {
    if (window.confirm("Demote user?")) {
        try { 
            await userService.demoteUser(user.id, currentUser.id); 
            fetchUsers(); 
            alert("User Demoted Successfully!");
        } 
        catch (error) { 
            alert(error.response?.data?.message || "Failed to demote"); 
        }
    }
  };
  
  const canManageUser = (u) => {
    if (!currentUser) return false;
    if (String(currentUser.id) === String(u.id)) return false; 
    if (currentUser.role === 'DIRECTOR') return true;
    if (currentUser.role === 'MANAGER') return u.role === 'EMPLOYEE';
    return false;
  };
  
  const showRegisterButton = currentUser?.role === 'MANAGER' || currentUser?.role === 'DIRECTOR';
  const isManager = currentUser?.role === 'MANAGER' || currentUser?.role === 'DIRECTOR';
  const getRoleBadgeClass = (r) => r === 'DIRECTOR' ? 'bg-danger' : r === 'MANAGER' ? 'bg-warning text-dark' : 'bg-info text-dark';

  return (
    <div className="container-fluid bg-light min-vh-100 p-4" style={{position: 'relative'}}>
      
      {/* Updated Header with Task Sheet Buttons */}
      <header className="d-flex justify-content-between align-items-center mb-5 bg-white p-4 rounded shadow-sm">
          <h1 className="m-0 text-primary">🎯 Dashboard</h1>
          <div className="d-flex gap-2">
            {/* Task Sheet Button for All Users */}
            <button 
              onClick={() => navigate('/task-sheets')} 
              className="btn btn-outline-primary"
            >
              📋 My Task Sheets
            </button>
            
            {/* Task Approvals Button - Only for Managers/Directors */}
            {isManager && (
              <button 
                onClick={() => navigate('/task-approvals')} 
                className="btn btn-outline-warning"
              >
                ✅ Pending Approvals
              </button>
            )}
            
            {/* Logout Button */}
            <button onClick={handleLogout} className="btn btn-outline-danger">
              🚪 Logout
            </button>
          </div>
      </header>

      {showRegisterButton && (
          <div className="d-flex justify-content-end mb-3">
            <button className="btn btn-success" onClick={() => navigate('/register')}>➕ New User</button>
          </div>
      )}

      <div className="card shadow-sm border-0">
        <div className="card-body p-0">
            <table className="table table-hover mb-0 align-middle">
              <thead className="table-light">
                <tr><th>Name</th><th>Email</th><th>Role</th><th>Type</th><th>Status</th>{showRegisterButton && <th>Actions</th>}</tr>
              </thead>
              <tbody>
                {users.map(user => (
                  <tr key={user.id} style={{ opacity: user.active ? 1 : 0.6 }}>
                    <td>{user.firstName} {user.lastName}</td>
                    <td>{user.email}</td>
                    <td><span className={`badge ${getRoleBadgeClass(user.role)}`}>{user.role}</span></td>
                    <td>{user.employmentType === 'CONTRACT' ? <span className="badge bg-secondary">Contract</span> : <span className="badge bg-primary">Full Time</span>}</td>
                    <td>{user.active ? <span className="badge bg-success">Active</span> : <span className="badge bg-secondary">Inactive</span>}</td>
                    
                    {showRegisterButton && (
                      <td>
                        <div className="d-flex gap-2 align-items-center">
                            
                            {canManageUser(user) && (
                                <button className="btn btn-sm btn-outline-info" onClick={() => handleEditClick(user)}>Edit</button>
                            )}

                            {canManageUser(user) && user.active && <button className="btn btn-sm btn-outline-primary" onClick={() => handlePromote(user)}>Promote</button>}
                            {canManageUser(user) && user.active && user.employmentType !== 'CONTRACT' && <button className="btn btn-sm btn-outline-warning" onClick={() => handleDemote(user)}>Demote</button>}
                            
                            {canManageUser(user) && (
                                user.active ? 
                                <button className="btn btn-sm btn-outline-danger" onClick={() => handleDeactivate(user.id)}>Deactivate</button> :
                                <button className="btn btn-sm btn-outline-success" onClick={() => handleReactivate(user.id)}>Activate</button>
                            )}
                            
                            {canManageUser(user) && <button className="btn btn-sm btn-danger" onClick={() => handleDeletePermanent(user)}>Delete</button>}
                        </div>
                      </td>
                    )}
                  </tr>
                ))}
              </tbody>
            </table>
        </div>
      </div>

      {editingUser && (
        <div style={{
            position: 'fixed', top: 0, left: 0, width: '100%', height: '100%',
            backgroundColor: 'rgba(0,0,0,0.5)', display: 'flex', justifyContent: 'center', alignItems: 'center', zIndex: 1000
        }}>
            <div className="bg-white p-4 rounded shadow-lg" style={{width: '400px'}}>
                <h3>✏️ Edit User</h3>
                <form onSubmit={handleEditSubmit}>
                    <div className="mb-2">
                        <label>First Name</label>
                        <input className="form-control" name="firstName" value={editFormData.firstName} onChange={handleEditChange} required />
                    </div>
                    <div className="mb-2">
                        <label>Last Name</label>
                        <input className="form-control" name="lastName" value={editFormData.lastName} onChange={handleEditChange} required />
                    </div>
                    <div className="mb-2">
                        <label>Email</label>
                        <input className="form-control" name="email" value={editFormData.email} onChange={handleEditChange} required />
                    </div>
                    <div className="mb-3">
                        <label>Department</label>
                        <input className="form-control" name="department" value={editFormData.department} onChange={handleEditChange} required />
                    </div>
                    <div className="d-flex justify-content-end gap-2">
                        <button type="button" className="btn btn-secondary" onClick={handleEditClose}>Cancel</button>
                        <button type="submit" className="btn btn-primary">Save Changes</button>
                    </div>
                </form>
            </div>
        </div>
      )}

    </div>
  );
}

export default Dashboard;