import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { taskSheetService } from '../services/api';

function DailyTaskSheet() {
  const [currentUser, setCurrentUser] = useState(null);
  const [taskSheets, setTaskSheets] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showCreateModal, setShowCreateModal] = useState(false);
  const [selectedTaskSheet, setSelectedTaskSheet] = useState(null);
  
  const navigate = useNavigate();

  useEffect(() => {
    fetchCurrentUser();
    fetchTaskSheets();
  }, []);

  const fetchCurrentUser = () => {
    const userStr = localStorage.getItem('user');
    if (userStr) setCurrentUser(JSON.parse(userStr));
    else navigate('/login');
  };

  const fetchTaskSheets = async () => {
    try {
      const response = await taskSheetService.getMyTaskSheets();
      setTaskSheets(response.data);
    } catch (error) {
      console.error('Error fetching task sheets:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleLogout = () => {
    localStorage.clear();
    navigate('/login');
  };

  const handleViewDetails = (taskSheet) => {
    setSelectedTaskSheet(taskSheet);
  };

  const handleCloseDetails = () => {
    setSelectedTaskSheet(null);
  };

  const handleSubmit = async (taskSheetId) => {
    if (window.confirm('Submit this task sheet for approval?')) {
      try {
        await taskSheetService.submitTaskSheet(taskSheetId);
        alert('Task sheet submitted successfully!');
        fetchTaskSheets();
      } catch (error) {
        alert(error.response?.data?.error || 'Failed to submit task sheet');
      }
    }
  };

  const handleDelete = async (taskSheetId) => {
    if (window.confirm('Delete this draft task sheet?')) {
      try {
        await taskSheetService.deleteTaskSheet(taskSheetId);
        alert('Task sheet deleted successfully!');
        fetchTaskSheets();
      } catch (error) {
        alert(error.response?.data?.error || 'Failed to delete task sheet');
      }
    }
  };

  const getStatusBadge = (status) => {
    const badges = {
      DRAFT: 'bg-secondary',
      SUBMITTED: 'bg-primary',
      APPROVED: 'bg-success',
      REJECTED: 'bg-danger'
    };
    return badges[status] || 'bg-secondary';
  };

  const isManager = currentUser?.role === 'MANAGER' || currentUser?.role === 'DIRECTOR';

  return (
    <div className="container-fluid bg-light min-vh-100 p-4">
      
      {/* Header */}
      <header className="d-flex justify-content-between align-items-center mb-4 bg-white p-4 rounded shadow-sm">
        <div>
          <h1 className="m-0 text-primary">📋 My Daily Task Sheets</h1>
          <p className="text-muted mb-0">Manage your daily tasks and submissions</p>
        </div>
        <div className="d-flex gap-2">
          <button onClick={() => navigate('/dashboard')} className="btn btn-outline-secondary">
            👥 Dashboard
          </button>
          {isManager && (
            <button onClick={() => navigate('/task-approvals')} className="btn btn-outline-warning">
              ✅ Approvals
            </button>
          )}
          <button onClick={handleLogout} className="btn btn-outline-danger">
            🚪 Logout
          </button>
        </div>
      </header>

      {/* Create New Button */}
      <div className="d-flex justify-content-end mb-3">
        <button 
          className="btn btn-success" 
          onClick={() => navigate('/create-task-sheet')}
        >
          ➕ Create New Task Sheet
        </button>
      </div>

      {/* Task Sheets Table */}
      {loading ? (
        <div className="text-center py-5">
          <div className="spinner-border text-primary" role="status">
            <span className="visually-hidden">Loading...</span>
          </div>
        </div>
      ) : taskSheets.length === 0 ? (
        <div className="card shadow-sm border-0 text-center py-5">
          <div className="card-body">
            <h4 className="text-muted">📭 No Task Sheets Found</h4>
            <p>Create your first daily task sheet to get started!</p>
            <button 
              className="btn btn-primary mt-3" 
              onClick={() => navigate('/create-task-sheet')}
            >
              Create Task Sheet
            </button>
          </div>
        </div>
      ) : (
        <div className="card shadow-sm border-0">
          <div className="card-body p-0">
            <table className="table table-hover mb-0 align-middle">
              <thead className="table-light">
                <tr>
                  <th>Date</th>
                  {/* <th>Total Hours</th> */}
                  <th>Tasks Count</th>
                  <th>Status</th>
                  <th>Submitted At</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {taskSheets.map((sheet) => (
                  <tr key={sheet.taskSheetId}>
                    <td>{new Date(sheet.taskDate).toLocaleDateString()}</td>
                    {/* <td>{sheet.totalHours} hrs</td> */}
                    <td>{sheet.tasks.length}</td>
                    <td>
                      <span className={`badge ${getStatusBadge(sheet.status)}`}>
                        {sheet.status}
                      </span>
                    </td>
                    <td>
                      {sheet.submittedAt 
                        ? new Date(sheet.submittedAt).toLocaleString() 
                        : '-'}
                    </td>
                    <td>
                      <div className="d-flex gap-2">
                        <button
                          className="btn btn-sm btn-outline-info"
                          onClick={() => handleViewDetails(sheet)}
                        >
                           View
                        </button>
                        
                        {sheet.status === 'DRAFT' && (
                          <>
                            <button
                              className="btn btn-sm btn-outline-warning"
                              onClick={() => navigate(`/edit-task-sheet/${sheet.taskSheetId}`)}
                            >
                               Edit
                            </button>
                            <button
                              className="btn btn-sm btn-outline-success"
                              onClick={() => handleSubmit(sheet.taskSheetId)}
                            >
                               Submit
                            </button>
                            <button
                              className="btn btn-sm btn-outline-danger"
                              onClick={() => handleDelete(sheet.taskSheetId)}
                            >
                               Delete
                            </button>
                          </>
                        )}
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {/* View Details Modal */}
      {selectedTaskSheet && (
        <div style={{
          position: 'fixed', top: 0, left: 0, width: '100%', height: '100%',
          backgroundColor: 'rgba(0,0,0,0.5)', display: 'flex', 
          justifyContent: 'center', alignItems: 'center', zIndex: 1000,
          overflowY: 'auto', padding: '20px'
        }}>
          <div className="bg-white p-4 rounded shadow-lg" style={{width: '800px', maxHeight: '90vh', overflowY: 'auto'}}>
            <div className="d-flex justify-content-between align-items-center mb-3">
              <h3> Task Sheet Details</h3>
              <button className="btn btn-sm btn-outline-secondary" onClick={handleCloseDetails}>
                 Close
              </button>
            </div>

            <div className="row mb-3">
              <div className="col-md-6">
                <strong>Date:</strong> {new Date(selectedTaskSheet.taskDate).toLocaleDateString()}
              </div>
              <div className="col-md-6">
                <strong>Status:</strong> <span className={`badge ${getStatusBadge(selectedTaskSheet.status)}`}>
                  {selectedTaskSheet.status}
                </span>
              </div>
            </div>

            {/* <div className="row mb-3">
              <div className="col-md-6">
                <strong>Total Hours:</strong> {selectedTaskSheet.totalHours}
              </div>
              <div className="col-md-6">
                <strong>Submitted:</strong> {selectedTaskSheet.submittedAt 
                  ? new Date(selectedTaskSheet.submittedAt).toLocaleString() 
                  : 'Not submitted'}
              </div>
            </div> */}

            <div className="mb-3">
              <strong>Submitted:</strong> {selectedTaskSheet.submittedAt 
                ? new Date(selectedTaskSheet.submittedAt).toLocaleString() 
                : 'Not submitted'}
            </div>

            {selectedTaskSheet.comments && (
              <div className="mb-3">
                <strong>Comments:</strong>
                <p className="border p-2 rounded bg-light">{selectedTaskSheet.comments}</p>
              </div>
            )}

            {selectedTaskSheet.managerComments && (
              <div className="mb-3">
                <strong>Manager Comments:</strong>
                <p className="border p-2 rounded bg-warning bg-opacity-10">{selectedTaskSheet.managerComments}</p>
              </div>
            )}

            <h5 className="mt-4 mb-3">Tasks:</h5>
            <div className="table-responsive">
              <table className="table table-bordered table-sm">
                <thead className="table-light">
                  <tr>
                    <th>Description</th>
                    {/* <th>Planned</th>
                    <th>Actual</th> */}
                    <th>Status</th>
                    <th>Priority</th>
                    <th>%</th>
                  </tr>
                </thead>
                <tbody>
                  {selectedTaskSheet.tasks.map((task, idx) => (
                    <tr key={idx}>
                      <td>{task.taskDescription}</td>
                      {/* <td>{task.plannedHours} hrs</td>
                      <td>{task.actualHours || '-'}</td> */}
                      <td><span className="badge bg-info">{task.status}</span></td>
                      <td><span className="badge bg-secondary">{task.priority}</span></td>
                      <td>{task.completionPercentage}%</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}

export default DailyTaskSheet;